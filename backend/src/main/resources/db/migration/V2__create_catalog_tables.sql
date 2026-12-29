-- Catalog tables (docs/plan.md, step 3; ADR-0015).
-- Order matters: a table must exist before another one can reference it.

-- A supermarket chain, for example Vero.
CREATE TABLE chain (
    -- The database generates the number; nobody assigns it by hand.
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Stable short name used by the code, for example 'vero'.
    code TEXT NOT NULL,
    -- Name shown to people, for example 'Vero'.
    name TEXT NOT NULL,

    -- Named constraints make error messages easy to read.
    CONSTRAINT chain_code_unique UNIQUE (code),
    CONSTRAINT chain_code_lowercase CHECK (code = lower(code))
);


CREATE TABLE store (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    chain_id BIGINT NOT NULL REFERENCES chain(id),
    external_code TEXT NOT NULL,
    name TEXT NOT NULL,
    address TEXT,

    CONSTRAINT store_chain_external_code_unique UNIQUE ( chain_id, external_code )
);

CREATE TABLE product (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL
);



CREATE TABLE store_product (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    chain_id BIGINT NOT NULL REFERENCES chain(id),
    product_id BIGINT REFERENCES product(id), 
    name TEXT NOT NULL,
    normalized_name TEXT NOT NULL,

    CONSTRAINT store_product_chain_name_unique UNIQUE (chain_id, normalized_name )
);


CREATE TABLE price_period (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    store_id BIGINT NOT NULL REFERENCES store(id),
    store_product_id BIGINT NOT NULL REFERENCES store_product(id), 
    price NUMERIC(12, 2) NOT NULL,
    regular_price NUMERIC(12, 2),
    valid_from DATE NOT NULL,
    valid_to DATE,

    CONSTRAINT price_period_price_not_negative CHECK (price >= 0),
    CONSTRAINT price_period_regular_price_not_negative CHECK (regular_price >= 0),
    CONSTRAINT price_period_dates_ordered CHECK (valid_from < valid_to),
    CONSTRAINT price_period_no_overlap EXCLUDE USING gist (
    store_id WITH =,
    store_product_id WITH =,
    daterange(valid_from, valid_to) WITH &&
)
);
