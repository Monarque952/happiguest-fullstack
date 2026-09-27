import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { describe, expect, it } from 'vitest';
import { appConfig } from '@/lib/config';

describe('contrat de livraison du client Web', () => {
  it('utilise la version API officielle et expose une vérification TypeScript', () => {
    const packageJson = JSON.parse(
      readFileSync(resolve(__dirname, '..', 'package.json'), 'utf8')
    ) as { scripts?: Record<string, string> };

    expect(appConfig.apiVersion).toBe('/api/v1');
    expect(packageJson.scripts?.typecheck).toBe('tsc --noEmit');
    expect(readFileSync(resolve(__dirname, '..', 'README.md'), 'utf8')).toContain(
      'HAPPIGUEST_BACKEND_URL'
    );
  });
});
