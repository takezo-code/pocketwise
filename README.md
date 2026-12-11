<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/logo-dark.png">
  <img src="docs/images/logo.png" alt="Pocketwise" width="420">
</picture>

**App de finanças pessoais focado em guardar dinheiro.<br>Você decide quanto quer poupar por mês e ele acompanha cada gasto para você chegar lá.**

[![CI](https://github.com/takezo-code/pocketwise/actions/workflows/ci.yml/badge.svg)](https://github.com/takezo-code/pocketwise/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-migrations-CC0200?logo=flyway&logoColor=white)
![Testcontainers](https://img.shields.io/badge/tested%20with-Testcontainers-2496ED?logo=docker&logoColor=white)
![Chart.js](https://img.shields.io/badge/Chart.js-4-FF6384?logo=chartdotjs&logoColor=white)

[Sobre](#-sobre-o-projeto) ·
[Telas](#️-telas) ·
[Funcionalidades](#-funcionalidades) ·
[Como rodar](#-como-rodar) ·
[API](#-explorando-a-api) ·
[Arquitetura](#-arquitetura) ·
[Decisões](#-decisões-técnicas) ·
[Testes](#-testes)

<img src="docs/images/dashboard.png" alt="Dashboard do Pocketwise: saldo total dividido entre disponível e guardado nos cofrinhos, resumo do mês, alerta de vencimento, quatro gráficos e os gastos fixos do mês" width="860">

</div>

---

## 📌 Sobre o projeto

A maioria dos apps de finanças pergunta **"onde você gastou?"**. O Pocketwise pergunta
**"quanto você está conseguindo guardar?"**.

O nome junta *pocket* (bolso) e *wise* (esperto): ser esperto com o próprio bolso. É também um aceno
à expressão *penny-wise*, de quem cuida bem de cada centavo.

A pessoa abre o app, informa quanto ganha e escolhe como quer dividir a renda (50/30/20, 60/30/10,
70/20/10 ou uma divisão própria). A partir daí, cada gasto cai em **necessidades** ou **desejos**, as
contas que se repetem todo mês aparecem sozinhas como pendentes, e o dinheiro separado para um
objetivo fica guardado em **cofrinhos**. O dashboard compara o mês com o plano e avisa quando algo
sai do trilho.

Decisões de produto que guiaram o projeto:

- **Um saldo só.** Nada de cadastrar contas e transferir entre elas: o app mostra quanto você tem,
  quanto está livre para gastar e quanto está guardado.
- **Gastos fixos com valor real.** O aluguel é previsto todo mês, mas a conta de luz nunca vem igual:
  você confirma o valor pago e ele vira um lançamento.
- **Os números são sempre calculados** a partir dos lançamentos, nunca guardados, para não existir
  saldo dessincronizado.

É o segundo app de finanças do meu portfólio backend, agora com produto pensado de ponta a ponta:
regras de negócio isoladas em funções puras, banco versionado, testes com PostgreSQL real e uma
interface que mostra o valor do backend.

---

## 🖼️ Telas

| Gastos fixos do mês | Cofrinhos |
|---|---|
| <img src="docs/images/fixed-expenses.png" alt="Lista de gastos fixos com status pago, pendente e ações de marcar como pago" width="420"> | <img src="docs/images/piggy-banks.png" alt="Cofrinhos com barra de progresso e quanto guardar por mês" width="420"> |

| Relatórios com exportação |
|---|
| <img src="docs/images/reports.png" alt="Relatório do período com atalhos de período, resumo, gastos por categoria e botões de download CSV e PDF" width="860"> |

---

## ✨ Funcionalidades

| Módulo | O que faz | Regras de negócio |
|---|---|---|
| **Onboarding e orçamento** | Renda mensal, saldo inicial e plano de divisão da renda | Presets 50/30/20, 60/30/10, 70/20/10 ou personalizado; as três fatias somam 100% |
| **Categorias** | Categorias de entrada e de despesa | Toda despesa pertence a **necessidades** ou **desejos**; nome único por tipo; não exclui categoria em uso |
| **Lançamentos** | Entradas e saídas com filtro por período, tipo e categoria | Valor positivo com 2 casas; o tipo vem da categoria; padrão é o mês atual |
| **Gastos fixos** | Cadastro completo (criar, editar, excluir) de contas mensais | Status do mês calculado (pago, pendente, atrasado); pagar cria um lançamento com o valor real; um pagamento por mês; dia 31 vira o último dia em meses curtos |
| **Saldo único** | Total, disponível e guardado | `saldo inicial + entradas − saídas`; depositar no cofrinho tira do disponível sem mudar o total |
| **Cofrinhos** | Objetivos com depósitos, retiradas e histórico | Não deposita mais do que o disponível; não retira mais do que tem; quanto guardar por mês até a data-alvo; só exclui cofrinho vazio |
| **Dashboard** | Tudo do mês em uma tela | Taxa de poupança, gastos por categoria, planejado × real, evolução de 6 meses e gastos fixos do mês |
| **Alertas** | Avisos no topo do dashboard | Saldo negativo, conta atrasada, conta vencendo em até 5 dias, grupo acima de 90% ou de 100% do plano |
| **Relatórios** | Resumo de qualquer período | Atalhos (este mês, últimos 3 meses, este ano); exporta **CSV** (abre no Excel) e **PDF** |

**Fora do escopo, de propósito:** login, deploy, cartão de crédito com fatura e parcelas (a fatura é
um gasto fixo) e rendimento dos cofrinhos.

---

## 🚀 Como rodar

### Pré-requisitos

| Ferramenta | Para quê |
|---|---|
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | Sobe o PostgreSQL e a aplicação. É o suficiente para usar o app |
| Java 21 + Maven 3.9 | Só para rodar pela IDE ou executar os testes |

### 1. Clonar

```bash
git clone https://github.com/takezo-code/pocketwise.git
cd pocketwise
```

### 2. Subir tudo

```bash
docker compose up --build
```

Ou use os scripts prontos (Windows `.bat`, Linux/macOS `.sh`):

| Script | O que faz |
|---|---|
| `scripts/start` | Sobe o banco e a aplicação em segundo plano |
| `scripts/start-db` | Sobe só o PostgreSQL, para rodar a aplicação pela IDE |
| `scripts/reset` | Apaga os dados e recria tudo com os dados de demonstração |
| `scripts/stop` | Para os containers, mantendo os dados |

| Endereço | O que é |
|---|---|
| http://localhost:8080 | A aplicação |
| http://localhost:8080/swagger-ui.html | Documentação interativa da API |
| http://localhost:8080/actuator/health | Health check |

### 3. Dados de demonstração

O banco já nasce com **seis meses de histórico** contados a partir do dia em que foi criado: salário,
mercado, restaurantes, cinco gastos fixos (aluguel, luz, internet, fatura do cartão e uma assinatura)
e dois cofrinhos (reserva de emergência e viagem). Na primeira visita aparece o onboarding com os
valores preenchidos; é só confirmar.

### Parar e recomeçar

```bash
docker compose down      # para, mantendo os dados
docker compose down -v   # para e apaga os dados (o próximo "up" recria a demonstração)
```

### Rodar pela IDE

Suba só o banco (`scripts/start-db` ou `docker compose up -d postgres`) e execute
`PocketwiseApplication`. A aplicação conecta em `localhost:5434`.

### Variáveis de ambiente

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5434/pocketwise` |
| `DB_USERNAME` | `pocketwise` |
| `DB_PASSWORD` | `pocketwise` |

---

## 🔌 Explorando a API

Todos os endpoints estão no Swagger UI. Os principais:

| Recurso | Endpoints |
|---|---|
| Orçamento | `GET /api/budget/presets` · `GET/PUT /api/budget/settings` |
| Categorias | `GET/POST /api/categories` · `GET/PUT/DELETE /api/categories/{id}` |
| Lançamentos | `GET /api/entries?from&to&type&categoryId` · `POST` · `GET/PUT/DELETE /api/entries/{id}` |
| Gastos fixos | `GET/POST /api/fixed-expenses` · `GET /api/fixed-expenses/month?month=yyyy-MM` · `POST /api/fixed-expenses/{id}/payments` |
| Cofrinhos | `GET/POST /api/piggy-banks` · `POST /api/piggy-banks/{id}/movements` · `GET /api/piggy-banks/{id}/movements` |
| Saldo | `GET /api/balance` |
| Dashboard | `GET /api/dashboard?month=yyyy-MM` |
| Relatórios | `GET /api/reports/summary?from&to` · `/summary.csv` · `/summary.pdf` |

### Exemplo: confirmar o pagamento da conta de luz

```http
POST /api/fixed-expenses/2/payments
Content-Type: application/json

{ "month": "2026-12", "amount": 236.40, "paidOn": "2026-12-14" }
```

```json
{
  "id": 61,
  "description": "Conta de luz",
  "amount": 236.40,
  "date": "2026-12-14",
  "type": "EXPENSE",
  "category": { "id": 4, "name": "Contas da casa" },
  "fixedExpenseId": 2
}
```

### Exemplo: progresso de um cofrinho

```json
{
  "id": 2,
  "name": "Viagem ao Japão",
  "targetAmount": 15000.00,
  "targetDate": "2027-10-01",
  "progress": {
    "saved": 2100.00,
    "remaining": 12900.00,
    "percentage": 14,
    "monthsLeft": 11,
    "monthlyNeeded": 1172.73,
    "completed": false
  }
}
```

### Erros

Todos os erros seguem o **ProblemDetail (RFC 9457)**. Erros de validação trazem o campo:

```json
{
  "status": 400,
  "title": "Dados inválidos",
  "detail": "Um ou mais campos são inválidos",
  "errors": { "amount": "Precisa ser maior que zero", "categoryId": "Campo obrigatório" }
}
```

| Status | Quando |
|---|---|
| `400` | Campo inválido, JSON malformado, período com `from` depois de `to`, plano que não soma 100% |
| `404` | Recurso não existe |
| `409` | Regra de negócio: nome repetido, mês já pago, depósito maior que o disponível, categoria em uso |

---

## 🧱 Arquitetura

Monólito em camadas, organizado **por funcionalidade**:

```
 Navegador (HTML + CSS + JS modules + Chart.js)
        │  fetch / JSON
        ▼
 ┌──────────────────────────────────────────────┐
 │ Controller   valida a entrada (Bean Validation) e devolve DTOs
 ├──────────────────────────────────────────────┤
 │ Service      orquestra: busca dados e chama as regras
 │   └─ Regras puras: BudgetPlan, PiggyBankProgress, PeriodSummary,
 │                    BudgetComparison, AlertRules, MonthEvolution
 ├──────────────────────────────────────────────┤
 │ Repository   Spring Data JPA + consultas agregadas (SUM / GROUP BY)
 └──────────────────────────────────────────────┘
        │
        ▼
 PostgreSQL 17  (schema versionado pelo Flyway)
```

### Modelo de dados

```mermaid
erDiagram
    CATEGORIES ||--o{ ENTRIES : classifica
    CATEGORIES ||--o{ FIXED_EXPENSES : classifica
    FIXED_EXPENSES |o--o{ ENTRIES : "pagamento do mês"
    PIGGY_BANKS ||--o{ PIGGY_BANK_MOVEMENTS : tem

    CATEGORIES {
        bigint id PK
        varchar name
        varchar type "INCOME | EXPENSE"
        varchar budget_group "NEEDS | WANTS | null"
    }
    ENTRIES {
        bigint id PK
        varchar description
        numeric amount
        date date
        bigint category_id FK
        bigint fixed_expense_id FK "nullable"
        date reference_month "nullable"
    }
    FIXED_EXPENSES {
        bigint id PK
        varchar name
        numeric expected_amount
        smallint due_day
        bigint category_id FK
    }
    PIGGY_BANKS {
        bigint id PK
        varchar name
        numeric target_amount
        date target_date "nullable"
    }
    PIGGY_BANK_MOVEMENTS {
        bigint id PK
        bigint piggy_bank_id FK
        varchar type "DEPOSIT | WITHDRAWAL"
        numeric amount
        date date
    }
    BUDGET_SETTINGS {
        smallint id PK "sempre 1"
        numeric monthly_income
        numeric initial_balance
        varchar preset
        smallint needs_percent
        smallint wants_percent
        smallint savings_percent
    }
```

### Estrutura de pastas

```
src/main/java/com/portfolio/pocketwise
├── balance/        saldo único (disponível, guardado, total)
├── budget/         presets, plano e configurações do onboarding
├── category/       categorias e grupos do orçamento
├── dashboard/      dashboard, comparação com o plano, evolução e alertas
├── entry/          entradas e saídas
├── fixedexpense/   gastos fixos e pagamentos do mês
├── piggybank/      cofrinhos, movimentos e progresso
├── report/         resumo do período, CSV e PDF
└── shared/         erros (ProblemDetail), OpenAPI e Clock

src/main/resources
├── db/migration/   V1…V7 (schema + categorias + dados de demonstração)
└── static/         index.html, css/, js/app.js, js/pages/*.js
```

---

## 🧠 Decisões técnicas

| # | Decisão | Por quê |
|---|---|---|
| [001](docs/adr/001-saldo-unico-calculado.md) | Um saldo único, sempre calculado | Menos atrito para a pessoa e nenhum saldo dessincronizado |
| [002](docs/adr/002-grupos-do-orcamento-na-categoria.md) | Necessidade/desejo mora na categoria | Comparar com o plano sem perguntar nada a mais em cada gasto |
| [003](docs/adr/003-gasto-fixo-vira-lancamento.md) | Pagar um gasto fixo cria um lançamento | Valor real registrado; dashboard e relatórios só olham para lançamentos |
| [004](docs/adr/004-cofrinhos-como-movimentos.md) | Cofrinhos guardam movimentos | Histórico de graça e valor guardado sempre correto |
| [005](docs/adr/005-configuracao-em-linha-unica.md) | Configurações em tabela de linha única | Sem login no escopo; fácil de virar multiusuário depois |
| [006](docs/adr/006-regras-em-classes-puras.md) | Regras em funções puras + `Clock` injetado | Testes rápidos e determinísticos para todas as contas |
| [007](docs/adr/007-front-estatico.md) | Front em JS puro servido pelo Spring | Um `docker compose up` sobe tudo, sem build de front |
| [008](docs/adr/008-relatorios-pdf-csv-no-servidor.md) | PDF e CSV gerados no servidor | JSON, CSV e PDF saem do mesmo cálculo |
| [009](docs/adr/009-dados-de-demonstracao.md) | Dados de demonstração relativos à data atual | O dashboard nunca abre vazio, em qualquer dia |

**Outras escolhas:**

- **`BigDecimal`** para todo valor em dinheiro, `NUMERIC(19,2)` no banco e arredondamento explícito
  (`HALF_UP` para porcentagens, `UP` para o valor mensal do cofrinho).
- **Somas no banco** (`SUM`, `GROUP BY`, projeções em records) em vez de carregar listas para o Java.
- **Restrições no banco também:** `CHECK` para tipos, porcentagens e valores positivos, índice único
  parcial para "um pagamento por mês".
- **`open-in-view: false`** e `join fetch` nas listagens, para não ter consultas escondidas.
- **Nenhum `innerHTML`** no front: tudo é criado com `document.createElement`.

---

## 🧪 Testes

**44 testes**, rodando com `mvn verify` e no GitHub Actions a cada push.

| Nível | Classes | O que garante | Precisa de |
|---|---|---|---|
| Unitário (regras) | `BudgetPlanTest`, `PiggyBankProgressTest`, `FixedExpenseRulesTest`, `PeriodSummaryTest`, `DashboardRulesTest` | Divisão do orçamento, vencimentos, status, progresso, taxa de poupança, alertas, CSV | Nada |
| Unitário (service) | `CategoryServiceTest` | Validações antes de tocar o banco | Mockito |
| Integração | `CategoryIntegrationTest`, `BudgetIntegrationTest`, `EntryIntegrationTest`, `FixedExpenseIntegrationTest`, `PiggyBankIntegrationTest`, `ReportIntegrationTest`, `DashboardIntegrationTest` | HTTP → service → PostgreSQL real: status, JSON, migrations, constraints, downloads | Docker |

```bash
mvn verify
```

Os testes de integração sobem um **PostgreSQL 17 de verdade** com Testcontainers, então as
migrations, as `CHECK` e as consultas agregadas são testadas no mesmo banco da produção.

---

## 🛠️ Tecnologias

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 4 (Web MVC, Data JPA, Validation, Actuator) |
| Banco | PostgreSQL 17, Flyway |
| Documentação | springdoc-openapi (Swagger UI), ADRs |
| Relatórios | OpenPDF, CSV escrito à mão |
| Front | HTML, CSS, JavaScript (ES modules), Chart.js |
| Testes | JUnit 5, AssertJ, Mockito, MockMvc, Testcontainers |
| Infra | Docker (multi-stage), Docker Compose, GitHub Actions |

---

## 🔭 O que eu mudaria se este projeto crescesse?

| Tema | Hoje | Com mais usuários |
|---|---|---|
| **Usuários** | Uma pessoa, sem login | Spring Security com JWT, `user_id` em todas as tabelas e a configuração por usuário |
| **Saldo e dashboard** | Calculados a cada requisição | Resumos mensais materializados, atualizados por evento ao salvar um lançamento |
| **Gastos fixos** | Pagamento confirmado manualmente | Lembrete por e-mail ou push antes do vencimento |
| **Cartão de crédito** | A fatura é um gasto fixo | Cartões com fatura, fechamento e parcelas |
| **Cofrinhos** | Sem rendimento | Rendimento como um novo tipo de movimento |
| **Front** | JS puro com Chart.js por CDN | Framework com build, testes de interface e PWA para uso no celular |
| **Idioma** | Interface, mensagens e relatórios só em português | Internacionalização com `MessageSource` e escolha de idioma na interface |

---

## 👤 Autor

Feito por **Gabriel Ribeiro** como parte de um portfólio de projetos backend com Java e Spring.

[![GitHub](https://img.shields.io/badge/GitHub-takezo--code-181717?logo=github)](https://github.com/takezo-code)
