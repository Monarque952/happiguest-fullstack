import { NextResponse, type NextRequest } from "next/server";
import { requiresAuthentication } from "@/lib/auth-guard";
import { accessCookieName, appPath } from "@/lib/runtime";

export function proxy(request: NextRequest) {
  if (!requiresAuthentication(request.nextUrl.pathname)) return NextResponse.next();
  if (request.cookies.has(accessCookieName)) return NextResponse.next();
  const login = new URL(appPath("/login"), request.url);
  login.searchParams.set("returnTo", request.nextUrl.pathname);
  return NextResponse.redirect(login);
}

export const config = { matcher: ["/profile", "/events/:path*"] };
