import { beforeEach, describe, expect, it, vi } from 'vitest';
import { invitationAnalyticsService } from '@/lib/api/invitation-analytics.service';

describe('Invitation analytics service', () => {
  beforeEach(() => vi.restoreAllMocks());

  it('consomme analytics et synthèse RSVP dans le contexte événementiel', async () => {
    const urls: string[] = [];
    vi.spyOn(global, 'fetch').mockImplementation(async (url) => {
      urls.push(String(url));
      const body = String(url).includes('analytics')
        ? { invitationsTotal: 4, invitationsWithUnifiedQr: 4, invitationsWithGuestLink: 4, rsvpPending: 1, rsvpAccepted: 2, rsvpDeclined: 1, confirmedGuests: 3, admittedPeople: 1, refusedAttempts: 0, importedBatches: 1, quotaConsumed: 4 }
        : { invitationsTotal: 4, pending: 1, accepted: 2, declined: 1, confirmedGuests: 3 };
      return new Response(JSON.stringify(body), { status: 200, headers: { 'Content-Type': 'application/json' } });
    });

    const analytics = await invitationAnalyticsService.getAnalytics('event-1');
    const summary = await invitationAnalyticsService.getRsvpSummary('event-1');

    expect(analytics.confirmedGuests).toBe(3);
    expect(summary.accepted).toBe(2);
    expect(urls).toEqual([
      expect.stringContaining('/events/event-1/invitations/analytics'),
      expect.stringContaining('/events/event-1/rsvp-summary'),
    ]);
  });
});
