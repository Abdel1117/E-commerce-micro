import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

// Dev server only (`npm run dev`, http://localhost:5173). It forwards /api/* exactly like nginx
// does in Docker, so the app code always calls relative /api/... URLs.
// The services must be reachable on localhost: uncomment their debug `ports:` in docker-compose.yml.
const stripApiPrefix = (path: string) => path.replace(/^\/api/, '');

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    proxy: {
      '/api/products': { target: 'http://localhost:8081', rewrite: stripApiPrefix },
      '/api/categories': { target: 'http://localhost:8081', rewrite: stripApiPrefix },
      '/api/orders': { target: 'http://localhost:8082', rewrite: stripApiPrefix },
    },
  },
});
