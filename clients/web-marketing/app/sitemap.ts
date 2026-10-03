import type { MetadataRoute } from 'next';
import { siteConfig } from '@/lib/portals';
import { publicRoutes } from '@/lib/seo';

export default function sitemap(): MetadataRoute.Sitemap {
  const lastModified = new Date();

  return publicRoutes.map((path) => ({
    url: `${siteConfig.domain}${path === '/' ? '' : path}`,
    lastModified,
    changeFrequency: path === '/' || path === '/contact' ? 'weekly' : 'monthly',
    priority: path === '/' ? 1 : path === '/contact' || path === '/solution' ? 0.9 : 0.7,
  }));
}
