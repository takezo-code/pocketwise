# ADR 007: Front em HTML, CSS e JavaScript puro, servido pelo Spring

## Status
Aceito

## Contexto
O foco do portfólio é o backend, mas um app de finanças sem tela não mostra o seu valor.
Um framework (React, Angular) traria build com Node, outro container e outra stack para manter.

## Decisão
- Arquivos estáticos em `src/main/resources/static`, servidos pelo próprio Spring Boot.
- JavaScript com **ES modules** nativos do navegador: um módulo por tela (`pages/*.js`), um cliente
  HTTP (`api.js`) e utilitários de UI (`ui.js`). Sem bundler.
- Os elementos são criados com uma função `h()` (`document.createElement`), nunca com `innerHTML`,
  então texto digitado pela pessoa não vira HTML.
- Gráficos com **Chart.js** e fontes do Google Fonts, carregados por CDN.
- Erros da API (ProblemDetail) aparecem campo a campo nos formulários.

## Consequências
- `docker compose up` sobe tudo, sem etapa de build do front.
- Os gráficos e as fontes precisam de internet. Sem ela, a tela mostra um aviso no lugar dos gráficos
  e usa fontes do sistema.
