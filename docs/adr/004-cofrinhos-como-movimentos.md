# ADR 004: Cofrinhos guardam movimentos, não um saldo

## Status
Aceito

## Contexto
Um cofrinho separa dinheiro para um objetivo (viagem, reserva de emergência). Precisamos saber
quanto há em cada um, o histórico e quanto guardar por mês para chegar na meta.

## Decisão
- Cada depósito ou retirada é uma linha em `piggy_bank_movements`.
- O valor guardado é `SUM(depósitos) − SUM(retiradas)`, calculado pelo banco.
- Depositar tira o dinheiro do saldo **disponível**, sem mudar o **total**. Retirar faz o contrário.
- `PiggyBankProgress` é uma função pura que calcula: quanto falta, a porcentagem (limitada a 100%),
  os meses até a data-alvo (o mês atual conta) e o valor mensal necessário, arredondado **para cima**
  para não ficar faltando um centavo.
- Não há rendimento: fora do escopo.
- Só é possível excluir um cofrinho vazio.

## Consequências
- O histórico vem de graça e nada fica dessincronizado.
- Dar rendimento depois seria um novo tipo de movimento, sem mudar o resto.
