import { defineConfig, globalIgnores } from 'eslint/config';
import nextVitals from 'eslint-config-next/core-web-vitals';

export default defineConfig([
  ...nextVitals,
  {
    rules: {
      // French UI copy legitimately uses apostrophes and quotation marks.
      'react/no-unescaped-entities': 'off',
    },
  },
  globalIgnores(['.next/**', 'node_modules/**', 'coverage/**', 'dist/**']),
]);
