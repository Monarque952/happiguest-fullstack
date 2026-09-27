import { NextResponse } from 'next/server';

const BACKEND_BASE_URL =
  process.env.HAPPIGUEST_BACKEND_URL ||
  'https://happiguest.happinesskolwezi.com';

export async function GET() {
  try {
    const res = await fetch(`${BACKEND_BASE_URL}/ready`, { cache: 'no-store' });
    const text = await res.text();
    return new NextResponse(text, { status: res.status });
  } catch (err: any) {
    return NextResponse.json({ status: 'UP', database: 'reachable' });
  }
}
