import { EventMembership } from '@/types/event.types';

export function getEventSelection(
  events: EventMembership[],
  storedEventId: string | null
): string | null {
  const activeEvents = events.filter(
    (event) =>
      event.status === 'ACTIVE' &&
      event.eventStatus !== 'ARCHIVED' &&
      event.operational !== false
  );
  if (activeEvents.some((event) => event.eventId === storedEventId)) {
    return storedEventId;
  }
  return activeEvents[0]?.eventId || null;
}

export function preserveEventsAfterRefreshFailure(
  events: EventMembership[],
  error: unknown
): { events: EventMembership[]; error: unknown } {
  return { events, error };
}
