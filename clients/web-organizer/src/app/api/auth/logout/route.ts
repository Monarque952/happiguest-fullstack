import { cookies } from "next/headers";
import { NextResponse } from "next/server";
import { accessCookieName, accessCookiePath, eventCookieName, refreshCookieName, refreshCookiePath } from "@/lib/runtime";

export async function POST() {
  const access = (await cookies()).get(accessCookieName)?.value;
  const base = (process.env.HAPPIGUEST_API_BASE_URL ?? process.env.NEXT_PUBLIC_API_BASE_URL ?? "").replace(/\/$/, "");
  if (access && base) await fetch(`${base}/api/v1/auth/logout`, { method: "POST", headers: { Authorization: `Bearer ${access}`, Accept: "application/json" } }).catch(() => undefined);
  const result = NextResponse.json({ ok: true });
  result.cookies.set(accessCookieName, "", { httpOnly: true, secure: process.env.NODE_ENV === "production", sameSite: "lax", path: accessCookiePath, maxAge: 0 });
  result.cookies.set(refreshCookieName, "", { httpOnly: true, secure: process.env.NODE_ENV === "production", sameSite: "lax", path: refreshCookiePath, maxAge: 0 });
  result.cookies.set(eventCookieName, "", { httpOnly: true, secure: process.env.NODE_ENV === "production", sameSite: "lax", path: accessCookiePath, maxAge: 0 });
  return result;
}
