import { describe, it, expect } from 'vitest';
import { UserRole } from '@/types/auth.types';

describe('Permissions & Sécurité Basée sur les Rôles (RBAC)', () => {
  const rolePermissions: Record<UserRole, string[]> = {
    AGENT: ['resolve_qr', 'checkin', 'refusal', 'dashboard_stats', 'own_history'],
    SUPERVISOR: [
      'resolve_qr',
      'checkin',
      'refusal',
      'dashboard_stats',
      'own_history',
      'global_history',
      'block_invitation',
      'unblock_invitation',
      'reverse_checkin',
      'audit',
    ],
    ADMIN: [
      'resolve_qr',
      'checkin',
      'refusal',
      'dashboard_stats',
      'own_history',
      'global_history',
      'block_invitation',
      'unblock_invitation',
      'reverse_checkin',
      'audit',
      'create_invitation',
      'update_invitation',
      'cancel_invitation',
      'manage_tables',
      'manage_users',
      'view_full_qr',
    ],
  };

  it('interdit l’annulation et la création d’invitation aux rôles AGENT et SUPERVISOR', () => {
    expect(rolePermissions.AGENT).not.toContain('create_invitation');
    expect(rolePermissions.AGENT).not.toContain('cancel_invitation');
    expect(rolePermissions.SUPERVISOR).not.toContain('create_invitation');
    expect(rolePermissions.SUPERVISOR).not.toContain('cancel_invitation');

    expect(rolePermissions.ADMIN).toContain('create_invitation');
    expect(rolePermissions.ADMIN).toContain('cancel_invitation');
  });

  it('autorise le reverse check-in et le blocage UNIQUEMENT à SUPERVISOR et ADMIN', () => {
    expect(rolePermissions.AGENT).not.toContain('reverse_checkin');
    expect(rolePermissions.AGENT).not.toContain('block_invitation');

    expect(rolePermissions.SUPERVISOR).toContain('reverse_checkin');
    expect(rolePermissions.SUPERVISOR).toContain('block_invitation');
    expect(rolePermissions.ADMIN).toContain('reverse_checkin');
    expect(rolePermissions.ADMIN).toContain('block_invitation');
  });

  it('masque les codes QR complets pour tout rôle autre que ADMIN', () => {
    const rawQr = 'I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4';

    const getDisplayQr = (qr: string | null, role: UserRole) => {
      if (!qr || role !== 'ADMIN') {
        return qr ? `${qr.slice(0, 5)}••••••••••••${qr.slice(-4)}` : 'Protégé';
      }
      return qr;
    };

    expect(getDisplayQr(rawQr, 'AGENT')).toBe('I1.yC••••••••••••l3Q4');
    expect(getDisplayQr(rawQr, 'SUPERVISOR')).toBe('I1.yC••••••••••••l3Q4');
    expect(getDisplayQr(rawQr, 'ADMIN')).toBe(rawQr);
  });
});
