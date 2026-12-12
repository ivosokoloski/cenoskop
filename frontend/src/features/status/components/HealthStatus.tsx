import { useEffect, useState } from 'react'
import { getHealth, type HealthResult } from '../api/getHealth'

export function HealthStatus() {
  const [result, setResult] = useState<HealthResult | null>(null)

  useEffect(() => {
    let cancelled = false
    getHealth().then((r) => {
      if (!cancelled) setResult(r)
    })
    return () => {
      cancelled = true
    }
  }, [])

  if (result === null) {
    return <p role="status">Checking…</p>
  }

  if (result.kind === 'ok') {
    return (
      <div role="status">
        <p>Backend: {result.health.backend}</p>
        <p>Database: {result.health.database}</p>
      </div>
    )
  }

  if (result.kind === 'database-down') {
    return (
      <div role="status">
        <p>Backend: OK</p>
        <p>Database: unavailable</p>
      </div>
    )
  }

  return <p role="status">Backend: unavailable</p>
}
