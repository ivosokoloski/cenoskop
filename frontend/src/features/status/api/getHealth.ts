export type Health = { backend: string; database: string }

// What the screen needs to know, not raw HTTP details.
export type HealthResult =
  | { kind: 'ok'; health: Health }
  | { kind: 'database-down' } // backend answered 503
  | { kind: 'backend-down' } // no answer at all, or an unexpected one

export async function getHealth(): Promise<HealthResult> {
  try {
    const response = await fetch('/api/health')
    if (response.ok) {
      return { kind: 'ok', health: (await response.json()) as Health }
    }
    if (response.status === 503) {
      return { kind: 'database-down' }
    }
    return { kind: 'backend-down' }
  } catch {
    return { kind: 'backend-down' }
  }
}
