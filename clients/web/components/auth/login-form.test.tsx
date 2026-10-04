import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { LoginForm } from './login-form';

const login = vi.fn();
const push = vi.fn();

vi.mock('@/context/auth-context', () => ({
  useAuth: () => ({ login }),
}));

vi.mock('next/navigation', () => ({
  useRouter: () => ({ push }),
}));

vi.mock('next/image', () => ({
  default: (props: Record<string, unknown>) => (
    <span
      role="img"
      aria-label={String(props.alt ?? '')}
      data-image-src={String(props.src ?? '')}
    />
  ),
}));

describe('LoginForm opérations', () => {
  beforeEach(() => {
    login.mockReset();
    push.mockReset();
  });

  it('présente le contexte opérations et des champs accessibles', () => {
    render(<LoginForm />);

    expect(screen.getByText('Opérations et accueil terrain')).toBeInTheDocument();
    expect(screen.getByLabelText("Nom d'utilisateur")).toBeInTheDocument();
    expect(screen.getByLabelText('Mot de passe')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /se connecter/i }).closest('form')).toHaveAttribute('method', 'post');
  });

  it('conserve le payload de connexion et nettoie le nom utilisateur', async () => {
    login.mockResolvedValueOnce(undefined);
    render(<LoginForm />);

    fireEvent.change(screen.getByLabelText("Nom d'utilisateur"), {
      target: { value: '  agent-01  ' },
    });
    fireEvent.change(screen.getByLabelText('Mot de passe'), {
      target: { value: 'secret' },
    });
    fireEvent.submit(screen.getByRole('button', { name: /se connecter/i }));

    await waitFor(() => {
      expect(login).toHaveBeenCalledWith({
        username: 'agent-01',
        password: 'secret',
        deviceId: 'happiguest-web-client',
      });
    });
    expect(push).toHaveBeenCalledWith('/');
  });

  it('conserve une erreur lisible et l’action de réessai', async () => {
    login.mockRejectedValueOnce(new Error('Identifiants invalides'));
    render(<LoginForm />);

    fireEvent.change(screen.getByLabelText("Nom d'utilisateur"), {
      target: { value: 'agent-01' },
    });
    fireEvent.change(screen.getByLabelText('Mot de passe'), {
      target: { value: 'wrong' },
    });
    fireEvent.submit(screen.getByRole('button', { name: /se connecter/i }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Échec de connexion');
    expect(screen.getByRole('button', { name: /réessayer/i })).toBeInTheDocument();
  });

  it('utilise une composition pleine hauteur sans carte de formulaire', () => {
    render(<LoginForm />);

    const shell = screen.getByTestId('login-shell');
    expect(shell).toHaveClass('min-h-[100dvh]');
    expect(shell).toHaveClass('lg:grid-cols-2');
    expect(screen.getByTestId('login-brand-region')).toHaveClass('hidden');
    expect(screen.getByTestId('login-brand-region')).toHaveClass('lg:flex');
    expect(screen.getByTestId('login-form-region')).toHaveClass('min-h-[100dvh]');
    expect(screen.getByTestId('login-form-region')).not.toHaveClass('shadow-lg');
  });
});
