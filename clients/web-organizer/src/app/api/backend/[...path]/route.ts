import { cookies } from "next/headers";
import { NextResponse } from "next/server";
import { accessCookieName } from "@/lib/runtime";

const apiBaseUrl = () => (process.env.HAPPIGUEST_API_BASE_URL ?? process.env.NEXT_PUBLIC_API_BASE_URL ?? "").replace(/\/$/, "");

async function proxy(request: Request, context: { params: Promise<{ path: string[] }> }) {
  const { path } = await context.params;
  const source = new URL(request.url);
  const target = `${apiBaseUrl()}/${path.join("/")}${source.search}`;
  const session = await cookies();
  const headers = new Headers(request.headers);
  const access = session.get(accessCookieName)?.value;
  if (access) headers.set("Authorization", `Bearer ${access}`);
  headers.delete("host");

  try {
    const upstream = await fetch(target, { method: request.method, headers, body: request.method === "GET" || request.method === "HEAD" ? undefined : await request.arrayBuffer(), cache: "no-store" });
    const responseHeaders = new Headers(upstream.headers);
    responseHeaders.delete("content-encoding");
    return new NextResponse(upstream.body, { status: upstream.status, headers: responseHeaders });
  } catch {
    return NextResponse.json({ error: { code: "NETWORK_ERROR", message: "Le service est momentanément indisponible." } }, { status: 503 });
  }
}

export const GET = proxy;
export const POST = proxy;
export const PATCH = proxy;
export const PUT = proxy;
export const DELETE = proxy;
