"use client";

import { FileSpreadsheet, RefreshCw, Upload, X } from "lucide-react";
import { useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { organizerInvitationImport } from "@/lib/invitation-import";
import type { InvitationImportPreview } from "@/types/invitation-import";

const CSV_HEADER = "display_name,type,capacity,phone,notes,table_name,guest_names";

export function InvitationImportPanel({ eventId, onImported }: { eventId: string; onImported?: () => void }) {
  const [fileName, setFileName] = useState<string | null>(null);
  const [csv, setCsv] = useState("");
  const [preview, setPreview] = useState<InvitationImportPreview | null>(null);
  const [busy, setBusy] = useState<"preview" | "commit" | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [idempotencyKey, setIdempotencyKey] = useState<string | null>(null);

  function clear() {
    setFileName(null);
    setCsv("");
    setPreview(null);
    setError(null);
    setNotice(null);
    setIdempotencyKey(null);
  }

  function selectFile(event: React.ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    if (!file) return;
    if (!file.name.toLowerCase().endsWith(".csv")) {
      setError("Sélectionnez un fichier CSV.");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      const content = typeof reader.result === "string" ? reader.result : "";
      setFileName(file.name);
      setCsv(content);
      setPreview(null);
      setError(null);
      setNotice(null);
      setIdempotencyKey(null);
    };
    reader.onerror = () => setError("Impossible de lire le fichier local.");
    reader.readAsText(file);
  }

  async function previewFile() {
    if (!csv) return;
    setBusy("preview");
    setError(null);
    setNotice(null);
    try {
      setPreview(await organizerInvitationImport.preview(eventId, csv));
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "La prévisualisation a échoué.");
    } finally {
      setBusy(null);
    }
  }

  async function commitImport() {
    if (!csv || !preview || preview.invalidRows > 0 || preview.duplicateRows > 0) return;
    const key = idempotencyKey ?? crypto.randomUUID();
    setIdempotencyKey(key);
    setBusy("commit");
    setError(null);
    setNotice(null);
    try {
      const result = await organizerInvitationImport.commit(eventId, csv, key);
      setNotice(`${result.importedCount} invitation(s) importée(s). Lot ${result.batchId.slice(0, 8)}…`);
      setPreview(null);
      onImported?.();
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "L’import n’a pas pu être confirmé.");
    } finally {
      setBusy(null);
    }
  }

  const canCommit = Boolean(preview && preview.invalidRows === 0 && preview.duplicateRows === 0 && preview.validRows > 0);

  return <section className="border-y border-[var(--line)] py-6" aria-labelledby="organizer-import-title">
    <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
      <div>
        <p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Préparation V2</p>
        <h2 id="organizer-import-title" className="mt-2 text-xl font-semibold">Importer plusieurs invitations</h2>
        <p className="mt-2 max-w-2xl text-sm leading-6 text-[var(--muted)]">Prévisualisez d’abord le CSV. Rien n’est écrit avant confirmation ; les erreurs et doublons bloquent l’import.</p>
      </div>
      <FileSpreadsheet className="hidden text-[var(--brand)] sm:block" aria-hidden="true" />
    </div>

    <div className="mt-5 flex flex-col gap-3 rounded-2xl border border-dashed border-[var(--brand)]/40 bg-[var(--hg-brand-soft)]/35 p-4 sm:flex-row sm:items-center sm:justify-between">
      <div className="min-w-0">
        <p className="text-sm font-semibold">CSV attendu</p>
        <p className="mt-1 break-words font-mono text-[11px] text-[var(--muted)]">{CSV_HEADER}</p>
        {fileName && <p className="mt-2 truncate text-xs font-medium text-[var(--brand)]">{fileName}</p>}
      </div>
      <div className="flex shrink-0 flex-wrap gap-2">
        <label className="inline-flex min-h-10 cursor-pointer items-center gap-2 rounded-xl border border-[var(--line)] bg-white px-3 text-xs font-semibold hover:border-[var(--brand)]">
          <Upload className="h-4 w-4" aria-hidden="true" /> Choisir un CSV
          <input type="file" accept=".csv,text/csv" className="sr-only" onChange={selectFile} />
        </label>
        <Button type="button" variant="ghost" size="sm" onClick={clear} disabled={!fileName && !preview}>
          <X className="h-4 w-4" aria-hidden="true" /> Effacer
        </Button>
      </div>
    </div>

    <div className="mt-4 flex flex-col gap-2 sm:flex-row">
      <Button type="button" onClick={() => void previewFile()} disabled={!csv || busy !== null}>
        {busy === "preview" ? <RefreshCw className="h-4 w-4 animate-spin" aria-hidden="true" /> : <FileSpreadsheet className="h-4 w-4" aria-hidden="true" />} Prévisualiser
      </Button>
      <Button type="button" variant="secondary" onClick={() => void commitImport()} disabled={!canCommit || busy !== null}>
        {busy === "commit" ? "Confirmation…" : "Confirmer l’import"}
      </Button>
    </div>

    {error && <Alert tone="danger" className="mt-4">{error}</Alert>}
    {notice && <Alert tone="success" className="mt-4">{notice}</Alert>}
    {preview && <div className="mt-5 space-y-4" aria-live="polite">
      <div className="grid gap-3 sm:grid-cols-4">
        <Summary label="Total" value={preview.totalRows} />
        <Summary label="Valides" value={preview.validRows} tone="success" />
        <Summary label="Doublons" value={preview.duplicateRows} tone={preview.duplicateRows ? "danger" : undefined} />
        <Summary label="Erreurs" value={preview.invalidRows} tone={preview.invalidRows ? "danger" : undefined} />
      </div>
      {(preview.invalidRows > 0 || preview.duplicateRows > 0) && <Alert tone="danger">Corrigez toutes les lignes invalides ou dupliquées avant de confirmer l’import.</Alert>}
      <div className="overflow-x-auto border-y border-[var(--line)]">
        <table className="w-full min-w-[700px] text-left text-sm">
          <thead><tr className="border-b border-[var(--line)] text-xs uppercase tracking-wide text-[var(--muted)]"><th className="px-2 py-3">Ligne</th><th className="px-2 py-3">Invitation</th><th className="px-2 py-3">Type</th><th className="px-2 py-3">Capacité</th><th className="px-2 py-3">État</th><th className="px-2 py-3">Détails</th></tr></thead>
          <tbody>{preview.rows.map((row) => <tr key={row.rowNumber} className="border-b border-[var(--line)] last:border-0"><td className="px-2 py-3 font-mono text-xs">{row.rowNumber}</td><td className="px-2 py-3 font-medium">{row.displayName || "—"}</td><td className="px-2 py-3">{row.type || "—"}</td><td className="px-2 py-3">{row.capacity ?? "—"}</td><td className="px-2 py-3 font-semibold">{row.status}</td><td className="px-2 py-3 text-xs text-[var(--muted)]">{row.issues.join(" · ") || "Prête à importer"}</td></tr>)}</tbody>
        </table>
      </div>
    </div>}
  </section>;
}

function Summary({ label, value, tone }: { label: string; value: number; tone?: "success" | "danger" }) {
  return <div className={`rounded-xl border p-3 ${tone === "danger" ? "border-rose-200 bg-rose-50" : tone === "success" ? "border-emerald-200 bg-emerald-50" : "border-[var(--line)] bg-white"}`}><p className="text-xs text-[var(--muted)]">{label}</p><p className="mt-1 text-2xl font-semibold">{value}</p></div>;
}
