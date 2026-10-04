import React from 'react';
import { ChevronLeft, ChevronRight, Loader2 } from 'lucide-react';
import { PaginationHeaders } from '@/types/pagination.types';

interface PaginationControlsProps {
  pagination: PaginationHeaders;
  onPageChange: (newPage: number) => void;
  isLoading?: boolean;
  totalDisplayed?: number;
}

export function PaginationControls({
  pagination,
  onPageChange,
  isLoading = false,
  totalDisplayed,
}: PaginationControlsProps) {
  const { page, pageSize, hasNext } = pagination;
  const humanPage = page + 1;

  return (
    <div className="flex flex-col items-stretch justify-between gap-3 border-t border-[var(--hg-line)] bg-white px-4 py-3 sm:flex-row sm:items-center sm:px-6">
      <div className="flex flex-wrap items-center gap-x-2 gap-y-1 text-xs text-[var(--hg-muted)]">
        <span>Page {humanPage}</span>
        <span aria-hidden="true">·</span>
        <span>Taille : {pageSize} par page</span>
        {totalDisplayed !== undefined && (
          <>
            <span aria-hidden="true">·</span>
            <span>{totalDisplayed} éléments affichés</span>
          </>
        )}
        {isLoading && (
          <Loader2
            className="ml-2 h-3.5 w-3.5 animate-spin text-[var(--hg-muted)]"
            aria-hidden="true"
          />
        )}
      </div>

      <div className="flex w-full items-center gap-1.5 sm:w-auto">
        <button
          type="button"
          onClick={() => onPageChange(page - 1)}
          disabled={page <= 0 || isLoading}
          className="inline-flex min-h-9 flex-1 items-center justify-center gap-1 border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)] disabled:cursor-not-allowed disabled:opacity-40 sm:flex-none"
          aria-label="Page précédente"
        >
          <ChevronLeft className="h-3.5 w-3.5" aria-hidden="true" />
          Précédent
        </button>

        <button
          type="button"
          onClick={() => onPageChange(page + 1)}
          disabled={!hasNext || isLoading}
          className="inline-flex min-h-9 flex-1 items-center justify-center gap-1 border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)] disabled:cursor-not-allowed disabled:opacity-40 sm:flex-none"
          aria-label="Page suivante"
        >
          Suivant
          <ChevronRight className="h-3.5 w-3.5" aria-hidden="true" />
        </button>
      </div>
    </div>
  );
}
