'use client';

import React, { useRef, useState } from 'react';
import { CheckCircle2, FileSpreadsheet, Loader2, Upload, XCircle } from 'lucide-react';
import { invitationImportService } from '@/lib/api/invitation-import.service';
import { generateUUID } from '@/lib/api/idempotency';
import { InvitationImportPreview } from '@/types/invitation-import.types';
import { StateError } from '@/components/ui/state-error';

interface InvitationImportPanelProps {
  eventId: string;
  onImported?: () => void;
}

function statusClasses(status: string): string {
  if (status === 'VALID') return 'bg-emerald-50 text-emerald-700';
  if (status === 'DUPLICATE') return 'bg-amber-50 text-amber-700';
  return 'bg-rose-50 text-rose-700';
}

export function InvitationImportPanel({ eventId, onImported }: InvitationImportPanelProps) {
  const inputRef = useRef<HTMLInputElement>(null);
  const [fileName, setFileName] = useState('');
  const [csv, setCsv] = useState('');
  const [preview, setPreview] = useState<InvitationImportPreview | null>(null);
  const [idempotencyKey, setIdempotencyKey] = useState('');
  const [isPreviewing, setIsPreviewing] = useState(false);
  const [isCommitting, setIsCommitting] = useState(false);
  const [error, setError] = useState<unknown | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const selectFile = (file: File | undefined) => {
    if (!file) return;
    setError(null);
    setSuccess(null);
    setPreview(null);
    setFileName(file.name);
    setIdempotencyKey(generateUUID());
    const reader = new FileReader();
    reader.onload = () => setCsv(typeof reader.result === 'string' ? reader.result : '');
    reader.onerror = () => setError(new Error('Impossible de lire le fichier local.'));
    reader.readAsText(file, 'utf-8');
  };

  const handlePreview = async () => {
    if (!csv) return;
    setIsPreviewing(true);
    setError(null);
    setSuccess(null);
    try {
      setPreview(await invitationImportService.preview(eventId, csv));
    } catch (previewError) {
      setError(previewError);
      setPreview(null);
    } finally {
      setIsPreviewing(false);
    }
  };

  const handleCommit = async () => {
    if (!preview || preview.validRows !== preview.totalRows || !idempotencyKey) return;
    setIsCommitting(true);
    setError(null);
    try {
      const result = await invitationImportService.commit(eventId, { idempotencyKey, csv });
      setSuccess(`${result.importedCount} invitation(s) importée(s). L’URL UQR n’est pas affichée dans ce portail.`);
      onImported?.();
    } catch (commitError) {
      setError(commitError);
    } finally {
      setIsCommitting(false);
    }
  };

  const reset = () => {
    setFileName('');
    setCsv('');
    setPreview(null);
    setIdempotencyKey('');
    setError(null);
    setSuccess(null);
    if (inputRef.current) inputRef.current.value = '';
  };

  const canCommit = Boolean(preview && preview.totalRows > 0 && preview.validRows === preview.totalRows);

  return (
    <section className="rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-4 shadow-[var(--hg-shadow-soft)] sm:p-6" aria-labelledby="invitation-import-title">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <p className="hg-eyebrow">Import V2 sécurisé</p>
          <h2 id="invitation-import-title" className="mt-1 text-lg font-semibold text-[var(--hg-ink)]">Importer des invitations</h2>
          <p className="mt-1 max-w-2xl text-sm leading-6 text-[var(--hg-muted)]">Prévisualisez d’abord le CSV. Rien n’est écrit avant votre confirmation et les doublons ou erreurs bloquent le commit.</p>
        </div>
        <FileSpreadsheet className="hidden h-6 w-6 text-[var(--hg-brand)] sm:block" aria-hidden="true" />
      </div>

      <div className="mt-5 flex flex-col gap-3 rounded-xl border border-dashed border-[var(--hg-brand)]/40 bg-[var(--hg-brand-soft)]/35 p-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="min-w-0">
          <p className="text-sm font-semibold text-[var(--hg-ink)]">CSV attendu</p>
          <p className="mt-1 break-words font-mono text-[11px] text-[var(--hg-muted)]">display_name,type,capacity,phone,notes,table_name,guest_names</p>
          {fileName && <p className="mt-2 truncate text-xs font-medium text-[var(--hg-brand-strong)]">{fileName}</p>}
        </div>
        <div className="flex shrink-0 flex-wrap gap-2">
          <input ref={inputRef} type="file" accept=".csv,text/csv" className="sr-only" onChange={(event) => selectFile(event.target.files?.[0])} />
          <button type="button" onClick={() => inputRef.current?.click()} className="inline-flex min-h-10 items-center gap-2 rounded-xl border border-[var(--hg-line)] bg-white px-3 text-xs font-semibold text-[var(--hg-ink)] hover:border-[var(--hg-brand)]">
            <Upload className="h-4 w-4" aria-hidden="true" /> Choisir un CSV
          </button>
          {fileName && <button type="button" onClick={reset} className="inline-flex min-h-10 items-center gap-2 rounded-xl border border-[var(--hg-line)] px-3 text-xs font-semibold text-[var(--hg-muted)] hover:text-[var(--hg-ink)]"><XCircle className="h-4 w-4" aria-hidden="true" /> Effacer</button>}
        </div>
      </div>

      {error !== null && <div className="mt-4"><StateError error={error} title="Import impossible" onRetry={fileName ? handlePreview : undefined} isRetrying={isPreviewing} /></div>}
      {success && <div className="mt-4 flex items-start gap-3 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-800"><CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0" aria-hidden="true" /><p>{success}</p></div>}

      <div className="mt-4 flex flex-col gap-2 sm:flex-row">
        <button type="button" onClick={handlePreview} disabled={!csv || isPreviewing || isCommitting} className="inline-flex min-h-11 items-center justify-center gap-2 rounded-xl bg-[var(--hg-ink)] px-4 text-xs font-semibold text-white hover:bg-[var(--hg-ink-soft)] disabled:opacity-50">
          {isPreviewing ? <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" /> : <FileSpreadsheet className="h-4 w-4" aria-hidden="true" />}
          {isPreviewing ? 'Analyse…' : 'Prévisualiser le fichier'}
        </button>
        <button type="button" onClick={handleCommit} disabled={!canCommit || isCommitting || isPreviewing} className="inline-flex min-h-11 items-center justify-center gap-2 rounded-xl border border-[var(--hg-brand)] bg-[var(--hg-brand)] px-4 text-xs font-semibold text-white hover:bg-[var(--hg-brand-strong)] disabled:cursor-not-allowed disabled:opacity-50">
          {isCommitting && <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />}
          {isCommitting ? 'Import en cours…' : 'Confirmer l’import'}
        </button>
      </div>

      {preview && (
        <div className="mt-6 space-y-4" aria-live="polite">
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
            {[{ label: 'Total', value: preview.totalRows }, { label: 'Valides', value: preview.validRows }, { label: 'Doublons', value: preview.duplicateRows }, { label: 'Erreurs', value: preview.invalidRows }].map(({ label, value }) => (
              <div key={label} className="rounded-xl border border-[var(--hg-line)] bg-white p-3"><p className="text-[11px] font-semibold uppercase tracking-[0.12em] text-[var(--hg-muted)]">{label}</p><p className="mt-1 text-2xl font-semibold text-[var(--hg-ink)]">{value}</p></div>
            ))}
          </div>
          {!canCommit && <p className="text-xs font-medium text-rose-700">Corrigez toutes les lignes signalées avant de confirmer l’import.</p>}
          <div className="responsive-data-scroll overflow-x-auto rounded-xl border border-[var(--hg-line)]">
            <table className="min-w-[44rem] w-full text-left text-xs">
              <thead className="border-b border-[var(--hg-line)] bg-[var(--hg-surface)] text-[11px] uppercase tracking-[0.12em] text-[var(--hg-muted)]"><tr><th className="px-3 py-3">Ligne</th><th className="px-3 py-3">Invitation</th><th className="px-3 py-3">Type</th><th className="px-3 py-3">Capacité</th><th className="px-3 py-3">État</th><th className="px-3 py-3">Détails</th></tr></thead>
              <tbody className="divide-y divide-[var(--hg-line)]">{preview.rows.map((row) => <tr key={row.rowNumber}><td className="px-3 py-3 font-mono text-[var(--hg-muted)]">{row.rowNumber}</td><td className="px-3 py-3 font-semibold text-[var(--hg-ink)]">{row.displayName || '—'}</td><td className="px-3 py-3 text-[var(--hg-muted)]">{row.type || '—'}</td><td className="px-3 py-3 text-[var(--hg-muted)]">{row.capacity ?? '—'}</td><td className="px-3 py-3"><span className={`inline-flex rounded-full px-2 py-1 text-[10px] font-semibold ${statusClasses(row.status)}`}>{row.status}</span></td><td className="px-3 py-3 text-[var(--hg-muted)]">{row.issues.length ? row.issues.join(' ') : 'Prête à importer'}</td></tr>)}</tbody>
            </table>
          </div>
        </div>
      )}
    </section>
  );
}
