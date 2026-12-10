# ADR 009: Dados de demonstração relativos à data atual

## Status
Aceito

## Contexto
Quem clona o projeto precisa ver o dashboard cheio na primeira vez que abre. Dados com datas fixas
envelhecem: daqui a um ano o "mês atual" estaria vazio.

## Decisão
A migration `V7__seed_demo_data.sql` gera seis meses de lançamentos, pagamentos de gastos fixos e
depósitos nos cofrinhos **a partir de `CURRENT_DATE`**, com `generate_series`. Nada é criado com data
no futuro. A renda, o saldo inicial e o plano já vêm preenchidos, mas o onboarding aparece na
primeira visita para mostrar o fluxo.

`scripts/reset` apaga o volume e recria tudo, então os dados acompanham o dia em que o banco foi criado.

## Consequências
- Sempre há um mês atual com contas pagas, contas pendentes e alertas para mostrar.
- Os testes de integração usam datas muito antigas ou muito futuras (2021, 2095–2098) para não
  colidir com esses dados.
