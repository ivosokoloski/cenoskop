import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  test: {
    environment: 'jsdom', // a fake browser, so components can be rendered without a real one
    setupFiles: ['./src/test/setup.ts'],
  },
})
