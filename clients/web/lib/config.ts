export const appConfig = {
  // Authentication is handled by the same-origin Next.js proxy. Keeping the
  // browser API origin relative ensures HttpOnly cookies are always included.
  apiBaseUrl: '',
  apiVersion: '/api/v1',
  defaultPageSize: 50,
  maxPageSize: 100,
  appName: 'HappiGuest Web',
} as const;
