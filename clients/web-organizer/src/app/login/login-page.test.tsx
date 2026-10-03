// @vitest-environment jsdom

import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import LoginPage from './page';

const replace = vi.fn();
const refresh = vi.fn();

vi.mock('next/navigation', () => ({
  useRouter: () => ({ replace, refresh }),
}));

vi.mock('@/lib/runtime', () => ({
  appPath: (path: string) => path,
}));

describe('connexion espace organisateur', () => {
  afterEach(() => {
    cleanup();
  });

  beforeEach(() => {
    replace.mockReset();
    refresh.mockReset();
    vi.restoreAllMocks();
  });

  it('présente le contexte organisateur et des champs accessibles', () => {
    render(<LoginPage />);

    expect(screen.getByText('Espace organisateur')).toBeTruthy();
    expect(screen.getByText(/préparez vos événements/i)).toBeTruthy();
    expect(screen.getByLabelText('Identifiant')).toBeTruthy();
    expect(screen.getByLabelText('Mot de passe')).toBeTruthy();
  });

  it('conserve le POST de connexion et la redirection vers les événements', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(null, { status: 204 }),
    );
    render(<LoginPage />);

    fireEvent.change(screen.getByLabelText('Identifiant'), {
      target: { value: 'organisateur' },
    });
    fireEvent.change(screen.getByLabelText('Mot de passe'), {
      target: { value: 'secret' },
    });
    fireEvent.submit(screen.getByRole('button', { name: /se connecter/i }));

    await waitFor(() => {
      expect(fetchMock).toHaveBeenCalledWith('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username: 'organisateur', password: 'secret' }),
      });
    });
    expect(replace).toHaveBeenCalledWith('/events');
    expect(refresh).toHaveBeenCalledOnce();
  });

  it('affiche le message d’erreur renvoyé par l’API', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ error: { message: 'Identifiants invalides' } }), {
        status: 401,
        headers: { 'Content-Type': 'application/json' },
      }),
    );
    render(<LoginPage />);

    fireEvent.change(screen.getByLabelText('Identifiant'), {
      target: { value: 'organisateur' },
    });
    fireEvent.change(screen.getByLabelText('Mot de passe'), {
      target: { value: 'wrong' },
    });
    fireEvent.submit(screen.getByRole('button', { name: /se connecter/i }));

    expect((await screen.findByRole('alert')).textContent).toContain('Identifiants invalides');
  });

  it('désactive l’action pendant la requête et garde la composition sans carte', async () => {
    let resolveFetch: (response: Response) => void = () => undefined;
    vi.spyOn(globalThis, 'fetch').mockImplementation(
      () => new Promise((resolve) => { resolveFetch = resolve; }),
    );
    render(<LoginPage />);

    fireEvent.change(screen.getByLabelText('Identifiant'), {
      target: { value: 'organisateur' },
    });
    fireEvent.change(screen.getByLabelText('Mot de passe'), {
      target: { value: 'secret' },
    });
    fireEvent.submit(screen.getByRole('button', { name: /se connecter/i }));

    await waitFor(() => {
      expect(screen.getByRole('button', { name: /connexion/i }).hasAttribute('disabled')).toBe(true);
    });
    expect(screen.getByTestId('login-shell').className).toContain('min-h-[100dvh]');
    expect(screen.getByTestId('login-shell').className).toContain('lg:grid-cols-2');
    expect(screen.getByTestId('login-brand-region').className).toContain('hidden');
    expect(screen.getByTestId('login-brand-region').className).toContain('lg:flex');
    expect(screen.getByTestId('login-form-region').className).toContain('min-h-[100dvh]');
    expect(screen.getByTestId('login-form-region').className).not.toContain('shadow-lg');

    resolveFetch(new Response(null, { status: 204 }));
  });
});
