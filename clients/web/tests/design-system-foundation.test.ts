import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { describe, expect, it } from 'vitest';

const root = resolve(process.cwd(), '..', '..');
const foundation = resolve(root, 'brand', 'happiguest-web-foundation.css');
const globalStyles = [
  [resolve(root, 'clients', 'web', 'app', 'globals.css'), '../../../brand/happiguest-web-foundation.css'],
  [resolve(root, 'clients', 'web-organizer', 'src', 'app', 'globals.css'), '../../../../brand/happiguest-web-foundation.css'],
  [resolve(root, 'clients', 'web-guest', 'src', 'app', 'globals.css'), '../../../../brand/happiguest-web-foundation.css'],
] as const;

describe('shared HappiGuest Web foundation', () => {
  it('is imported by every métier client', () => {
    for (const [file, importPath] of globalStyles) {
      expect(readFileSync(file, 'utf8')).toContain(`@import "${importPath}"`);
    }
  });

  it('defines the shared accessibility and layout primitives', () => {
    const css = readFileSync(foundation, 'utf8');
    for (const selector of ['.hg-skip-link', '.hg-page', '.hg-panel', '.hg-control', '.hg-focus-ring', '.hg-eyebrow']) {
      expect(css).toContain(selector);
    }
    expect(css).toContain('--hg-space-page');
    expect(css).toContain('@media (prefers-reduced-motion: reduce)');
  });
});
