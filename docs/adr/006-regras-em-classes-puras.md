# ADR 006: Cálculos em classes puras e Clock injetado

## Status
Aceito

## Contexto
O valor do projeto está nas contas: divisão do orçamento, status de vencimento, progresso do
cofrinho, taxa de poupança, alertas. Se essas contas ficam dentro dos services, misturadas com
repositórios, cada teste precisa de mocks ou de banco.

## Decisão
Cada regra é uma função pura em um record ou classe sem dependências:

| Classe | Calcula |
|---|---|
| `BudgetPlan` | Valida o plano e divide a renda por grupo |
| `PaymentStatus` / `FixedExpense.dueDateIn` | Status do mês e vencimento em meses curtos |
| `PiggyBankProgress` | Quanto falta, porcentagem e valor mensal |
| `PeriodSummary` | Saldo do período, taxa de poupança e peso das categorias |
| `BudgetComparison` | Planejado × real por grupo |
| `AlertRules` | Alertas do dashboard |
| `MonthEvolution` | Seis meses, incluindo meses sem lançamentos |

Os services só buscam dados e chamam essas funções. A data de "hoje" vem de um `Clock` injetado,
então os testes fixam a data.

## Consequências
- Testes unitários rápidos, sem Spring e sem banco, para todas as regras.
- Os testes de integração (Testcontainers) cobrem o caminho HTTP → banco.
