CREATE SEQUENCE IF NOT EXISTS entry_id_seq AS bigint;

CREATE TABLE IF NOT EXISTS entries (
    id        bigint NOT NULL UNIQUE,
    long_url  text   NOT NULL,
    short_url text   PRIMARY KEY
);
