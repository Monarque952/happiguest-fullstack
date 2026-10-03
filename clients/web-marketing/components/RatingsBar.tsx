import React from 'react';

export function RatingsBar() {
  // We keep a quiet trust & continuity reminder without any unverified ratings or fake certificates
  return (
    <section className="border-t border-gray-100 bg-[#fafbff] py-6">
      <div className="w-full px-4 sm:px-8 lg:px-12 xl:px-16 2xl:px-20">
        <div className="flex flex-wrap items-center justify-center gap-6 sm:gap-12 text-xs text-gray-500 font-medium text-center">
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-emerald-500" />
            <span className="text-gray-800 font-semibold">Portail Organisateur</span>
            <span className="text-gray-400">guest.happinesskolwezi.com/organizer</span>
          </div>

          <span className="hidden sm:inline text-gray-300">·</span>

          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-emerald-500" />
            <span className="text-gray-800 font-semibold">Portail Accueil Terrain</span>
            <span className="text-gray-400">guest.happinesskolwezi.com</span>
          </div>

          <span className="hidden sm:inline text-gray-300">·</span>

          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-emerald-500" />
            <span className="text-gray-800 font-semibold">Portail Invités</span>
            <span className="text-gray-400">invite.happinesskolwezi.com</span>
          </div>
        </div>
      </div>
    </section>
  );
}
