export const organizerBasePath = process.env.NEXT_PUBLIC_BASE_PATH ?? "";

export function appPath(path: string): string {
  const normalized = path.startsWith("/") ? path : `/${path}`;
  return `${organizerBasePath}${normalized}` || "/";
}

export const accessCookieName = "hgo_access_token";
export const refreshCookieName = "hgo_refresh_token";
export const eventCookieName = "hgo_event_id";

export const accessCookiePath = organizerBasePath || "/";
export const refreshCookiePath = organizerBasePath ? `${organizerBasePath}/api` : "/api";
export const refreshCookieMaxAge = 60 * 60 * 24 * 30;
