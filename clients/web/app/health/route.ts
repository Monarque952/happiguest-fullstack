import { NextResponse } from 'next/server';
import { getBackendBaseUrl } from '@/lib/server/backend-url';

export async function GET() {
  try {
    const res = await fetch(`${getBackendBaseUrl()}/health`, { cache: 'no-store' });
    const text = await res.text();
    return new NextResponse(text, { status: res.status });
  } catch {
    return NextResponse.json({ status: 'error' }, { status: 503 });
  }
}
