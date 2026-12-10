# ADR 002: O grupo do orçamento mora na categoria

## Status
Aceito

## Contexto
Os presets (50/30/20, 60/30/10, 70/20/10 ou personalizado) dividem a renda em **necessidades**,
**desejos** e **poupança**. Para comparar o planejado com o real, cada gasto precisa cair em um
desses grupos.

## Opções consideradas
1. Perguntar o grupo em cada lançamento.
2. Ligar o grupo à categoria: "Aluguel" é sempre necessidade, "Restaurantes" é sempre desejo.

## Decisão
Opção 2. Toda categoria de **despesa** tem `budget_group` (`NEEDS` ou `WANTS`). Categorias de
**entrada** não têm. Uma `CHECK` no banco garante a regra, e o service devolve 400 com uma mensagem
clara.

A **poupança** não é uma categoria: é o que sobra no mês (`entradas − saídas`), comparado com a
fatia de poupança do plano.

## Consequências
- Lançar um gasto continua sendo um formulário de quatro campos.
- Mudar o grupo de uma categoria muda a comparação dos meses passados também. Para este projeto
  isso é aceitável e até desejável (a pessoa está corrigindo a classificação).
