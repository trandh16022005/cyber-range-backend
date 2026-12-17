import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'
import { URL } from 'node:url'

export default defineConfig(({ mode }) => {
  const target =
    loadEnv(mode, '.', 'VITE_').VITE_BACKEND_PROXY_TARGET
    ?? 'http://127.0.0.1:8080'

  const proxy = {
    '/api/v1': {
      target,
      changeOrigin: true,
    },
  }

  return {
    plugins: [
      {
        name: 'protect-internal-agent-api',
        configurePreviewServer(server) {
          server.middlewares.use((req, res, next) => {
            let pathname: string

            try {
              pathname = decodeURIComponent(
                new URL(req.url ?? '/', 'http://127.0.0.1').pathname
              ).replace(/\/+/g, '/').toLowerCase()
            } catch {
              res.statusCode = 400
              res.end('Invalid request')
              return
            }

            if (
              pathname === '/api/v1/lab-agent' ||
              pathname.startsWith('/api/v1/lab-agent/')
            ) {
              res.statusCode = 403
              res.end('Internal API unavailable in LAN mode')
              return
            }

            next()
          })
        },
      },
      react(),
      tailwindcss(),
    ],
    server: {
      host: '127.0.0.1',
      port: 5173,
      strictPort: true,
      proxy,
    },
    preview: {
      host: '127.0.0.1',
      port: 5173,
      strictPort: true,
      proxy,
    },
  }
})