import { describe, expect, it } from 'vitest';
import { shouldShowEmptyState } from '@/lib/ui-state';

describe('états de données UI', () => {
  it('ne présente jamais un état vide lorsqu’un chargement a échoué', () => {
    expect(
      shouldShowEmptyState({ hasError: true, isLoading: false, hasData: false })
    ).toBe(false);
  });

  it('présente un état vide uniquement après un chargement réussi sans données', () => {
    expect(
      shouldShowEmptyState({ hasError: false, isLoading: false, hasData: false })
    ).toBe(true);
    expect(
      shouldShowEmptyState({ hasError: false, isLoading: false, hasData: true })
    ).toBe(false);
  });
});
