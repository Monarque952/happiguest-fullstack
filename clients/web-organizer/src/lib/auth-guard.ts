export function requiresAuthentication(pathname: string): boolean {
  return pathname === "/profile" || pathname === "/events" || pathname.startsWith("/events/");
}

export function getPostLoginPath(user: { mustChangePassword: boolean }): string {
  return user.mustChangePassword ? "/profile?forcePasswordChange=1" : "/events";
}
