import { http, HttpResponse } from 'msw'

// The default fake backend: everything is fine. A test overrides it with server.use(...).
export const handlers = [
  http.get('*/api/health', () => HttpResponse.json({ backend: 'OK', database: 'OK' })),
]
