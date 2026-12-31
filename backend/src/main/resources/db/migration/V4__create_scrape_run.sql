-- One row per chain for every collection of prices (ADR-0019).
CREATE TABLE scrape_run (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    chain_code TEXT NOT NULL REFERENCES chain(code),
    status TEXT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    finished_at TIMESTAMPTZ,
    stores_succeeded INT NOT NULL DEFAULT 0,
    stores_failed INT NOT NULL DEFAULT 0,
    products_saved INT NOT NULL DEFAULT 0,

    CONSTRAINT scrape_run_status_known CHECK (status IN ('RUNNING', 'SUCCEEDED', 'PARTIAL', 'FAILED'))
);
