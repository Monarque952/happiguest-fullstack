"use client";

import { useState } from "react";

const portals = {
  organizer: "https://guest.happinesskolwezi.com/organizer",
  operations: "https://guest.happinesskolwezi.com",
  guest: "https://invite.happinesskolwezi.com",
};

function ArrowUpRight() { return <span aria-hidden="true" className="arrow">↗</span>; }
function Mark() { return <span className="brand-mark" aria-hidden="true"><span>H</span></span>; }
function Spark({ children }: { children: React.ReactNode }) { return <span className="spark"><i />{children}</span>; }
function ButtonLink({ href, children, variant = "primary" }: { href: string; children: React.ReactNode; variant?: "primary" | "quiet" }) {
  return <a className={`button-link ${variant}`} href={href}>{children}<ArrowUpRight /></a>;
}

function Header() {
  const [open, setOpen] = useState(false);
  const close = () => setOpen(false);
  return <header className="site-header">
    <div className="container header-inner">
      <a className="brand" href="#top" onClick={close} aria-label="HappiGuest, accueil"><Mark /><span>HappiGuest</span></a>
      <button className="menu-toggle" type="button" aria-label="Menu" aria-expanded={open} aria-controls="site-nav" onClick={() => setOpen(!open)}><span aria-hidden="true">{open ? "×" : "☰"}</span></button>
      <nav id="site-nav" className={`site-nav ${open ? "is-open" : ""}`} aria-label="Navigation principale">
        <a href="#solution" onClick={close}>La solution</a><a href="#experience" onClick={close}>Comment ça marche</a><a href="#portails" onClick={close}>Les espaces</a>
        <ButtonLink href={portals.organizer}>Accéder à l&apos;espace</ButtonLink>
      </nav>
    </div>
  </header>;
}

function HeroVisual() {
  return <div className="hero-visual" aria-label="Aperçu de l&apos;écosystème HappiGuest" role="img">
    <div className="hero-sun" /><div className="hero-grid-lines" />
    <div className="event-ticket">
      <div className="ticket-brand"><Mark /><span>HappiGuest</span><small>01</small></div>
      <div className="ticket-date">SAM. 20 SEPTEMBRE 2026</div>
      <h2>Le grand<br /><em>rendez-vous.</em></h2>
      <div className="ticket-meta"><span>Kolwezi, RDC</span><span>18:30 — 23:00</span></div>
      <div className="ticket-code"><span /><span /><span /><span /><span /><span /><i /></div>
    </div>
    <div className="signal-card signal-rsvp"><span className="signal-icon">✓</span><span><b>Présence confirmée</b><small>Il y a quelques secondes</small></span></div>
    <div className="signal-card signal-check"><span className="signal-icon dark">⌗</span><span><b>Accueil fluide</b><small>Chaque passage compte</small></span></div>
    <div className="visual-caption"><span>Une seule source de vérité</span><i /> <span>Du premier lien au dernier invité</span></div>
  </div>;
}

function SectionHeading({ eyebrow, title, children, align = "left" }: { eyebrow: string; title: string; children?: React.ReactNode; align?: "left" | "center" }) {
  return <div className={`section-heading ${align === "center" ? "centered" : ""}`}><Spark>{eyebrow}</Spark><h2>{title}</h2>{children && <p>{children}</p>}</div>;
}

const features = [
  { number: "01", title: "Préparer sans dispersion", text: "Invitations, tables et équipe vivent dans le même espace : tout le monde avance avec la même information.", icon: "↗" },
  { number: "02", title: "Accueillir naturellement", text: "Le contrôle d’accès devient un geste simple, fiable et suffisamment discret pour laisser place au moment.", icon: "⌁" },
  { number: "03", title: "Garder le fil en direct", text: "Les réponses et les passages remontent là où ils sont utiles, quand ils sont utiles.", icon: "◌" },
];

export default function HomePage() {
  return <main id="top">
    <Header />
    <section className="hero section-shell"><div className="container hero-grid"><div className="hero-copy"><Spark>Pour les moments qui comptent</Spark><h1>Un événement qui se vit <em>pleinement.</em></h1><p className="hero-lead">HappiGuest relie l&apos;invitation, l&apos;organisation et l&apos;accueil dans une même expérience — pour que la technologie s&apos;efface au bon moment.</p><div className="hero-actions"><ButtonLink href={portals.organizer}>Préparer un événement</ButtonLink><ButtonLink href={portals.guest} variant="quiet">J&apos;ai une invitation</ButtonLink></div><div className="hero-note"><span className="note-rule" /><span>Une plateforme pensée pour le rythme réel des événements.</span></div></div><HeroVisual /></div><div className="hero-bottomline container"><span>HappiGuest / event operations</span><span>Organiser · Accueillir · Partager</span></div></section>

    <section className="proof-strip"><div className="container proof-grid"><span>Un fil commun</span><i /><span>Des rôles clairs</span><i /><span>Des données en direct</span><i /><span>Une expérience humaine</span></div></section>

    <section id="solution" className="section-shell solution-section"><div className="container"><div className="section-intro-row"><SectionHeading eyebrow="Le calme avant le moment" title="Tout ce qui doit être simple le devient.">Pas de patchwork d&apos;outils ni de consignes à répéter. HappiGuest donne à chaque personne la bonne vue, au bon moment.</SectionHeading><div className="intro-stamp"><span>HG</span><small>DESIGNÉ POUR<br />LES VRAIS MOMENTS</small></div></div><div className="feature-grid">{features.map((feature) => <article className="feature-card" key={feature.number}><div className="feature-card-top"><span className="feature-number">{feature.number}</span><span className="feature-icon">{feature.icon}</span></div><h3>{feature.title}</h3><p>{feature.text}</p><a href="#portails" aria-label={`Découvrir ${feature.title}`}>Découvrir <ArrowUpRight /></a></article>)}</div></div></section>

    <section id="experience" className="experience-section"><div className="container experience-grid"><div className="experience-copy"><Spark>Un même événement, trois temps</Spark><h2>La fluidité se prépare avant l&apos;ouverture des portes.</h2><p>HappiGuest accompagne le mouvement complet : préparer avec précision, accueillir avec attention, comprendre ce qui s&apos;est passé.</p><ButtonLink href={portals.organizer} variant="quiet">Voir l&apos;espace Organizer</ButtonLink></div><div className="timeline"><div className="timeline-line" />{[{tag: "Avant", title: "Préparer le terrain", text: "Invitations, informations et équipe réunies dans un espace lisible."}, {tag: "Pendant", title: "Accueillir sans friction", text: "Les équipes savent quoi faire et les invités avancent naturellement."}, {tag: "Après", title: "Retrouver le fil", text: "Une lecture claire des réponses et des passages pour la suite."}].map((item, index) => <div className="timeline-item" key={item.tag}><span className="timeline-dot">0{index + 1}</span><div><span className="timeline-tag">{item.tag}</span><h3>{item.title}</h3><p>{item.text}</p></div></div>)}</div></div></section>

    <section id="portails" className="section-shell portals-section"><div className="container"><SectionHeading eyebrow="Une place pour chacun" title="Trois espaces. Un événement qui reste connecté." align="center">Chaque rôle voit ce dont il a besoin, sans perdre de vue l&apos;expérience commune.</SectionHeading><div className="portal-grid"><article className="portal-card organizer-card"><div className="portal-card-head"><span className="portal-label">01 / Organiser</span><span className="portal-glyph">✦</span></div><h3>Donner une forme claire au moment.</h3><p>Invitations, tables, équipe et suivi : préparez tout depuis un espace calme.</p><ButtonLink href={portals.organizer}>Espace Organizer</ButtonLink><div className="portal-lines"><span /><span /><span /></div></article><article className="portal-card operations-card"><div className="portal-card-head"><span className="portal-label">02 / Accueillir</span><span className="portal-glyph">⌁</span></div><h3>Le terrain, en temps réel.</h3><p>Scannez, vérifiez, accueillez. Une information fiable pour chaque décision.</p><ButtonLink href={portals.operations} variant="quiet">Portail opérationnel</ButtonLink><div className="scan-visual"><span>QR</span><i>✓</i></div></article><article className="portal-card guest-card"><div className="portal-card-head"><span className="portal-label">03 / Participer</span><span className="portal-glyph">↗</span></div><h3>Répondre devrait être un plaisir.</h3><p>Un lien, quelques secondes, et chacun sait comment prendre part au moment.</p><ButtonLink href={portals.guest} variant="quiet">Espace invité</ButtonLink><div className="guest-pill"><span>✓</span> Présence confirmée</div></article></div></div></section>

    <section className="trust-section"><div className="container trust-grid"><div><Spark>La technologie à sa juste place</Spark><h2>Plus de maîtrise pour vous. Moins de friction pour vos invités.</h2></div><div className="trust-points"><div><strong>Une source de vérité</strong><p>Les informations importantes vivent au même endroit, avec des droits clairs pour chaque rôle.</p></div><div><strong>Des décisions qui circulent</strong><p>Les mises à jour utiles arrivent là où elles sont nécessaires, avant et pendant l&apos;événement.</p></div><div><strong>Une expérience qui reste humaine</strong><p>La technologie vous aide à être plus disponible pour les personnes qui comptent.</p></div></div></div></section>

    <section className="final-cta section-shell"><div className="container final-cta-inner"><div className="cta-corner">HG / 01</div><Spark>Le prochain événement commence ici</Spark><h2>Faites de la place<br /><em>pour le moment.</em></h2><p>Préparez moins de choses à retenir. Vivez davantage de ce qui arrive.</p><ButtonLink href={portals.organizer}>Découvrir HappiGuest</ButtonLink></div></section>

    <footer className="site-footer"><div className="container footer-top"><a className="brand footer-brand" href="#top"><Mark /><span>HappiGuest</span></a><p>Des événements plus simples à préparer,<br />plus naturels à vivre.</p><div className="footer-links"><div><strong>Explorer</strong><a href="#solution">La solution</a><a href="#experience">Comment ça marche</a><a href="#portails">Les espaces</a></div><div><strong>Accéder</strong><a href={portals.organizer}>Organizer <ArrowUpRight /></a><a href={portals.operations}>Opérations <ArrowUpRight /></a><a href={portals.guest}>Invitation <ArrowUpRight /></a></div></div></div><div className="container footer-bottom"><span>© 2026 HappiGuest</span><span>Une solution pensée pour les vrais moments.</span></div></footer>
  </main>;
}

