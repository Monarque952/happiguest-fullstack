export function requiresAuthentication(pathname: string): boolean {
  return pathname === "/profile" || pathname === "/events" || pathname.startsWith("/events/");
}
