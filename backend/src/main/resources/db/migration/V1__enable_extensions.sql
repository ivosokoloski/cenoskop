-- PostgreSQL extensions the schema needs (docs/plan.md, steps 3 and 5).
-- "IF NOT EXISTS" makes the statement safe if an extension is already installed.

-- Vectors for embeddings and similarity search (matching v2, M5).
CREATE EXTENSION IF NOT EXISTS vector;

-- Trigram similarity for matching short receipt names to catalog names (M3).
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- Lets an exclusion constraint combine "=" with date ranges, so two price periods
-- of the same product in the same store cannot overlap (M1).
CREATE EXTENSION IF NOT EXISTS btree_gist;
