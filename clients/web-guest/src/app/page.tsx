import Image from "next/image";

export default function GuestLandingPage() { return <main className="shell"><div className="card center"><Image src="/happiguest-mark.svg" alt="" width={30} height={30} className="brand-mark" /><span className="eyebrow">HAPPIGUEST</span><h1>Votre invitation</h1><p>Ouvrez le lien reçu pour accéder à votre invitation et répondre au RSVP.</p></div></main>; }
