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
  private currentEventId: string | null = null;
  private sessionChangeListeners: SessionChangeListener[] = [];

  constructor() {
    this.restoreEventFromStorage();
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
        // Storage might be disabled; the in-memory value remains usable.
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

  private restoreEventFromStorage(): void {
    if (typeof window === 'undefined') return;
    try {
      this.currentEventId = sessionStorage.getItem('hg_event_id');
    } catch {
      // Safe fallback.
    }
  }

  public clearSession(): void {
    this.setCurrentEventId(null);
    this.notifySessionListeners(false);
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

    if (!skipEventContext && this.currentEventId && !headers.has('X-Event-ID')) {
      headers.set('X-Event-ID', this.currentEventId);
    }

    if (idempotencyKey) {
      headers.set('Idempotency-Key', idempotencyKey.slice(0, 200));
    }

    const executeFetch = () => fetch(urlStr, {
      ...fetchOptions,
      headers,
      credentials: 'include',
    });

    let response: Response;
    try {
      response = await executeFetch();
    } catch (err) {
      if (fetchOptions.method === 'GET' || !fetchOptions.method) {
        try {
          await new Promise((resolve) => setTimeout(resolve, 600));
          response = await executeFetch();
        } catch {
          throw ApiError.networkError(err);
        }
      } else {
        throw ApiError.networkError(err);
      }
    }

    if (response.status === 401 && !skipAuth && !endpoint.includes('/auth/login')) {
      this.notifySessionListeners(false);
    }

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
      let errorBody: unknown;
      try {
        errorBody = await response.json();
      } catch {
        errorBody = undefined;
      }
      throw ApiError.fromEnvelope(response.status, errorBody as Parameters<typeof ApiError.fromEnvelope>[1]);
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
    const data = contentType.includes('application/json')
      ? await response.json() as T
      : await response.text() as T;

    return {
      data,
      pagination,
      headers: response.headers,
      status: response.status,
    };
  }
}

export const apiClient = new HttpClient();
