"use client";

import { useEffect, useState } from "react";
import { apiFetch } from "@/lib/api";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import Link from "next/link";

export default function OnboardingPage() {
  const [mode, setMode] = useState<"signup" | "verify" | "recovery" | "reset">("signup");
  const [email, setEmail] = useState("");
  const [organization, setOrganization] = useState("");
  const [password, setPassword] = useState("");
  const [message, setMessage] = useState("");
  const [pending, setPending] = useState(false);
  useEffect(() => {
    const requested = new URLSearchParams(window.location.search).get("mode");
    if (requested !== "verify" && requested !== "reset") return;
    const timer = window.setTimeout(() => setMode(requested), 0);
    return () => window.clearTimeout(timer);
  }, []);
  const complete = mode === "verify" || mode === "reset";
  async function submit() {
    setPending(true); setMessage("");
    try {
      const token = complete ? new URLSearchParams(window.location.hash.slice(1)).get("token") : null;
      if (complete && !token) throw new Error("Lien de verification manquant.");
      await apiFetch(`/api/v1/auth/${mode}`, {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify(complete ? { token, password } : mode === "signup" ? { email, organization } : { email }),
      });
      if (complete) { window.history.replaceState(null, "", window.location.pathname); setMessage("Compte mis a jour. Vous pouvez vous connecter."); }
      else setMessage("Si la demande est admissible, vous recevrez un message.");
    } catch (e) { setMessage(e instanceof Error ? e.message : "Demande indisponible."); }
    finally { setPending(false); }
  }
  return <main className="mx-auto max-w-lg space-y-5 px-5 py-12">
    <h1 className="text-3xl font-semibold">Compte HappiGuest</h1>
    <nav className="flex flex-wrap gap-2">{(["signup", "recovery"] as const).map(m => <Button key={m} variant="secondary" onClick={() => { setMode(m); setMessage(""); }}>{m === "signup" ? "Inscription" : "Recuperation"}</Button>)}</nav>
    <form className="space-y-4" onSubmit={e => { e.preventDefault(); void submit(); }}>
      {!complete && <label className="block">Email<Input type="email" required value={email} onChange={e => setEmail(e.target.value)} /></label>}
      {mode === "signup" && <label className="block">Organisation<Input required value={organization} onChange={e => setOrganization(e.target.value)} /></label>}
      {complete && <label className="block">Nouveau mot de passe<Input type="password" required minLength={10} maxLength={128} autoComplete="new-password" value={password} onChange={e => setPassword(e.target.value)} /></label>}
      <Button disabled={pending} type="submit">Continuer</Button>
    </form>
    {message && <p role="status">{message}</p>}
    <Link href="/login">Connexion</Link>
  </main>;
}
