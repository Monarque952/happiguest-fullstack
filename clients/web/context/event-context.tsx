'use client';

import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useRef,
  useState,
} from 'react';
import { apiClient } from '@/lib/api/client';
import { authService } from '@/lib/api/auth.service';
import { EventMembership } from '@/types/event.types';
import { useAuth } from '@/context/auth-context';
import {
  getEventSelection,
  preserveEventsAfterRefreshFailure,
} from '@/lib/event-context-state';

export interface EventContextValue {
  currentEvent: EventMembership | null;
  events: EventMembership[];
  setCurrentEventId: (eventId: string | null) => void;
  isLoadingEvents: boolean;
  eventsError: unknown | null;
  refreshEvents: () => Promise<void>;
}

const EventContext = createContext<EventContextValue | undefined>(undefined);

export function EventProvider({ children }: { children: React.ReactNode }) {
  const { isAuthenticated } = useAuth();
  const [events, setEvents] = useState<EventMembership[]>([]);
  const [currentEventId, setCurrentEventIdState] = useState<string | null>(() => {
    return apiClient.getCurrentEventId();
  });
  const eventsRef = useRef<EventMembership[]>([]);
  const currentEventIdRef = useRef<string | null>(currentEventId);
  const [isLoadingEvents, setIsLoadingEvents] = useState<boolean>(false);
  const [eventsError, setEventsError] = useState<unknown | null>(null);

  const refreshEvents = useCallback(async () => {
    if (!isAuthenticated) {
      eventsRef.current = [];
      setEvents([]);
      setEventsError(null);
      return;
    }
    setIsLoadingEvents(true);
    try {
      const myEvents = await authService.getMyEvents();
      const nextEvents = myEvents || [];
      eventsRef.current = nextEvents;
      setEvents(nextEvents);
      setEventsError(null);
      const nextEventId = getEventSelection(
        nextEvents,
        apiClient.getCurrentEventId()
      );
      if (nextEventId !== currentEventIdRef.current) {
        apiClient.setCurrentEventId(nextEventId);
        currentEventIdRef.current = nextEventId;
        setCurrentEventIdState(nextEventId);
      }
    } catch (error) {
      // Preserve the last known memberships during transient failures.
      const failureState = preserveEventsAfterRefreshFailure(
        eventsRef.current,
        error
      );
      eventsRef.current = failureState.events;
      setEvents(failureState.events);
      setEventsError(failureState.error);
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
      eventsRef.current = [];
      setEvents([]);
      setEventsError(null);
      currentEventIdRef.current = null;
      setCurrentEventIdState(null);
      apiClient.setCurrentEventId(null);
    }
  }, [isAuthenticated, refreshEvents]);

  const setCurrentEventId = useCallback((eventId: string | null) => {
    apiClient.setCurrentEventId(eventId);
    currentEventIdRef.current = eventId;
    setCurrentEventIdState(eventId);
  }, []);

  const currentEvent = events.find((e) => e.eventId === currentEventId) || null;

  const value: EventContextValue = {
    currentEvent,
    events,
    setCurrentEventId,
    isLoadingEvents,
    eventsError,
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
