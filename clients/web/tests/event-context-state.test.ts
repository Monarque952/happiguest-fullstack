import { describe, expect, it } from 'vitest';
import {
  getEventSelection,
  preserveEventsAfterRefreshFailure,
} from '@/lib/event-context-state';
import { EventMembership } from '@/types/event.types';

const events: EventMembership[] = [
  {
    id: 'membership-1',
    eventId: 'event-1',
    eventName: 'Événement 1',
    organizationId: 'org-1',
    role: 'ADMIN',
    status: 'ACTIVE',
    expiresAt: null,
  },
  {
    id: 'membership-2',
    eventId: 'event-2',
    eventName: 'Événement 2',
    organizationId: 'org-1',
    role: 'ADMIN',
    status: 'EXPIRED',
    expiresAt: null,
  },
  {
    id: 'membership-3',
    eventId: 'event-3',
    eventName: 'Événement archivé',
    organizationId: 'org-1',
    role: 'ADMIN',
    status: 'ACTIVE',
    eventStatus: 'ARCHIVED',
    expiresAt: null,
  },
];

describe('état du contexte événementiel', () => {
  it('conserve la sélection stockée lorsqu’elle correspond à un événement actif', () => {
    expect(getEventSelection(events, 'event-1')).toBe('event-1');
  });

  it('sélectionne le premier événement actif si la sélection stockée est absente ou invalide', () => {
    expect(getEventSelection(events, null)).toBe('event-1');
    expect(getEventSelection(events, 'event-2')).toBe('event-1');
  });

  it('ignore une membership active rattachée à un événement archivé', () => {
    expect(getEventSelection(events, 'event-3')).toBe('event-1');
  });

  it('conserve les événements déjà chargés lorsqu’une actualisation échoue', () => {
    const error = new Error('réseau indisponible');

    expect(preserveEventsAfterRefreshFailure(events, error)).toEqual({
      events,
      error,
    });
  });
});
