import Image from "next/image";

export default function GuestLandingPage() {
  return <main className="shell min-h-[100dvh]">
    <div className="brand" aria-label="HappiGuest, votre invitation">
      <Image className="brand-mark" src="/happiguest-mark.svg" alt="HappiGuest" width={40} height={40} />
      <div><span>HappiGuest</span><small>Votre invitation</small></div>
    </div>
    <div className="card center">
      <span className="eyebrow">HappiGuest</span>
      <h1>Votre invitation</h1>
      <p className="lead">Ouvrez le lien reçu pour accéder à votre invitation et répondre simplement à votre événement.</p>
    </div>
  </main>;
}
