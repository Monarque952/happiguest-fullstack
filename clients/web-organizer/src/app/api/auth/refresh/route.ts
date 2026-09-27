import { cookies } from "next/headers";
import { NextResponse } from "next/server";

const apiBaseUrl = () => (process.env.HAPPIGUEST_API_BASE_URL ?? process.env.NEXT_PUBLIC_API_BASE_URL ?? "").replace(/\/$/, "");

export async function POST() {
  const refreshToken = (await cookies()).get("hg_refresh_token")?.value;
  if (!refreshToken) return NextResponse.json({ error: { code: "UNAUTHORIZED", message: "Session expirée." } }, { status: 401 });
  try {
    const response = await fetch(`${apiBaseUrl()}/api/v1/auth/refresh`, { method: "POST", headers: { Accept: "application/json", "Content-Type": "application/json" }, body: JSON.stringify({ refreshToken }), cache: "no-store" });
    const payload = await response.json().catch(() => ({ error: { code: "INTERNAL_ERROR", message: "Réponse API invalide." } }));
    if (!response.ok) return NextResponse.json(payload, { status: response.status });
    const result = NextResponse.json({ user: payload.user }); const secure = process.env.NODE_ENV === "production";
    result.cookies.set("hg_access_token", payload.accessToken, { httpOnly: true, secure, sameSite: "lax", path: "/", maxAge: 60 * 15 });
    result.cookies.set("hg_refresh_token", payload.refreshToken, { httpOnly: true, secure, sameSite: "lax", path: "/api", maxAge: 60 * 60 * 24 * 7 });
    return result;
  } catch { return NextResponse.json({ error: { code: "NETWORK_ERROR", message: "Le service est momentanément indisponible." } }, { status: 503 }); }
}
