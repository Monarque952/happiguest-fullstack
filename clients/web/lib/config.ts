export const appConfig = {
  apiBaseUrl: process.env.NEXT_PUBLIC_API_BASE_URL || '',
  apiVersion: '/api/v1',
  defaultPageSize: 50,
  maxPageSize: 100,
  appName: 'HappiGuest Web',
} as const;
