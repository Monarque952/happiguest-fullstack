import { NextRequest, NextResponse } from 'next/server';

const BACKEND_BASE_URL =
  process.env.HAPPIGUEST_BACKEND_URL ||
  'https://happiguest.happinesskolwezi.com';

async function handleProxy(
  req: NextRequest,
  { params }: { params: Promise<{ path: string[] }> }
) {
  try {
    const { path } = await params;
    const pathString = Array.isArray(path) ? path.join('/') : '';
    const search = req.nextUrl.search;
    const targetUrl = `${BACKEND_BASE_URL}/api/v1/${pathString}${search}`;

    const forwardedHeaders: Record<string, string> = {};

    // Forward crucial request headers
    const headersToForward = [
      'authorization',
      'content-type',
      'x-request-id',
      'x-event-id',
      'idempotency-key',
      'accept',
    ];

    for (const header of headersToForward) {
      const val = req.headers.get(header);
      if (val) {
        forwardedHeaders[header] = val;
      }
    }

    let body: ArrayBuffer | undefined = undefined;
    if (!['GET', 'HEAD'].includes(req.method)) {
      body = await req.arrayBuffer();
    }

    const backendResponse = await fetch(targetUrl, {
      method: req.method,
      headers: forwardedHeaders,
      body,
      cache: 'no-store',
    });

    const responseHeaders = new Headers();
    const responseHeadersToForward = [
      'content-type',
      'x-request-id',
      'x-page',
      'x-page-size',
      'x-has-next',
      'cache-control',
    ];

    for (const h of responseHeadersToForward) {
      const val = backendResponse.headers.get(h);
      if (val) {
        responseHeaders.set(h, val);
      }
    }

    const responseBody = await backendResponse.arrayBuffer();

    return new NextResponse(responseBody, {
      status: backendResponse.status,
      statusText: backendResponse.statusText,
      headers: responseHeaders,
    });
  } catch (err: any) {
    console.error('[API Proxy Error]', err);
    return NextResponse.json(
      {
        error: {
          code: 'BACKEND_COMMUNICATION_ERROR',
          message:
            err?.message ||
            'Impossible de communiquer avec le backend HappiGuest.',
        },
      },
      { status: 502 }
    );
  }
}

export {
  handleProxy as GET,
  handleProxy as POST,
  handleProxy as PUT,
  handleProxy as PATCH,
  handleProxy as DELETE,
};
