import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { describe, expect, it } from 'vitest';

const root = join(process.cwd(), '..', '..');

describe('contrat visuel HappiGuest partagé', () => {
  it('déclare les tokens sémantiques de la référence publique', () => {
    const tokens = readFileSync(join(root, 'brand', 'happiguest-web-tokens.css'), 'utf8');

    expect(tokens).toContain('--hg-brand: #5a45fe');
    expect(tokens).toContain('--hg-ink: #10182d');
    expect(tokens).toContain('--hg-surface: #fbfaf8');
    expect(tokens).toContain('--hg-focus-ring:');
    expect(tokens).toContain('--hg-radius-control:');
  });

  it.each([
    ['clients/web/app/globals.css', '@import "../../../brand/happiguest-web-tokens.css";'],
    ['clients/web-organizer/src/app/globals.css', '@import "../../../../brand/happiguest-web-tokens.css";'],
    ['clients/web-guest/src/app/globals.css', '@import "../../../../brand/happiguest-web-tokens.css";'],
  ])('importe le contrat dans %s', (relativePath, importLine) => {
    const stylesheet = readFileSync(join(root, relativePath), 'utf8');
    expect(stylesheet).toContain(importLine);
    expect(stylesheet).toContain('font-family: var(--hg-font-sans)');
  });

  it('expose les alias de marque attendus par les formulaires partagés', () => {
    const organizerStylesheet = readFileSync(join(root, 'clients/web-organizer/src/app/globals.css'), 'utf8');
    expect(organizerStylesheet).toContain('--hg-violet: var(--hg-brand)');
    expect(organizerStylesheet).toContain('--hg-violet-dark: var(--hg-brand-strong)');
  });

  it('applique les tokens aux primitives de contenu du portail opérations', () => {
    const pageHeader = readFileSync(join(root, 'clients/web/components/ui/page-header.tsx'), 'utf8');
    const loadingState = readFileSync(join(root, 'clients/web/components/ui/state-loading.tsx'), 'utf8');
    expect(pageHeader).toContain('var(--hg-line)');
    expect(pageHeader).toContain('var(--hg-ink)');
    expect(loadingState).toContain('var(--hg-brand)');
    expect(readFileSync(join(root, 'clients/web/components/ui/state-empty.tsx'), 'utf8')).toContain('var(--hg-brand)');
    expect(readFileSync(join(root, 'clients/web/components/statistics/kpi-metric.tsx'), 'utf8')).toContain('var(--hg-surface-raised)');
  });
});
