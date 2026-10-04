import { NextResponse } from "next/server";
import { accessCookieName, accessCookiePath, refreshCookieMaxAge, refreshCookieName, refreshCookiePath } from "@/lib/runtime";

const apiBaseUrl = () => (process.env.HAPPIGUEST_API_BASE_URL ?? process.env.NEXT_PUBLIC_API_BASE_URL ?? "").replace(/\/$/, "");

export async function POST(request: Request) {
  const body = await request.json();
  let response: Response;
  try { response = await fetch(`${apiBaseUrl()}/api/v1/auth/login`, { method: "POST", headers: { Accept: "application/json", "Content-Type": "application/json" }, body: JSON.stringify(body), cache: "no-store" }); }
  catch { return NextResponse.json({ error: { code: "NETWORK_ERROR", message: "Le service est momentanément indisponible." } }, { status: 503 }); }
  const payload = await response.json().catch(() => ({ error: { code: "INTERNAL_ERROR", message: "Réponse API invalide." } }));
  if (!response.ok) return NextResponse.json(payload, { status: response.status });

  const result = NextResponse.json({ user: payload.user });
  const secure = process.env.NODE_ENV === "production";
  result.cookies.set(accessCookieName, payload.accessToken, { httpOnly: true, secure, sameSite: "lax", path: accessCookiePath, maxAge: 60 * 15 });
  result.cookies.set(refreshCookieName, payload.refreshToken, { httpOnly: true, secure, sameSite: "lax", path: refreshCookiePath, maxAge: refreshCookieMaxAge });
  return result;
}
