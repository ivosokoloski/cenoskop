// Runs before every test file.
import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterAll, afterEach, beforeAll } from 'vitest'
import { server } from './msw/server'

// A fake backend for all tests. A request with no matching handler fails the test.
beforeAll(() => server.listen({ onUnhandledFrame: 'error' }))
afterEach(() => {
  cleanup() // remove what the test rendered, so the next test starts with an empty page
  server.resetHandlers() // so one test's override does not leak into the next
})
afterAll(() => server.close())
