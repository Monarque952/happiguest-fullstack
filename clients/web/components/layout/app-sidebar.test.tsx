import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { AppSidebar } from './app-sidebar';

vi.mock('next/navigation', () => ({
  usePathname: () => '/checkins/control',
}));

vi.mock('@/context/auth-context', () => ({
  useAuth: () => ({
    user: { displayName: 'Agent terrain', role: 'ADMIN' },
    hasRole: () => true,
  }),
}));

describe('navigation du portail opérations', () => {
  it('expose une navigation accessible avec la route courante identifiée', () => {
    render(<AppSidebar />);

    expect(screen.getByTestId('operations-sidebar')).toBeInTheDocument();
    expect(screen.getByRole('navigation', { name: 'Navigation opérations' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Contrôle & Scanner QR/ })).toHaveAttribute('aria-current', 'page');
  });
});
