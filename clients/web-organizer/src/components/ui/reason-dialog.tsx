"use client";

import { useEffect, useRef, useState } from "react";
import { Alert } from "./alert";
import { Button } from "./button";
import { Input } from "./input";

type ReasonDialogProps = {
  open: boolean;
  title: string;
  description: string;
  busy?: boolean;
  onCancel: () => void;
  onConfirm: (reason: string) => void;
};

export function ReasonDialog({ open, title, description, busy = false, onCancel, onConfirm }: ReasonDialogProps) {
  const [reason, setReason] = useState("");
  const [error, setError] = useState<string | null>(null);
  const inputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    if (!open) return;
    inputRef.current?.focus();
    const closeOnEscape = (event: KeyboardEvent) => { if (event.key === "Escape" && !busy) onCancel(); };
    window.addEventListener("keydown", closeOnEscape);
    return () => window.removeEventListener("keydown", closeOnEscape);
  }, [busy, onCancel, open]);

  function confirm() {
    const normalized = reason.trim();
    if (!normalized) { setError("Le motif est obligatoire."); return; }
    onConfirm(normalized);
  }

  if (!open) return null;
  return <div className="fixed inset-0 z-50 grid place-items-center bg-[var(--hg-ink)]/35 p-5" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget && !busy) onCancel(); }}>
    <section className="w-full max-w-md rounded-xl border border-[var(--line)] bg-white p-6 shadow-2xl" role="dialog" aria-modal="true" aria-labelledby="reason-dialog-title" aria-describedby="reason-dialog-description">
      <h2 id="reason-dialog-title" className="text-lg font-semibold">{title}</h2>
      <p id="reason-dialog-description" className="mt-2 text-sm leading-6 text-[var(--muted)]">{description}</p>
      <label className="mt-5 block text-sm font-semibold">Motif<Input ref={inputRef} className="mt-2" value={reason} onChange={(event) => { setReason(event.target.value); setError(null); }} disabled={busy} aria-label="Motif" /></label>
      {error && <Alert tone="danger" className="mt-4">{error}</Alert>}
      <div className="mt-6 flex flex-wrap justify-end gap-3"><Button type="button" variant="secondary" disabled={busy} onClick={onCancel}>Annuler</Button><Button type="button" variant="danger" disabled={busy} onClick={confirm}>{busy ? "En cours…" : "Confirmer"}</Button></div>
    </section>
  </div>;
}
