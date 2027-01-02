-- The days on which the whole price list of a store was saved (ADR-0023).
-- No row means that we did not see the prices of that store on that day.
CREATE TABLE collected_day (
    store_id BIGINT NOT NULL REFERENCES store(id),
    day DATE NOT NULL,

    PRIMARY KEY (store_id, day)
);

-- The days before this table: a store was collected if any of its prices started or ended on that day.
INSERT INTO collected_day (store_id, day)
SELECT store_id, valid_from FROM price_period
UNION
SELECT store_id, valid_to FROM price_period WHERE valid_to IS NOT NULL;
