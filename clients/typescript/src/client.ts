import type {
  ApiErrorEnvelope,
  AuthResponse,
  CheckInResponse,
  DashboardStatistics,
  Invitation,
  Page,
  RefusalResponse,
  Table,
  User,
} from "./types.js";

export interface HappiGuestClientOptions {
  baseUrl: string;
  fetch?: typeof fetch;
  accessToken?: string;
}

export interface RequestOptions {
  eventId?: string;
  requestId?: string;
  idempotencyKey?: string;
}

export class HappiGuestApiError extends Error {
  constructor(
    public readonly status: number,
    public readonly code: string,
    message: string,
    public readonly requestId?: string,
    public readonly details?: Record<string, string>,
  ) {
    super(message);
    this.name = "HappiGuestApiError";
  }
}

export class HappiGuestClient {
  private readonly baseUrl: string;
  private readonly fetcher: typeof fetch;
  private accessToken?: string;

  constructor(options: HappiGuestClientOptions) {
    this.baseUrl = options.baseUrl.replace(/\/$/, "");
    this.fetcher = options.fetch ?? fetch;
    this.accessToken = options.accessToken;
  }

  setAccessToken(accessToken?: string): void {
    this.accessToken = accessToken;
  }

  async login(username: string, password: string, deviceId?: string): Promise<AuthResponse> {
    const result = await this.request<AuthResponse>("/api/v1/auth/login", {
      method: "POST",
      body: { username, password, deviceId },
    });
    this.accessToken = result.accessToken;
    return result;
  }

  async refresh(refreshToken: string): Promise<AuthResponse> {
    const result = await this.request<AuthResponse>("/api/v1/auth/refresh", {
      method: "POST",
      body: { refreshToken },
    });
    this.accessToken = result.accessToken;
    return result;
  }

  async me(): Promise<User> {
    return this.request<User>("/api/v1/auth/me");
  }

  async listInvitations(query = "", page = 0, size = 50, options?: RequestOptions): Promise<Page<Invitation>> {
    const params = new URLSearchParams({ query, page: String(page), size: String(size) });
    const response = await this.raw(`/api/v1/invitations?${params}`, { method: "GET" }, options);
    return { items: (await this.json<Invitation[]>(response)), page: this.pageMetadata(response) };
  }

  async resolveInvitation(qrValue: string, options?: RequestOptions): Promise<Invitation> {
    return this.request<Invitation>("/api/v1/invitations/resolve", { method: "POST", body: { qrValue } }, options);
  }

  async listTables(options?: RequestOptions): Promise<Table[]> {
    return this.request<Table[]>("/api/v1/tables", undefined, options);
  }

  async checkIn(invitationId: string, persons: number, idempotencyKey: string, deviceId?: string, options?: Omit<RequestOptions, "idempotencyKey">): Promise<CheckInResponse> {
    return this.request<CheckInResponse>("/api/v1/check-ins", {
      method: "POST",
      body: { invitationId, persons, deviceId },
    }, { ...options, idempotencyKey });
  }

  async recordRefusal(reason: string, idempotencyKey: string, invitationId?: string, qrValue?: string, deviceId?: string, options?: Omit<RequestOptions, "idempotencyKey">): Promise<RefusalResponse> {
    return this.request<RefusalResponse>("/api/v1/access-refusals", {
      method: "POST",
      body: { reason, invitationId, qrValue, deviceId },
    }, { ...options, idempotencyKey });
  }

  async dashboard(options?: RequestOptions): Promise<DashboardStatistics> {
    return this.request<DashboardStatistics>("/api/v1/statistics/dashboard", undefined, options);
  }

  private async request<T>(path: string, init?: { method?: string; body?: unknown }, options?: RequestOptions): Promise<T> {
    const response = await this.raw(path, init, options);
    return this.json<T>(response);
  }

  private async raw(path: string, init: { method?: string; body?: unknown } = {}, options?: RequestOptions): Promise<Response> {
    const headers = new Headers({ Accept: "application/json" });
    if (init.body !== undefined) {
      headers.set("Content-Type", "application/json");
    }
    if (this.accessToken) headers.set("Authorization", `Bearer ${this.accessToken}`);
    if (options?.eventId) headers.set("X-Event-ID", options.eventId);
    if (options?.requestId) headers.set("X-Request-ID", options.requestId);
    if (options?.idempotencyKey) headers.set("Idempotency-Key", options.idempotencyKey);
    const response = await this.fetcher(`${this.baseUrl}${path}`, {
      method: init.method ?? "GET",
      headers,
      body: init.body === undefined ? undefined : JSON.stringify(init.body),
    });
    if (response.ok) return response;
    let payload: ApiErrorEnvelope | undefined;
    try { payload = await response.json() as ApiErrorEnvelope; } catch { /* preserve status when the server sends no JSON */ }
    throw new HappiGuestApiError(response.status, payload?.error.code ?? "NETWORK_ERROR", payload?.error.message ?? `HTTP ${response.status}`, payload?.error.requestId, payload?.error.details);
  }

  private async json<T>(response: Response): Promise<T> {
    if (response.status === 204) return undefined as T;
    return response.json() as Promise<T>;
  }

  private pageMetadata(response: Response): { page: number; size: number; hasNext: boolean } {
    return {
      page: Number(response.headers.get("X-Page") ?? 0),
      size: Number(response.headers.get("X-Page-Size") ?? 50),
      hasNext: response.headers.get("X-Has-Next") === "true",
    };
  }
}
