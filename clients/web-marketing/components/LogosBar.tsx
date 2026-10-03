import React from 'react';
import Link from 'next/link';

export function LogosBar() {
  return (
    <section className="border-y border-gray-100 bg-slate-50/70 py-6">
      <div className="w-full px-4 sm:px-8 lg:px-12 xl:px-16 2xl:px-20">
        <div className="flex flex-col md:flex-row items-center justify-between gap-4 sm:gap-6">

          <div className="flex items-center gap-2.5 text-xs text-gray-500">
            <span className="font-bold text-[#5a45fe] tracking-wider uppercase">CONTINUITÉ OPÉRATIONNELLE</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="hidden sm:inline text-gray-700 font-medium">Trois espaces synchronisés pour un événement sans rupture</span>
          </div>

          <div className="flex flex-wrap items-center justify-center gap-5 sm:gap-8 text-xs font-semibold text-gray-700">
            <Link href="/organisateur" className="flex items-center gap-2 hover:text-[#5a45fe] transition-colors group">
              <span className="font-mono text-[#5a45fe] font-bold">01.</span>
              <span>Organiser</span>
              <span className="text-gray-400 font-normal">/ Préparation</span>
            </Link>

            <span className="text-gray-300">→</span>

            <Link href="/operations" className="flex items-center gap-2 hover:text-emerald-700 transition-colors group">
              <span className="font-mono text-emerald-600 font-bold">02.</span>
              <span>Accueillir</span>
              <span className="text-gray-400 font-normal">/ Opérations</span>
            </Link>

            <span className="text-gray-300">→</span>

            <Link href="/invite" className="flex items-center gap-2 hover:text-indigo-600 transition-colors group">
              <span className="font-mono text-indigo-600 font-bold">03.</span>
              <span>Participer</span>
              <span className="text-gray-400 font-normal">/ Invités</span>
            </Link>
          </div>

          <div className="text-xs text-gray-500 font-medium hidden lg:block font-mono">
            Synchronisation continue · Web app universelle
          </div>

        </div>
      </div>
    </section>
  );
}
