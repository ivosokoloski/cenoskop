import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { HealthStatus } from './HealthStatus'
import { http, HttpResponse } from 'msw'
import { server } from '../../../test/msw/server'
describe('HealthStatus', () => {
  it('shows backend and database as OK when the backend answers 200', async () => {
    render(<HealthStatus />)

    expect(await screen.findByText('Backend: OK')).toBeInTheDocument()
    expect(screen.getByText('Database: OK')).toBeInTheDocument()
  })

  it('says the database is unavailable when the backend answers 503', async () => {
    server.use(
      http.get('*/api/health', () =>
        HttpResponse.json({ code: 'DATABASE_UNAVAILABLE' }, { status: 503 }),
      ),
    )

    render(<HealthStatus />)

    expect(await screen.findByText('Database: unavailable')).toBeInTheDocument()
    expect(screen.getByText('Backend: OK')).toBeInTheDocument()
  })

  it('says the backend is unavailable when there is no answer', async () => {
    server.use(http.get('*/api/health', () => HttpResponse.error()))

    render(<HealthStatus />)

    expect(await screen.findByText('Backend: unavailable')).toBeInTheDocument()
  })
})
