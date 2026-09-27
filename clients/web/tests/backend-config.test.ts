import { afterEach, describe, expect, it } from 'vitest';
import { getBackendBaseUrl } from '@/lib/server/backend-url';

const originalBackendUrl = process.env.HAPPIGUEST_BACKEND_URL;

afterEach(() => {
  if (originalBackendUrl === undefined) {
    delete process.env.HAPPIGUEST_BACKEND_URL;
  } else {
    process.env.HAPPIGUEST_BACKEND_URL = originalBackendUrl;
  }
});

describe('configuration backend serveur', () => {
  it('refuse de démarrer les routes proxy sans URL explicitement configurée', () => {
    delete process.env.HAPPIGUEST_BACKEND_URL;
    expect(() => getBackendBaseUrl()).toThrow('HAPPIGUEST_BACKEND_URL');
  });

  it('normalise une URL backend configurée sans ajouter de destination implicite', () => {
    process.env.HAPPIGUEST_BACKEND_URL = 'https://api.example.test/';
    expect(getBackendBaseUrl()).toBe('https://api.example.test');
  });
});
