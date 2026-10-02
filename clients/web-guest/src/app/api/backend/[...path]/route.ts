import { NextResponse } from "next/server";

const apiBaseUrl = () =>
  (process.env.HAPPIGUEST_API_BASE_URL ?? process.env.NEXT_PUBLIC_API_BASE_URL ?? "").replace(/\/$/, "");

async function proxy(request: Request, context: { params: Promise<{ path: string[] }> }) {
  const { path } = await context.params;
  if (path[0] !== "api" || path[1] !== "v1" || path[2] !== "public") {
    return NextResponse.json({ error: { code: "NOT_FOUND", message: "Route introuvable." } }, { status: 404 });
  }
  const source = new URL(request.url);
  const base = apiBaseUrl();
  if (!base) {
    return NextResponse.json(
      { error: { code: "CONFIGURATION_ERROR", message: "Le service est momentanément indisponible." } },
      { status: 503 },
    );
  }

  const target = `${base}/${path.join("/")}${source.search}`;
  const headers = new Headers();
  for (const name of ["accept", "content-type", "authorization", "idempotency-key", "x-request-id"]) {
    const value = request.headers.get(name);
    if (value) headers.set(name, value);
  }

  try {
    const upstream = await fetch(target, {
      method: request.method,
      headers,
      body: request.method === "GET" || request.method === "HEAD" ? undefined : await request.arrayBuffer(),
      cache: "no-store",
    });
    const responseHeaders = new Headers(upstream.headers);
    responseHeaders.delete("content-encoding");
    return new NextResponse(upstream.body, { status: upstream.status, headers: responseHeaders });
  } catch {
    return NextResponse.json(
      { error: { code: "NETWORK_ERROR", message: "Le service est momentanément indisponible." } },
      { status: 503 },
    );
  }
}

export const GET = proxy;
export const POST = proxy;
export const PUT = proxy;
