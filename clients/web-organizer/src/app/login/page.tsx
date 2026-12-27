"use client";

import { FormEvent, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { LoginShell } from "@/components/auth/login-shell";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { appPath } from "@/lib/runtime";
import { getLoginErrorMessage } from "@/lib/ui-state";

export default function LoginPage() {
  const router = useRouter();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [pending, setPending] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setPending(true);
    setError(null);
    try {
      const response = await fetch(appPath("/api/auth/login"), {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username: username.trim(), password }),
      });
      if (!response.ok) {
        const payload = await response.json().catch(() => undefined);
        setError(getLoginErrorMessage(payload));
        return;
      }
      router.replace("/events");
      router.refresh();
    } catch {
      setError("Le service est momentanément indisponible. Réessayez.");
    } finally {
      setPending(false);
    }
  }

  return (
    <LoginShell
      eyebrow="Espace organisateur"
      title="Préparez un accueil qui reste lisible."
      description="Préparez vos événements, vos invités et les informations utiles à l'équipe depuis un espace unique."
    >
      <div className="max-w-md">
        <div className="mb-9">
          <div className="mb-4 flex items-center gap-2 text-[11px] font-semibold uppercase tracking-[0.2em] text-[var(--hg-violet)]">
            <span className="size-2 rounded-full bg-[var(--hg-violet)]" aria-hidden="true" />
            Connexion organisateur
          </div>
          <h2 className="text-3xl font-semibold tracking-[-0.035em] text-[var(--hg-ink)] sm:text-4xl">
            Votre espace événement
          </h2>
          <p className="mt-4 max-w-md text-sm leading-6 text-[var(--hg-muted)] sm:text-base">
            Préparez vos invitations, suivez les réponses et partagez le bon contexte avec votre équipe d&apos;accueil.
          </p>
        </div>

        {error && <Alert tone="danger" className="mb-7">{error}</Alert>}

        <form className="space-y-6" onSubmit={submit}>
          <label className="block text-sm font-semibold text-[var(--hg-ink)]">
            Identifiant
            <Input
              className="mt-2 min-h-13 rounded-xl px-4 text-base focus:border-[var(--hg-violet)] focus:ring-4 focus:ring-[var(--hg-violet)]/12"
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              autoComplete="username"
              required
              disabled={pending}
            />
          </label>
          <label className="block text-sm font-semibold text-[var(--hg-ink)]">
            Mot de passe
            <Input
              className="mt-2 min-h-13 rounded-xl px-4 text-base focus:border-[var(--hg-violet)] focus:ring-4 focus:ring-[var(--hg-violet)]/12"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              autoComplete="current-password"
              type="password"
              required
              disabled={pending}
            />
          </label>
          <Button
            className="min-h-13 w-full rounded-xl bg-[var(--hg-violet)] text-sm hover:bg-[var(--hg-violet-dark)] focus:ring-4 focus:ring-[var(--hg-violet)]/20"
            type="submit"
            disabled={pending}
          >
            {pending ? "Connexion…" : "Se connecter"}
          </Button>
        </form>

        <Link className="mt-4 block text-sm underline" href="/onboarding">Creer un compte ou recuperer l acces</Link>
        <p className="mt-8 border-t border-[var(--hg-line)] pt-5 text-xs leading-5 text-[var(--hg-muted)]">
          Vos événements et vos invités restent accessibles selon les droits associés à votre compte.
        </p>
      </div>
    </LoginShell>
  );
}
