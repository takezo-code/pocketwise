CREATE TABLE categories (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name          VARCHAR(60) NOT NULL,
    type          VARCHAR(10) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    budget_group  VARCHAR(10) CHECK (budget_group IN ('NEEDS', 'WANTS')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_categories_group_by_type CHECK (
        (type = 'EXPENSE' AND budget_group IS NOT NULL) OR (type = 'INCOME' AND budget_group IS NULL)
    )
);

CREATE UNIQUE INDEX uk_categories_name_type ON categories (LOWER(name), type);
