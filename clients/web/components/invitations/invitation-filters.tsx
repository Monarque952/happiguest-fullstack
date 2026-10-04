'use client';

import React, { useState } from 'react';
import { Search, X } from 'lucide-react';

interface InvitationFiltersProps {
  initialQuery?: string;
  onSearch: (query: string) => void;
  isLoading?: boolean;
}

export function InvitationFilters({
  initialQuery = '',
  onSearch,
  isLoading = false,
}: InvitationFiltersProps) {
  const [searchTerm, setSearchTerm] = useState(initialQuery);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSearch(searchTerm.trim());
  };

  const handleClear = () => {
    setSearchTerm('');
    onSearch('');
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="flex flex-col gap-3 rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-4 shadow-[var(--hg-shadow-soft)] sm:flex-row sm:items-center sm:justify-between"
    >
      <div className="relative flex-1">
        <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-[var(--hg-muted)]">
          <Search className="h-4 w-4" aria-hidden="true" />
        </span>
        <input
          type="text"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          placeholder="Rechercher par nom, invité, table, téléphone ou QR exact..."
          className="min-h-11 w-full rounded-xl border border-[var(--hg-line)] bg-white py-2 pl-9 pr-8 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-[var(--hg-brand)] focus:outline-none focus:ring-4 focus:ring-[var(--hg-brand)]/10"
        />
        {searchTerm && (
          <button
            type="button"
            onClick={handleClear}
            className="absolute inset-y-0 right-0 flex items-center pr-2.5 text-[var(--hg-muted)] hover:text-[var(--hg-ink)]"
            aria-label="Effacer la recherche"
          >
            <X className="h-3.5 w-3.5" aria-hidden="true" />
          </button>
        )}
      </div>

      <div className="flex items-center gap-2">
        <button
          type="submit"
          disabled={isLoading}
          className="min-h-11 rounded-xl bg-[var(--hg-brand)] px-4 py-2 text-xs font-semibold text-white hover:bg-[var(--hg-brand-strong)] disabled:opacity-60"
        >
          {isLoading ? 'Recherche...' : 'Filtrer'}
        </button>
      </div>
    </form>
  );
}
