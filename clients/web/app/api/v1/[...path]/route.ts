import { NextRequest, NextResponse } from 'next/server';
import { getBackendBaseUrl } from '@/lib/server/backend-url';

const ACCESS_COOKIE = 'hg_access';
const REFRESH_COOKIE = 'hg_refresh';
const DEFAULT_ACCESS_MAX_AGE = 15 * 60;
const DEFAULT_REFRESH_MAX_AGE = 30 * 24 * 60 * 60;

type SessionPayload = {
  accessToken: string;
  refreshToken: string;
  accessTokenExpiresAt?: string;
};

function cookieOptions(maxAge: number) {
  return {
    httpOnly: true,
    secure: process.env.NODE_ENV === 'production',
    sameSite: 'lax' as const,
    path: '/',
    maxAge,
  };
}

function accessMaxAge(expiresAt?: string): number {
  if (!expiresAt) return DEFAULT_ACCESS_MAX_AGE;
  const seconds = Math.floor((Date.parse(expiresAt) - Date.now()) / 1000);
  return Math.max(1, seconds);
}

function stripSessionTokens(payload: unknown): unknown {
  if (!payload || typeof payload !== 'object' || Array.isArray(payload)) return payload;
  const copy = { ...(payload as Record<string, unknown>) };
  delete copy.accessToken;
  delete copy.refreshToken;
  return copy;
}

function sessionFrom(payload: unknown): SessionPayload | null {
  if (!payload || typeof payload !== 'object' || Array.isArray(payload)) return null;
  const candidate = payload as Record<string, unknown>;
  if (typeof candidate.accessToken !== 'string' || typeof candidate.refreshToken !== 'string') {
    return null;
  }
  return {
    accessToken: candidate.accessToken,
    refreshToken: candidate.refreshToken,
    accessTokenExpiresAt:
      typeof candidate.accessTokenExpiresAt === 'string'
        ? candidate.accessTokenExpiresAt
        : undefined,
  };
}

function applySessionCookies(response: NextResponse, session: SessionPayload): void {
  response.cookies.set(ACCESS_COOKIE, session.accessToken, cookieOptions(accessMaxAge(session.accessTokenExpiresAt)));
  response.cookies.set(REFRESH_COOKIE, session.refreshToken, cookieOptions(DEFAULT_REFRESH_MAX_AGE));
}

function clearSessionCookies(response: NextResponse): void {
  response.cookies.set(ACCESS_COOKIE, '', { ...cookieOptions(0), maxAge: 0 });
  response.cookies.set(REFRESH_COOKIE, '', { ...cookieOptions(0), maxAge: 0 });
}

async function readJson(response: Response): Promise<unknown> {
  try {
    return await response.clone().json();
  } catch {
    return null;
  }
}

async function handleProxy(
  req: NextRequest,
  { params }: { params: Promise<{ path: string[] }> }
) {
  try {
    const { path } = await params;
    const pathString = Array.isArray(path) ? path.join('/') : '';
    const search = req.nextUrl.search;
    const baseUrl = getBackendBaseUrl();
    const targetUrl = `${baseUrl}/api/v1/${pathString}${search}`;
    const accessToken = req.cookies.get(ACCESS_COOKIE)?.value;
    const refreshToken = req.cookies.get(REFRESH_COOKIE)?.value;
    const isRefresh = pathString === 'auth/refresh';
    const isLogout = pathString === 'auth/logout';
    const isLogin = pathString === 'auth/login';

    const forwardedHeaders: Record<string, string> = {};
    for (const header of ['authorization', 'content-type', 'x-request-id', 'x-event-id', 'idempotency-key', 'accept']) {
      const val = req.headers.get(header);
      if (val) forwardedHeaders[header] = val;
    }
    if (accessToken && !forwardedHeaders.authorization) {
      forwardedHeaders.authorization = `Bearer ${accessToken}`;
    }

    let body: ArrayBuffer | undefined;
    if (!['GET', 'HEAD'].includes(req.method)) {
      body = await req.arrayBuffer();
    }

    if ((isRefresh || isLogout) && refreshToken) {
      body = new TextEncoder().encode(JSON.stringify({ refreshToken })).buffer;
      forwardedHeaders['content-type'] = 'application/json';
    }

    const execute = (headers: Record<string, string>) => fetch(targetUrl, {
      method: req.method,
      headers,
      body,
      cache: 'no-store',
    });

    let backendResponse = await execute(forwardedHeaders);
    let rotatedSession: SessionPayload | null = null;

    if (backendResponse.status === 401 && accessToken && refreshToken && !isLogin && !isRefresh && !isLogout) {
      const refreshResponse = await fetch(`${baseUrl}/api/v1/auth/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'X-Request-ID': crypto.randomUUID() },
        body: JSON.stringify({ refreshToken }),
        cache: 'no-store',
      });
      const refreshedPayload = await readJson(refreshResponse);
      rotatedSession = refreshResponse.ok ? sessionFrom(refreshedPayload) : null;
      if (rotatedSession) {
        const retryHeaders = { ...forwardedHeaders, authorization: `Bearer ${rotatedSession.accessToken}` };
        backendResponse = await execute(retryHeaders);
      }
    }

    const responsePayload = await readJson(backendResponse);
    const responseHeaders = new Headers();
    for (const header of ['content-type', 'x-request-id', 'x-page', 'x-page-size', 'x-has-next', 'cache-control']) {
      const val = backendResponse.headers.get(header);
      if (val) responseHeaders.set(header, val);
    }

    const responseBody = backendResponse.status === 204
      ? null
      : (isLogin || isRefresh ? stripSessionTokens(responsePayload) : responsePayload);
    const response = new NextResponse(
      responseBody === null ? null : JSON.stringify(responseBody),
      { status: backendResponse.status, statusText: backendResponse.statusText, headers: responseHeaders }
    );

    if (backendResponse.ok && (isLogin || isRefresh)) {
      const session = sessionFrom(responsePayload);
      if (session) applySessionCookies(response, session);
    } else if (rotatedSession) {
      applySessionCookies(response, rotatedSession);
    }
    if (isLogout) clearSessionCookies(response);

    return response;
  } catch (err) {
    console.error('[API Proxy Error]', err);
    return NextResponse.json(
      { error: { code: 'BACKEND_COMMUNICATION_ERROR', message: 'Impossible de communiquer avec le backend HappiGuest.' } },
      { status: 502 }
    );
  }
}

export {
  handleProxy as GET,
  handleProxy as POST,
  handleProxy as PUT,
  handleProxy as PATCH,
  handleProxy as DELETE,
};
