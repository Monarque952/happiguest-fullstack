import { NextResponse, type NextRequest } from "next/server";
import { requiresAuthentication } from "@/lib/auth-guard";

export function proxy(request: NextRequest) {
  if (!requiresAuthentication(request.nextUrl.pathname)) return NextResponse.next();
  if (request.cookies.has("hg_access_token")) return NextResponse.next();
  const login = new URL("/login", request.url);
  login.searchParams.set("returnTo", request.nextUrl.pathname);
  return NextResponse.redirect(login);
}

export const config = { matcher: ["/profile", "/events/:path*"] };
