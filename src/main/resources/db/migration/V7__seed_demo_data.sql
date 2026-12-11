INSERT INTO fixed_expenses (name, expected_amount, due_day, category_id) VALUES
    ('Aluguel',             1800.00, 10, (SELECT id FROM categories WHERE name = 'Moradia')),
    ('Conta de luz',         220.00, 15, (SELECT id FROM categories WHERE name = 'Contas da casa')),
    ('Internet',             120.00, 20, (SELECT id FROM categories WHERE name = 'Contas da casa')),
    ('Fatura do cartão',    1200.00, 25, (SELECT id FROM categories WHERE name = 'Cartão de crédito')),
    ('Assinatura do MMO',     75.00,  8, (SELECT id FROM categories WHERE name = 'Assinaturas'));

WITH months AS (
    SELECT (date_trunc('month', CURRENT_DATE) - make_interval(months => offset_month))::date AS first_day,
           offset_month
    FROM generate_series(0, 5) AS offset_month
),
template (day, description, category, amount, step) AS (
    VALUES
        ( 5, 'Salário',                  'Salário',     6000.00,   0.00),
        (18, 'Projeto freelance',        'Freelance',    850.00, 150.00),
        ( 3, 'Supermercado',             'Mercado',      420.00,  35.00),
        (17, 'Supermercado',             'Mercado',      380.00,  25.00),
        ( 7, 'Recarga do cartão de ônibus', 'Transporte', 160.00,   0.00),
        (21, 'Combustível',              'Transporte',   150.00,  20.00),
        (12, 'Farmácia',                 'Saúde',         90.00,  15.00),
        ( 9, 'Jantar fora',              'Restaurantes', 140.00,  30.00),
        (23, 'Almoço com amigos',        'Restaurantes',  95.00,  20.00),
        (14, 'Cinema',                   'Lazer',         80.00,  10.00),
        (26, 'Ingresso de show',         'Lazer',        180.00,  60.00),
        (19, 'Tênis novo',               'Compras',      260.00,  80.00)
)
INSERT INTO entries (description, amount, date, category_id)
SELECT t.description,
       t.amount + t.step * ((m.offset_month % 3) - 1),
       m.first_day + (t.day - 1),
       c.id
FROM months m
CROSS JOIN template t
JOIN categories c ON c.name = t.category
WHERE m.first_day + (t.day - 1) < CURRENT_DATE
  AND NOT (t.description = 'Projeto freelance' AND m.offset_month % 2 = 1)
  AND NOT (t.description = 'Tênis novo' AND m.offset_month % 3 <> 0);

WITH months AS (
    SELECT (date_trunc('month', CURRENT_DATE) - make_interval(months => offset_month))::date AS first_day,
           offset_month
    FROM generate_series(0, 5) AS offset_month
)
INSERT INTO entries (description, amount, date, category_id, fixed_expense_id, reference_month)
SELECT f.name,
       CASE f.name
           WHEN 'Conta de luz' THEN f.expected_amount + 15 * ((m.offset_month % 4) - 1)
           WHEN 'Fatura do cartão' THEN f.expected_amount + 110 * ((m.offset_month % 3) - 1)
           ELSE f.expected_amount
       END,
       m.first_day + (f.due_day - 2),
       f.category_id,
       f.id,
       m.first_day
FROM months m
CROSS JOIN fixed_expenses f
WHERE m.first_day + (f.due_day - 2) < CURRENT_DATE;

INSERT INTO piggy_banks (name, target_amount, target_date) VALUES
    ('Reserva de emergência', 18000.00, NULL),
    ('Viagem ao Japão',       15000.00, (date_trunc('month', CURRENT_DATE) + INTERVAL '10 months')::date);

WITH months AS (
    SELECT (date_trunc('month', CURRENT_DATE) - make_interval(months => offset_month))::date AS first_day
    FROM generate_series(0, 5) AS offset_month
)
INSERT INTO piggy_bank_movements (piggy_bank_id, type, amount, date)
SELECT p.id, 'DEPOSIT', CASE p.name WHEN 'Reserva de emergência' THEN 500.00 ELSE 350.00 END, m.first_day + 5
FROM months m
CROSS JOIN piggy_banks p
WHERE m.first_day + 5 < CURRENT_DATE;
