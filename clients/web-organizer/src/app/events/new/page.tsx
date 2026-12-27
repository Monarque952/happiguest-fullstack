"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { apiFetch } from "@/lib/api";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

type Organization = { id: string; name: string };
export default function NewEventPage() {
  const router = useRouter();
  const [orgs, setOrgs] = useState<Organization[]>([]);
  const [org, setOrg] = useState("");
  const [name, setName] = useState("");
  const [zone, setZone] = useState("Africa/Lubumbashi");
  const [type, setType] = useState("OTHER");
  const [start, setStart] = useState("");
  const [end, setEnd] = useState("");
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);
  useEffect(() => { apiFetch<Organization[]>("/api/v1/me/organizations").then(setOrgs).catch(e => setError(e.message)); }, []);
  async function submit() {
    setPending(true); setError("");
    try {
      const event = await apiFetch<{ id: string }>("/api/v1/organizations/" + org + "/events", {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, timeZone: zone, eventType: type, startsAt: start ? new Date(start).toISOString() : null, endsAt: end ? new Date(end).toISOString() : null }),
      });
      router.push("/events/" + event.id);
    } catch (e) { setError(e instanceof Error ? e.message : "Création impossible."); }
    finally { setPending(false); }
  }
  return <main className="mx-auto max-w-xl space-y-5 px-5 py-12">
    <h1 className="text-3xl font-semibold">Créer un événement</h1>
    <p>Le brouillon reste modifiable avant publication.</p>
    <form className="space-y-4" onSubmit={e => { e.preventDefault(); void submit(); }}>
      <label className="block">Organisation<select required className="block w-full border p-3" value={org} onChange={e => setOrg(e.target.value)}><option value="">Choisir</option>{orgs.map(o => <option key={o.id} value={o.id}>{o.name}</option>)}</select></label>
      <label className="block">Nom<Input required value={name} onChange={e => setName(e.target.value)} /></label>
      <label className="block">Fuseau horaire<Input required value={zone} onChange={e => setZone(e.target.value)} /></label>
      <p className="text-sm">Les dates saisies utilisent le fuseau de votre appareil.</p>
      <label className="block">Type<select className="block w-full border p-3" value={type} onChange={e => setType(e.target.value)}>{["OTHER", "WEDDING", "CORPORATE", "PRIVATE", "PUBLIC"].map(t => <option key={t}>{t}</option>)}</select></label>
      <label className="block">Début<Input type="datetime-local" value={start} onChange={e => setStart(e.target.value)} /></label>
      <label className="block">Fin<Input type="datetime-local" value={end} onChange={e => setEnd(e.target.value)} /></label>
      <Button type="submit" disabled={pending || !org}>Créer le brouillon</Button>
    </form>
    {error && <p role="alert">{error}</p>}
  </main>;
}
