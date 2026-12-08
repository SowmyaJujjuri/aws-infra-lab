CREATE TABLE clicks (
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    entry_id   bigint NOT NULL REFERENCES entries(id) ON DELETE CASCADE,
    clicked_at timestamptz NOT NULL DEFAULT now()
);