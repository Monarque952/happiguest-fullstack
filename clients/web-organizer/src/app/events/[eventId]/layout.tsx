"use client";

import { useEffect, useState } from "react";
import { OrganizerShell } from "@/components/organizer-shell";
import { getEventMemberships } from "@/lib/session";

export default function EventLayout({ children, params }: { children: React.ReactNode; params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string | null>(null); const [eventName, setEventName] = useState("Événement");
  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); void getEventMemberships().then((items) => { const match = items.find((item) => item.eventId === id); if (match) setEventName(match.eventName ?? "Événement"); }).catch(() => undefined); }); }, [params]);
  if (!eventId) return <div className="grid min-h-screen place-items-center text-sm text-[var(--muted)]">Chargement de l’événement…</div>;
  return <OrganizerShell eventId={eventId} eventName={eventName}>{children}</OrganizerShell>;
}
