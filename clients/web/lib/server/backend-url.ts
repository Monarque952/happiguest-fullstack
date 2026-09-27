export function getBackendBaseUrl(): string {
  const configuredUrl = process.env.HAPPIGUEST_BACKEND_URL?.trim();
  if (!configuredUrl) {
    throw new Error('HAPPIGUEST_BACKEND_URL must be configured for server routes');
  }

  let parsedUrl: URL;
  try {
    parsedUrl = new URL(configuredUrl);
  } catch {
    throw new Error('HAPPIGUEST_BACKEND_URL must be a valid absolute URL');
  }

  if (!['http:', 'https:'].includes(parsedUrl.protocol)) {
    throw new Error('HAPPIGUEST_BACKEND_URL must use HTTP or HTTPS');
  }

  return configuredUrl.replace(/\/+$/, '');
}
