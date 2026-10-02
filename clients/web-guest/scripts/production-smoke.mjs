const baseUrl = (process.env.GUEST_BASE_URL ?? "https://invite.happinesskolwezi.com").replace(/\/$/, "");

const checks = [
  ["guest shell", "/"],
  ["manifest", "/manifest.webmanifest"],
  ["service worker", "/sw.js"],
];

for (const [label, path] of checks) {
  const response = await fetch(`${baseUrl}${path}`, { redirect: "manual" });
  if (!response.ok) throw new Error(`${label}: expected 2xx, received ${response.status}`);
}

const shell = await fetch(`${baseUrl}/`).then((response) => response.text());
if (!shell.includes("HappiGuest")) throw new Error("guest shell: expected application marker is missing");

console.log(`guest smoke: PASS (${baseUrl})`);
