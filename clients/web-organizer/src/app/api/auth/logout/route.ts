import { cookies } from "next/headers";
import { NextResponse } from "next/server";

export async function POST() {
  const access = (await cookies()).get("hg_access_token")?.value;
  const base = (process.env.HAPPIGUEST_API_BASE_URL ?? process.env.NEXT_PUBLIC_API_BASE_URL ?? "").replace(/\/$/, "");
  if (access && base) await fetch(`${base}/api/v1/auth/logout`, { method: "POST", headers: { Authorization: `Bearer ${access}`, Accept: "application/json" } }).catch(() => undefined);
  const result = NextResponse.json({ ok: true });
  result.cookies.delete("hg_access_token");
  result.cookies.delete("hg_refresh_token");
  result.cookies.delete("hg_event_id");
  return result;
}
