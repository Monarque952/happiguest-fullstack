'use client';

import React, { useState } from 'react';
import { CheckCircle2, Mail, Phone, ExternalLink } from 'lucide-react';
import { portals, siteConfig } from '@/lib/portals';
import { useTheme } from '@/lib/ThemeContext';

interface DemoFormSectionProps {
  standalone?: boolean;
}

export function DemoFormSection({ standalone = false }: DemoFormSectionProps) {
  const { currentTheme } = useTheme();
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    organization: '',
    phone: '',
    email: '',
    eventType: 'corporate',
    estimatedGuests: '100-250',
    message: '',
  });

  const [submitted, setSubmitted] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!formData.firstName || !formData.lastName || !formData.email || !formData.phone) {
      setErrorMsg('Veuillez renseigner les champs obligatoires (Prénom, Nom, E-mail, Téléphone).');
      return;
    }
    setErrorMsg('');
    setIsLoading(true);
    const subject = encodeURIComponent(`Demande de démonstration HappiGuest — ${formData.firstName} ${formData.lastName}`);
    const body = encodeURIComponent([
      `Prénom : ${formData.firstName}`,
      `Nom : ${formData.lastName}`,
      `Organisation : ${formData.organization || 'Non renseignée'}`,
      `Téléphone / WhatsApp : ${formData.phone}`,
      `E-mail : ${formData.email}`,
      `Type d’événement : ${formData.eventType}`,
      `Nombre d’invités estimé : ${formData.estimatedGuests}`,
      `Précisions : ${formData.message || 'Aucune'}`,
    ].join('\n'));

    window.location.href = `mailto:${siteConfig.contactEmail}?subject=${subject}&body=${body}`;
    setIsLoading(false);
    setSubmitted(true);
  };

  const formBody = (
    <div className="w-full">
      <div className="grid grid-cols-1 xl:grid-cols-12 gap-10 2xl:gap-20 items-start">

        {/* Left Column: Context & Contact info (Zero cards) */}
        <div className="xl:col-span-5 min-w-0 space-y-6 pt-2">

          <div
            className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider"
            style={{ color: currentTheme.hex }}
          >
            <span>CONTACT & DÉMONSTRATION</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="text-gray-500 font-normal">Accompagnement terrain</span>
          </div>

          <h2 className="text-3xl sm:text-4xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Parlons de votre prochain événement à Kolwezi ou en RDC.
          </h2>

          <p className="text-base text-gray-600 leading-relaxed">
            Vous préparez une réception, un mariage d&apos;envergure ou un événement d&apos;entreprise ? Partagez vos détails pour découvrir comment HappiGuest s&apos;intègre à votre organisation terrain.
          </p>

          <div className="space-y-4 text-xs sm:text-sm text-gray-700 pt-4 border-t border-gray-200">
            <div className="flex items-center gap-3">
              <Mail className="w-4 h-4 shrink-0" style={{ color: currentTheme.hex }} />
              <span>{siteConfig.contactEmail}</span>
            </div>
            <div className="flex items-center gap-3">
              <Phone className="w-4 h-4 shrink-0" style={{ color: currentTheme.hex }} />
              <a href={`tel:${siteConfig.contactPhoneHref}`} className="hover:text-gray-900">{siteConfig.contactPhone}</a>
            </div>
            <div className="text-xs text-gray-500 pt-2 font-mono">
              {siteConfig.location}
            </div>
          </div>

          <div className="pt-4 border-t border-gray-200 space-y-2">
            <div className="text-xs font-semibold text-gray-400 uppercase tracking-wider">
              Accès directs aux portails
            </div>
            <div className="space-y-1 text-xs">
              <div>
                <a href={portals.organizer} target="_blank" rel="noopener noreferrer" className="text-gray-600 hover:text-theme flex items-center gap-1.5">
                  <span>Espace Organisateur : guest.happinesskolwezi.com/organizer</span>
                  <ExternalLink className="w-3 h-3" />
                </a>
              </div>
              <div>
                <a href={portals.operations} target="_blank" rel="noopener noreferrer" className="text-gray-600 hover:text-emerald-600 flex items-center gap-1.5">
                  <span>Portail Accueil : guest.happinesskolwezi.com</span>
                  <ExternalLink className="w-3 h-3" />
                </a>
              </div>
              <div>
                <a href={portals.guest} target="_blank" rel="noopener noreferrer" className="text-gray-600 hover:text-theme flex items-center gap-1.5">
                  <span>Portail Invité : invite.happinesskolwezi.com</span>
                  <ExternalLink className="w-3 h-3" />
                </a>
              </div>
            </div>
          </div>

        </div>

        {/* Right Column: Clean Form Layout (Zero card boxes) */}
        <div className="xl:col-span-7 min-w-0">
          {submitted ? (
            <div className="py-12 space-y-4">
              <div className="w-12 h-12 rounded-full bg-emerald-50 text-emerald-600 flex items-center justify-center">
                <CheckCircle2 className="w-6 h-6" />
              </div>
              <h3 className="text-2xl font-bold text-gray-900">Votre demande est prête à être envoyée</h3>
              <p className="text-sm text-gray-600 leading-relaxed max-w-md">
                Merci {formData.firstName}. Votre messagerie a été ouverte avec un message prérempli. Vérifiez les informations puis envoyez-le à {siteConfig.contactEmail}. Si rien ne s&apos;ouvre, utilisez directement cette adresse.
              </p>
              <button
                onClick={() => {
                  setSubmitted(false);
                  setFormData({
                    firstName: '',
                    lastName: '',
                    organization: '',
                    phone: '',
                    email: '',
                    eventType: 'corporate',
                    estimatedGuests: '100-250',
                    message: '',
                  });
                }}
                className="text-xs font-semibold hover:underline pt-2 block"
                style={{ color: currentTheme.hex }}
              >
                Envoyer une autre demande
              </button>
            </div>
          ) : (
            <form onSubmit={handleSubmit} className="space-y-6 pt-2">

              {errorMsg && (
                <div className="p-3 text-xs text-rose-700 bg-rose-50 border border-rose-200 rounded-lg">
                  {errorMsg}
                </div>
              )}

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-gray-900">Prénom *</label>
                  <input
                    type="text"
                    required
                    value={formData.firstName}
                    onChange={e => setFormData({ ...formData, firstName: e.target.value })}
                    placeholder="ex. Patrice"
                    className="w-full px-3.5 py-2.5 text-sm bg-white border border-gray-300 rounded-lg focus:outline-none focus:border-theme focus:ring-1 focus:ring-theme"
                  />
                </div>

                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-gray-900">Nom *</label>
                  <input
                    type="text"
                    required
                    value={formData.lastName}
                    onChange={e => setFormData({ ...formData, lastName: e.target.value })}
                    placeholder="ex. Mwamba"
                    className="w-full px-3.5 py-2.5 text-sm bg-white border border-gray-300 rounded-lg focus:outline-none focus:border-theme focus:ring-1 focus:ring-theme"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-gray-900">E-mail professionnel ou personnel *</label>
                  <input
                    type="email"
                    required
                    value={formData.email}
                    onChange={e => setFormData({ ...formData, email: e.target.value })}
                    placeholder="patrice@exemple.cd"
                    className="w-full px-3.5 py-2.5 text-sm bg-white border border-gray-300 rounded-lg focus:outline-none focus:border-theme focus:ring-1 focus:ring-theme"
                  />
                </div>

                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-gray-900">Numéro de téléphone / WhatsApp *</label>
                  <input
                    type="tel"
                    required
                    value={formData.phone}
                    onChange={e => setFormData({ ...formData, phone: e.target.value })}
                    placeholder="+243 ..."
                    className="w-full px-3.5 py-2.5 text-sm bg-white border border-gray-300 rounded-lg focus:outline-none focus:border-theme focus:ring-1 focus:ring-theme"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-gray-900">Type d&apos;événement</label>
                  <select
                    value={formData.eventType}
                    onChange={e => setFormData({ ...formData, eventType: e.target.value })}
                    className="w-full px-3.5 py-2.5 text-sm bg-white border border-gray-300 rounded-lg focus:outline-none focus:border-theme focus:ring-1 focus:ring-theme"
                  >
                    <option value="corporate">Gala & Soirée d&apos;Entreprise</option>
                    <option value="mariage">Mariage & Réception Privée</option>
                    <option value="conference">Conférence & Séminaire</option>
                    <option value="officiel">Cérémonie Officielle / Protocole</option>
                    <option value="autre">Autre événement</option>
                  </select>
                </div>

                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-gray-900">Nombre d&apos;invités estimé</label>
                  <select
                    value={formData.estimatedGuests}
                    onChange={e => setFormData({ ...formData, estimatedGuests: e.target.value })}
                    className="w-full px-3.5 py-2.5 text-sm bg-white border border-gray-300 rounded-lg focus:outline-none focus:border-theme focus:ring-1 focus:ring-theme"
                  >
                    <option value="50-100">Moins de 100 invités</option>
                    <option value="100-250">100 à 250 invités</option>
                    <option value="250-500">250 à 500 invités</option>
                    <option value="500+">Plus de 500 invités</option>
                  </select>
                </div>
              </div>

              <div className="space-y-1.5">
                <label className="text-xs font-semibold text-gray-900">Précisions ou date souhaitée (optionnel)</label>
                <textarea
                  rows={3}
                  value={formData.message}
                  onChange={e => setFormData({ ...formData, message: e.target.value })}
                  placeholder="Lieu de l'événement, besoins d'accueil particuliers, nombre d'entrées..."
                  className="w-full px-3.5 py-2.5 text-sm bg-white border border-gray-300 rounded-lg focus:outline-none focus:border-theme focus:ring-1 focus:ring-theme"
                />
              </div>

              <button
                type="submit"
                disabled={isLoading}
                className="w-full py-3 px-6 text-sm font-semibold text-white rounded-xl transition-all shadow-sm hover:brightness-105 disabled:opacity-50"
                style={{ backgroundColor: currentTheme.hex }}
              >
                {isLoading ? 'Envoi en cours...' : 'Envoyer la demande'}
              </button>

            </form>
          )}
        </div>

      </div>
    </div>
  );

  if (standalone) {
    return <div className="w-full">{formBody}</div>;
  }

  return (
    <section id="contact-section" className="py-16 md:py-24 bg-white border-t border-gray-100">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12">
        {formBody}
      </div>
    </section>
  );
}
