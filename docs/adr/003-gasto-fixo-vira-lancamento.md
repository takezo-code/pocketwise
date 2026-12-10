# ADR 003: Pagar um gasto fixo cria um lançamento

## Status
Aceito

## Contexto
Aluguel, luz, internet, fatura do cartão e assinaturas se repetem todo mês, mas o valor real pode
variar (a conta de luz nunca é igual). A pessoa precisa ver o que está pendente e registrar o que
pagou de verdade.

## Decisão
- `fixed_expenses` guarda o **modelo**: nome, valor previsto, dia do vencimento e categoria.
- O status do mês (`PAID`, `PENDING`, `OVERDUE`) é **calculado**, não salvo.
- Confirmar o pagamento (`POST /api/fixed-expenses/{id}/payments`) cria um **lançamento de despesa**
  com o valor real, ligado ao gasto fixo por `fixed_expense_id` e `reference_month`.
- Um índice único parcial (`fixed_expense_id, reference_month`) impede pagar o mesmo mês duas vezes.
- Vencimento no dia 31 cai no último dia dos meses mais curtos.
- Excluir um gasto fixo mantém os pagamentos antigos (`ON DELETE SET NULL`).

## Consequências
- O dashboard, o saldo e os relatórios só olham para `entries`: um gasto fixo pago é um gasto
  como qualquer outro.
- Desfazer um pagamento é só apagar o lançamento.
- Não existe job agendado gerando contas todo mês.
