import type { Metadata } from 'next';
import Link from 'next/link';
import { FileText, Info } from 'lucide-react';
import { siteConfig } from '@/lib/portals';

export const metadata: Metadata = {
  title: 'Conditions d\'Utilisation | HappiGuest',
  description: 'Conditions générales d\'utilisation des portails organisateur, accueil terrain et invité de HappiGuest.',
};

export default function ConditionsPage() {
  return (
    <main className="w-full py-12 md:py-20">
      <div className="w-full px-4 sm:px-8 lg:px-12 xl:px-16 2xl:px-20 max-w-4xl space-y-8">
        
        <div className="space-y-3">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-[#f2efff] text-xs font-bold text-[#5a45fe]">
            <span>DOCUMENTATION JURIDIQUE</span>
          </div>

          <h1 className="text-3xl sm:text-4xl font-extrabold text-[#171725]">
            Conditions d&apos;Utilisation de l&apos;Écosystème
          </h1>

          <p className="text-sm text-gray-500">
            Dernière mise à jour : {new Date().getFullYear()} · Applicable à l&apos;ensemble des portails HappiGuest.
          </p>
        </div>

        {/* Legal Disclaimer Box */}
        <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 text-xs text-amber-900 flex items-start gap-3">
          <Info className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
          <div className="space-y-1">
            <strong className="font-semibold block">Mention d&apos;information légale :</strong>
            <span>
              Les présentes conditions décrivent le cadre d&apos;utilisation des services HappiGuest ({siteConfig.domain}). Ce document sera complété par les dispositions contractuelles et statutaires de l&apos;entité juridique opérant les services à Kolwezi.
            </span>
          </div>
        </div>

        <div className="space-y-6 text-sm text-[#444655] leading-relaxed">
          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">1. Objet du service</h2>
            <p>
              HappiGuest est une solution logicielle d&apos;organisation d&apos;événements conçue pour relier trois espaces d&apos;interaction :
            </p>
            <ul className="list-disc list-inside space-y-1 pl-2">
              <li>L&apos;Espace Organisateur : réservé aux organisateurs mandatés pour préparer les événements et gérer les convives.</li>
              <li>Le Portail Accueil & Opérations : réservé aux équipes terrain chargées du pointage et de l&apos;accueil des invités.</li>
              <li>Le Portail Invité : mis à disposition des personnes invitées pour consulter leurs invitations et confirmer leur présence.</li>
            </ul>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">2. Responsabilité de l&apos;organisateur</h2>
            <p>
              L&apos;organisateur est seul responsable de l&apos;exactitude des listes d&apos;invités importées et de la licéité des coordonnées utilisées pour transmettre les liens d&apos;invitation. L&apos;organisateur s&apos;engage à n&apos;importer que des personnes ayant vocation à être conviées à l&apos;événement concerné.
            </p>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">3. Utilisation sur le terrain</h2>
            <p>
              Les équipes d&apos;accueil terrain s&apos;engagent à n&apos;utiliser le portail d&apos;émargement qu&apos;aux fins exclusives de vérification et d&apos;orientation des participants durant la tenue de l&apos;événement.
            </p>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">4. Disponibilité des services</h2>
            <p>
              HappiGuest met en œuvre tous les moyens raisonnables pour assurer la disponibilité continue de ses portails. Les organisateurs sont encouragés à synchroniser leurs listes avant le début de l&apos;événement.
            </p>
          </section>
        </div>

        <div className="pt-6 border-t border-gray-100 flex items-center justify-between">
          <Link href="/confidentialite" className="text-xs font-semibold text-[#5a45fe] hover:underline">
            Consulter la politique de confidentialité →
          </Link>
          <Link href="/" className="text-xs text-gray-500 hover:text-gray-900">
            Retour à l&apos;accueil
          </Link>
        </div>

      </div>
    </main>
  );
}
