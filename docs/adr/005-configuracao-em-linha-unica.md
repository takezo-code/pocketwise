# ADR 005: Configurações do orçamento em uma tabela de linha única

## Status
Aceito

## Contexto
O sistema não tem login (fora do escopo) e atende uma pessoa. O onboarding grava a renda mensal,
o saldo inicial e o plano escolhido.

## Decisão
`budget_settings` tem **uma linha só**, garantida por `CHECK (id = 1)` e criada pela migration.
`PUT /api/budget/settings` atualiza essa linha. Outra `CHECK` garante que as três porcentagens
somam 100, e o record `BudgetPlan` valida a mesma regra antes de chegar no banco.

Os presets são um `enum` em Java (`BudgetPreset`), porque são fixos e fazem parte da regra de
negócio, não são dados que a pessoa edita.

## Consequências
- Sem tabela de usuários nem chave estrangeira para "dono" em todo lugar.
- Para virar multiusuário: adicionar `user_id` nas tabelas e trocar a linha única por uma linha
  por usuário. A API de configurações não muda.
