import test from 'node:test';
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';

const expectedApiOrigin = 'https://guest-api.happinesskolwezi.com/';

test('Android release workflow targets the public API origin', async () => {
  const workflow = await readFile(new URL('../.github/workflows/android-release.yml', import.meta.url), 'utf8');
  assert.ok(workflow.includes(`-PHAPPIGUEST_API_BASE_URL=${expectedApiOrigin}`));
});

test('deployment documentation names the public API origin', async () => {
  const deployment = await readFile(new URL('../DEPLOYMENT.md', import.meta.url), 'utf8');
  assert.ok(deployment.includes('- Public API hostname: `https://guest-api.happinesskolwezi.com`'));
});
