# Banco de Dados e Endereçamento

O SGO utiliza SQLite para armazenar as informações necessárias ao funcionamento do aplicativo.

## Organização dos dados

O banco de dados possui tabelas destinadas ao armazenamento de:

- Pedidos: identificação e situação dos pedidos.
- Produtos: código de barras e descrição dos produtos.
- Endereços: localização física dos produtos no depósito.
- Itens do pedido: produtos solicitados e suas respectivas quantidades.

## Endereçamento do depósito

Para o MVP, foi definida uma estrutura com 30 endereços de armazenagem.

O depósito utiliza uma rua, dividida entre lado ímpar e lado par, com posições e andares.

Cada endereço identifica uma localização específica para facilitar a busca dos produtos durante a separação.

## Quantidades

O sistema registra três informações principais:

- Quantidade solicitada.
- Quantidade separada.
- Quantidade faltante.

Nesta versão, o objetivo é acompanhar a separação dos pedidos. O controle de saldo de estoque não faz parte do escopo do MVP.