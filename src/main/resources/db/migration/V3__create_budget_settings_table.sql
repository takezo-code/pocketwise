CREATE TABLE budget_settings (
    id                    SMALLINT PRIMARY KEY CHECK (id = 1),
    monthly_income        NUMERIC(19, 2) NOT NULL CHECK (monthly_income >= 0),
    initial_balance       NUMERIC(19, 2) NOT NULL,
    preset                VARCHAR(25)    NOT NULL,
    needs_percent         SMALLINT       NOT NULL CHECK (needs_percent BETWEEN 0 AND 100),
    wants_percent         SMALLINT       NOT NULL CHECK (wants_percent BETWEEN 0 AND 100),
    savings_percent       SMALLINT       NOT NULL CHECK (savings_percent BETWEEN 0 AND 100),
    onboarding_completed  BOOLEAN        NOT NULL DEFAULT FALSE,
    CONSTRAINT ck_budget_settings_total CHECK (needs_percent + wants_percent + savings_percent = 100)
);

INSERT INTO budget_settings
    (id, monthly_income, initial_balance, preset, needs_percent, wants_percent, savings_percent, onboarding_completed)
VALUES
    (1, 6000.00, 2000.00, 'FIFTY_THIRTY_TWENTY', 50, 30, 20, FALSE);
