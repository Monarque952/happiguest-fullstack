'use client';

import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
} from 'react';
import { apiClient } from '@/lib/api/client';
import { authService } from '@/lib/api/auth.service';
import { EventMembership } from '@/types/event.types';
import { useAuth } from '@/context/auth-context';

export interface EventContextValue {
  currentEvent: EventMembership | null;
  events: EventMembership[];
  setCurrentEventId: (eventId: string | null) => void;
  isLoadingEvents: boolean;
  refreshEvents: () => Promise<void>;
}

const EventContext = createContext<EventContextValue | undefined>(undefined);

export function EventProvider({ children }: { children: React.ReactNode }) {
  const { isAuthenticated } = useAuth();
  const [events, setEvents] = useState<EventMembership[]>([]);
  const [currentEventId, setCurrentEventIdState] = useState<string | null>(() => {
    return apiClient.getCurrentEventId();
  });
  const [isLoadingEvents, setIsLoadingEvents] = useState<boolean>(false);

  const refreshEvents = useCallback(async () => {
    if (!isAuthenticated) {
      setEvents([]);
      return;
    }
    setIsLoadingEvents(true);
    try {
      const myEvents = await authService.getMyEvents();
      setEvents(myEvents || []);
      // If currentEventId is not set, or is no longer in active events, pick first active
      const activeEvents = (myEvents || []).filter((e) => e.status === 'ACTIVE');
      if (activeEvents.length > 0) {
        const stored = apiClient.getCurrentEventId();
        const exists = activeEvents.some((e) => e.eventId === stored);
        if (!exists) {
          const first = activeEvents[0].eventId;
          apiClient.setCurrentEventId(first);
          setCurrentEventIdState(first);
        }
      }
    } catch {
      // Safe fallback if endpoint is not available or user has no memberships
      setEvents([]);
    } finally {
      setIsLoadingEvents(false);
    }
  }, [isAuthenticated]);

  useEffect(() => {
    if (isAuthenticated) {
      // This effect intentionally synchronizes the authenticated event scope.
      // The fetch is asynchronous; the rule otherwise flags the call site rather than the updates.
      // eslint-disable-next-line react-hooks/set-state-in-effect
      void refreshEvents();
    } else {
      setEvents([]);
      setCurrentEventIdState(null);
      apiClient.setCurrentEventId(null);
    }
  }, [isAuthenticated, refreshEvents]);

  const setCurrentEventId = useCallback((eventId: string | null) => {
    apiClient.setCurrentEventId(eventId);
    setCurrentEventIdState(eventId);
  }, []);

  const currentEvent = events.find((e) => e.eventId === currentEventId) || null;

  const value: EventContextValue = {
    currentEvent,
    events,
    setCurrentEventId,
    isLoadingEvents,
    refreshEvents,
  };

  return <EventContext.Provider value={value}>{children}</EventContext.Provider>;
}

export function useEvent(): EventContextValue {
  const context = useContext(EventContext);
  if (!context) {
    throw new Error('useEvent must be used within an EventProvider');
  }
  return context;
}
