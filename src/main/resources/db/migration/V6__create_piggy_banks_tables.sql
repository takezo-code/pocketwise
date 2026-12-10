CREATE TABLE piggy_banks (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           VARCHAR(60)    NOT NULL,
    target_amount  NUMERIC(19, 2) NOT NULL CHECK (target_amount > 0),
    target_date    DATE,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uk_piggy_banks_name ON piggy_banks (LOWER(name));

CREATE TABLE piggy_bank_movements (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    piggy_bank_id  BIGINT         NOT NULL REFERENCES piggy_banks (id) ON DELETE CASCADE,
    type           VARCHAR(10)    NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAWAL')),
    amount         NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    date           DATE           NOT NULL,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_piggy_bank_movements_piggy_bank ON piggy_bank_movements (piggy_bank_id);
CREATE INDEX idx_piggy_bank_movements_date ON piggy_bank_movements (date);
