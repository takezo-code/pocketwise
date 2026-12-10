# ADR 008: Relatórios em PDF e CSV gerados no servidor

## Status
Aceito

## Contexto
A pessoa quer exportar um período (este mês, últimos 3 meses, este ano ou datas livres) com o
resumo e os gastos por categoria.

## Decisão
- Um único cálculo (`ReportService.summary` → `PeriodSummary`) alimenta três saídas:
  `GET /api/reports/summary` (JSON), `/summary.csv` e `/summary.pdf`.
- **CSV**: escrito à mão (`CsvReportWriter`), com BOM UTF-8 para o Excel abrir os acentos certo,
  `\r\n` como quebra de linha e aspas nas células que têm vírgula.
- **PDF**: OpenPDF (licença LGPL/MPL), com tabelas simples.
- Os arquivos vêm com `Content-Disposition: attachment` e nome com o período.

## Consequências
- JSON, CSV e PDF nunca mostram números diferentes.
- O front só precisa montar o link de download, sem gerar arquivos no navegador.
