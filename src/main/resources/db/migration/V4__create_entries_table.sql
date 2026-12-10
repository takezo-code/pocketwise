CREATE TABLE entries (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    description  VARCHAR(120)   NOT NULL,
    amount       NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    date         DATE           NOT NULL,
    category_id  BIGINT         NOT NULL REFERENCES categories (id),
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_entries_date ON entries (date);
CREATE INDEX idx_entries_category ON entries (category_id);
