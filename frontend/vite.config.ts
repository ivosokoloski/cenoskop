import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // In development, /api goes to the local backend, so the browser sees one origin (no CORS).
    proxy: { '/api': 'http://localhost:8080' },
  },
  test: {
    environment: 'jsdom', // a fake browser, so components can be rendered without a real one
    setupFiles: ['./src/test/setup.ts'],
  },
})
