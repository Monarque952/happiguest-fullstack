import { existsSync, readFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { resolve } from 'node:path';
import { describe, expect, it } from 'vitest';

const root = resolve(__dirname, '..');

describe('integrated web client archive safety', () => {
  it('contains the application source and no generated or secret artifacts', () => {
    expect(existsSync(resolve(root, 'app/layout.tsx'))).toBe(true);
    expect(existsSync(resolve(root, 'lib/api/client.ts'))).toBe(true);
    expect(existsSync(resolve(root, '.env.local'))).toBe(false);
    expect(existsSync(resolve(root, 'bun.lock'))).toBe(false);
    expect(execFileSync('git', ['ls-files', 'node_modules'], { cwd: root, encoding: 'utf8' })).toBe('');
    expect(execFileSync('git', ['ls-files', '.next'], { cwd: root, encoding: 'utf8' })).toBe('');
  });

  it('does not retain AI Studio or Firebase runtime dependencies', () => {
    const packageJson = JSON.parse(
      readFileSync(resolve(root, 'package.json'), 'utf8')
    ) as {
      dependencies?: Record<string, string>;
      devDependencies?: Record<string, string>;
    };
    const dependencies = {
      ...packageJson.dependencies,
      ...packageJson.devDependencies,
    };

    expect(dependencies['@google/genai']).toBeUndefined();
    expect(dependencies['firebase-tools']).toBeUndefined();
  });
});
