export interface EmptyStateInput {
  hasError: boolean;
  isLoading: boolean;
  hasData: boolean;
}

export function shouldShowEmptyState({
  hasError,
  isLoading,
  hasData,
}: EmptyStateInput): boolean {
  return !hasError && !isLoading && !hasData;
}
