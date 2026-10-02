import { GuestRsvpFlow } from "@/components/guest-rsvp-flow";

export default async function GuestInvitationPage({ params }: { params: Promise<{ token: string }> }) {
  const { token } = await params;
  return <GuestRsvpFlow token={token} />;
}
