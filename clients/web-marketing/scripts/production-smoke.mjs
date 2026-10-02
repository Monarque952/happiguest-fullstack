const origin = process.env.MARKETING_WEB_ORIGIN ?? "http://127.0.0.1:3000";
const response = await fetch(origin);
if (!response.ok) throw new Error(`Marketing site returned HTTP ${response.status}`);
const body = await response.text();
for (const marker of ["HappiGuest", "L'événement", "Préparer mon événement"]) {
  if (!body.includes(marker)) throw new Error(`Missing smoke marker: ${marker}`);
}
console.log(`Marketing site smoke passed: ${origin}`);
