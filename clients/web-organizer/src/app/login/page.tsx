"use client";

import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { appPath } from "@/lib/runtime";
import { getPostLoginPath } from "@/lib/auth-guard";

export default function LoginPage() {
  const router = useRouter();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [pending, setPending] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setPending(true); setError(null);
    const response = await fetch(appPath("/api/auth/login"), { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ username, password }) });
    if (!response.ok) {
      const payload = await response.json().catch(() => undefined);
      setError(payload?.error?.message ?? "Impossible de vous connecter."); setPending(false); return;
    }
    const payload = await response.json().catch(() => ({ user: { mustChangePassword: false } }));
    router.replace(getPostLoginPath(payload.user)); router.refresh();
  }

  return <main className="grid min-h-screen place-items-center px-5 py-10">
    <section className="fade-in w-full max-w-md border-y border-[var(--line)] py-10 sm:border-x sm:px-10">
      <div className="mb-10"><p className="mb-3 text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">HappiGuest</p><h1 className="text-3xl font-semibold tracking-tight">Votre espace événement</h1><p className="mt-3 text-sm leading-6 text-[var(--muted)]">Préparez vos invitations et suivez votre événement depuis un espace simple et partagé.</p></div>
      {error && <Alert tone="danger" className="mb-6">{error}</Alert>}
      <form className="space-y-5" onSubmit={submit}>
        <label className="block text-sm font-semibold">Identifiant<Input className="mt-2" value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" required /></label>
        <label className="block text-sm font-semibold">Mot de passe<Input className="mt-2" type="password" value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" required /></label>
        <Button className="w-full" type="submit" disabled={pending}>{pending ? "Connexion…" : "Se connecter"}</Button>
      </form>
    </section>
  </main>;
}
