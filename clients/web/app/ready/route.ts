import { NextResponse } from 'next/server';
import { getBackendBaseUrl } from '@/lib/server/backend-url';

export async function GET() {
  try {
    const res = await fetch(`${getBackendBaseUrl()}/ready`, { cache: 'no-store' });
    const text = await res.text();
    return new NextResponse(text, { status: res.status });
  } catch {
    return NextResponse.json({ status: 'not_ready' }, { status: 503 });
  }
}
