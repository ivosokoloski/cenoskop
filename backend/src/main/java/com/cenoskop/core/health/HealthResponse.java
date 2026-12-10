package com.cenoskop.core.health;

/** What GET /api/health returns. A record DTO: only data, turned into JSON by Spring. */
record HealthResponse(String backend, String database) {}
