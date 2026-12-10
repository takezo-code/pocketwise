# ADR 001: Um saldo único, sempre calculado

## Status
Aceito

## Contexto
Apps de finanças costumam ter várias contas (banco, carteira, poupança). Para quem só quer saber
"quanto eu tenho e quanto posso gastar", isso vira trabalho extra: escolher a conta em cada
lançamento e fazer transferências entre elas.

## Decisão
O Pocketwise tem **um saldo só**. Ele nunca é guardado no banco; é calculado a cada consulta:

```
disponível = saldo inicial + entradas − saídas − dinheiro nos cofrinhos
total      = disponível + dinheiro nos cofrinhos
```

O saldo inicial vem do onboarding (`budget_settings.initial_balance`). As somas são feitas pelo
PostgreSQL (`SUM`), não em Java.

## Consequências
- Não existe saldo "dessincronizado": editar ou apagar um lançamento já muda o saldo.
- Um depósito no cofrinho é recusado se for maior que o disponível.
- Se o volume crescer muito, dá para trocar por um saldo materializado sem mudar a API.
