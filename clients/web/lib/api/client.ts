import { appConfig } from '@/lib/config';
import { ApiError } from '@/lib/api/errors';
import { generateUUID } from '@/lib/api/idempotency';
import { PaginationHeaders } from '@/types/pagination.types';

export interface RequestOptions extends RequestInit {
  idempotencyKey?: string;
  skipAuth?: boolean;
  skipEventContext?: boolean;
  query?: Record<string, string | number | boolean | undefined | null>;
}

export interface ApiResponse<T> {
  data: T;
  pagination?: PaginationHeaders;
  headers: Headers;
  status: number;
}

type SessionChangeListener = (authenticated: boolean) => void;

class HttpClient {
  private accessToken: string | null = null;
  private refreshToken: string | null = null;
  private currentEventId: string | null = null;
  private isRefreshing = false;
  private refreshSubscribers: Array<(token: string | null) => void> = [];
  private sessionChangeListeners: SessionChangeListener[] = [];

  constructor() {
    this.ensureFetchWritable();
    this.restoreSessionFromStorage();
  }

  private ensureFetchWritable(): void {
    if (typeof window === 'undefined') return;
    try {
      const g = window as any;
      let currentFetch = g.fetch;
      const proto = Object.getPrototypeOf(g);
      const desc =
        Object.getOwnPropertyDescriptor(g, 'fetch') ||
        (proto ? Object.getOwnPropertyDescriptor(proto, 'fetch') : null);
      if (desc && !desc.set) {
        Object.defineProperty(g, 'fetch', {
          get: () => currentFetch,
          set: (v) => {
            currentFetch = v;
          },
          configurable: true,
          enumerable: true,
        });
      }
    } catch {
      // Safe fallback
    }
  }

  public setTokens(accessToken: string | null, refreshToken: string | null): void {
    this.accessToken = accessToken;
    this.refreshToken = refreshToken;
    if (typeof window !== 'undefined') {
      try {
        if (accessToken && refreshToken) {
          sessionStorage.setItem('hg_at', btoa(accessToken));
          sessionStorage.setItem('hg_rt', btoa(refreshToken));
        } else {
          sessionStorage.removeItem('hg_at');
          sessionStorage.removeItem('hg_rt');
        }
      } catch {
        // Storage might be disabled
      }
    }
    this.notifySessionListeners(Boolean(accessToken));
  }

  public getAccessToken(): string | null {
    return this.accessToken;
  }

  public getRefreshToken(): string | null {
    return this.refreshToken;
  }

  public setCurrentEventId(eventId: string | null): void {
    this.currentEventId = eventId;
    if (typeof window !== 'undefined') {
      try {
        if (eventId) {
          sessionStorage.setItem('hg_event_id', eventId);
        } else {
          sessionStorage.removeItem('hg_event_id');
        }
      } catch {
        // Ignore
      }
    }
  }

  public getCurrentEventId(): string | null {
    return this.currentEventId;
  }

  public onSessionChange(listener: SessionChangeListener): () => void {
    this.sessionChangeListeners.push(listener);
    return () => {
      this.sessionChangeListeners = this.sessionChangeListeners.filter((l) => l !== listener);
    };
  }

  private notifySessionListeners(authenticated: boolean): void {
    this.sessionChangeListeners.forEach((listener) => listener(authenticated));
  }

  private restoreSessionFromStorage(): void {
    if (typeof window === 'undefined') return;
    try {
      const at = sessionStorage.getItem('hg_at');
      const rt = sessionStorage.getItem('hg_rt');
      const eventId = sessionStorage.getItem('hg_event_id');
      if (at && rt) {
        this.accessToken = atob(at);
        this.refreshToken = atob(rt);
      }
      if (eventId) {
        this.currentEventId = eventId;
      }
    } catch {
      // Safe fallback
    }
  }

  public clearSession(): void {
    this.setTokens(null, null);
    this.setCurrentEventId(null);
  }

  private async refreshAccessToken(): Promise<string | null> {
    if (!this.refreshToken) {
      this.clearSession();
      return null;
    }

    if (this.isRefreshing) {
      return new Promise((resolve) => {
        this.refreshSubscribers.push((token) => resolve(token));
      });
    }

    this.isRefreshing = true;

    try {
      const url = `${appConfig.apiBaseUrl}${appConfig.apiVersion}/auth/refresh`;
      const requestId = generateUUID();
      const res = await fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-Request-ID': requestId,
        },
        body: JSON.stringify({ refreshToken: this.refreshToken }),
      });

      if (!res.ok) {
        this.clearSession();
        this.refreshSubscribers.forEach((callback) => callback(null));
        this.refreshSubscribers = [];
        return null;
      }

      const data = await res.json();
      this.setTokens(data.accessToken, data.refreshToken);

      this.refreshSubscribers.forEach((callback) => callback(data.accessToken));
      this.refreshSubscribers = [];
      return data.accessToken;
    } catch {
      this.clearSession();
      this.refreshSubscribers.forEach((callback) => callback(null));
      this.refreshSubscribers = [];
      return null;
    } finally {
      this.isRefreshing = false;
    }
  }

  public async request<T>(
    endpoint: string,
    options: RequestOptions = {}
  ): Promise<ApiResponse<T>> {
    const {
      idempotencyKey,
      skipAuth = false,
      skipEventContext = false,
      query,
      headers: customHeaders,
      ...fetchOptions
    } = options;

    let urlStr = endpoint.startsWith('http')
      ? endpoint
      : `${appConfig.apiBaseUrl}${endpoint.startsWith('/api') ? '' : appConfig.apiVersion}${endpoint}`;

    if (query) {
      const url = new URL(
        urlStr,
        typeof window !== 'undefined' ? window.location.origin : 'http://localhost'
      );
      Object.entries(query).forEach(([key, val]) => {
        if (val !== undefined && val !== null && val !== '') {
          url.searchParams.set(key, String(val));
        }
      });
      urlStr = urlStr.startsWith('/')
        ? `${url.pathname}${url.search}`
        : url.toString();
    }

    const requestId = generateUUID();
    const headers = new Headers(customHeaders);

    headers.set('X-Request-ID', requestId);

    if (!headers.has('Content-Type') && fetchOptions.body && typeof fetchOptions.body === 'string') {
      headers.set('Content-Type', 'application/json');
    }

    if (!skipAuth && this.accessToken) {
      headers.set('Authorization', `Bearer ${this.accessToken}`);
    }

    if (!skipEventContext && this.currentEventId && !headers.has('X-Event-ID')) {
      headers.set('X-Event-ID', this.currentEventId);
    }

    if (idempotencyKey) {
      headers.set('Idempotency-Key', idempotencyKey.slice(0, 200));
    }

    const executeFetch = async (currentBearerToken?: string): Promise<Response> => {
      const reqHeaders = new Headers(headers);
      if (currentBearerToken) {
        reqHeaders.set('Authorization', `Bearer ${currentBearerToken}`);
      }
      return fetch(urlStr, {
        ...fetchOptions,
        headers: reqHeaders,
      });
    };

    let response: Response;
    try {
      response = await executeFetch();
    } catch (err) {
      // Safe retry for idempotent GET requests once if network glitch
      if (fetchOptions.method === 'GET' || !fetchOptions.method) {
        try {
          await new Promise((r) => setTimeout(r, 600));
          response = await executeFetch();
        } catch {
          throw ApiError.networkError(err);
        }
      } else {
        throw ApiError.networkError(err);
      }
    }

    let authErrorCode: string | null = null;
    if (response.status === 401) {
      try {
        const body = (await response.clone().json()) as {
          error?: { code?: string };
        };
        authErrorCode = body.error?.code ?? null;
      } catch {
        // A non-JSON 401 remains eligible for the normal refresh flow.
      }
    }

    // Refresh only an expired/invalid session. Definitive account failures
    // must reach the UI unchanged instead of being rewritten as a generic 401.
    const definitiveAuthFailure =
      authErrorCode === 'ACCOUNT_DISABLED' || authErrorCode === 'FORBIDDEN';
    if (
      response.status === 401 &&
      !definitiveAuthFailure &&
      !skipAuth &&
      this.refreshToken &&
      !endpoint.includes('/auth/')
    ) {
      const newAccessToken = await this.refreshAccessToken();
      if (newAccessToken) {
        try {
          response = await executeFetch(newAccessToken);
        } catch (retryErr) {
          throw ApiError.networkError(retryErr);
        }
      } else {
        throw new ApiError(
          'Votre session a expiré. Veuillez vous reconnecter.',
          'UNAUTHORIZED',
          401,
          requestId
        );
      }
    }

    // Parse pagination headers if present
    let pagination: PaginationHeaders | undefined;
    const xPage = response.headers.get('X-Page');
    const xPageSize = response.headers.get('X-Page-Size');
    const xHasNext = response.headers.get('X-Has-Next');

    if (xPage !== null && xPageSize !== null) {
      pagination = {
        page: parseInt(xPage, 10),
        pageSize: parseInt(xPageSize, 10),
        hasNext: xHasNext === 'true',
      };
    }

    if (!response.ok) {
      let errorBody: any;
      try {
        errorBody = await response.json();
      } catch {
        errorBody = undefined;
      }
      throw ApiError.fromEnvelope(response.status, errorBody);
    }

    if (response.status === 204) {
      return {
        data: null as unknown as T,
        pagination,
        headers: response.headers,
        status: response.status,
      };
    }

    const contentType = response.headers.get('content-type') || '';
    let data: T;
    if (contentType.includes('application/json')) {
      data = await response.json();
    } else {
      data = (await response.text()) as unknown as T;
    }

    return {
      data,
      pagination,
      headers: response.headers,
      status: response.status,
    };
  }
}

export const apiClient = new HttpClient();
