CREATE TABLE fixed_expenses (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name             VARCHAR(60)    NOT NULL,
    expected_amount  NUMERIC(19, 2) NOT NULL CHECK (expected_amount > 0),
    due_day          SMALLINT       NOT NULL CHECK (due_day BETWEEN 1 AND 31),
    category_id      BIGINT         NOT NULL REFERENCES categories (id),
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uk_fixed_expenses_name ON fixed_expenses (LOWER(name));

ALTER TABLE entries
    ADD COLUMN fixed_expense_id BIGINT REFERENCES fixed_expenses (id) ON DELETE SET NULL,
    ADD COLUMN reference_month  DATE,
    ADD CONSTRAINT ck_entries_reference_month CHECK (
        (fixed_expense_id IS NULL) OR (reference_month IS NOT NULL AND EXTRACT(DAY FROM reference_month) = 1)
    );

CREATE UNIQUE INDEX uk_entries_fixed_expense_month ON entries (fixed_expense_id, reference_month)
    WHERE fixed_expense_id IS NOT NULL;
