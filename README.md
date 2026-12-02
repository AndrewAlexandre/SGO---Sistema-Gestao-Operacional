# SGO - Sistema de Gestão Operacional

## Sobre o projeto

O SGO (Sistema de Gestão Operacional) é um projeto desenvolvido com a proposta de auxiliar nas atividades de separação e conferência de pedidos em um ambiente de estoque.

A ideia surgiu da observação de processos comuns na logística, principalmente situações em que a separação é realizada manualmente e depende de conferências constantes para evitar erros.

O sistema busca tornar essa atividade mais organizada, facilitando a identificação dos produtos e o acompanhamento das quantidades solicitadas, separadas e faltantes.

## Objetivo

Desenvolver uma aplicação para dispositivos Android que auxilie o operador durante a separação de pedidos, permitindo consultar os itens, identificar os produtos por código de barras e registrar as quantidades movimentadas.

## Funcionalidades do MVP

- Listagem dos pedidos cadastrados.
- Identificação dos produtos por código de barras.
- Consulta do endereço de armazenagem de cada produto.
- Visualização das quantidades solicitadas.
- Registro das quantidades separadas e faltantes.
- Acompanhamento do andamento dos pedidos.
- Finalização do pedido após o preenchimento das quantidades.

## Organização do processo

O fluxo principal do sistema está concentrado na etapa de separação de pedidos:

1. O operador seleciona um pedido.
2. Identifica o produto pelo código de barras.
3. Consulta o endereço de armazenagem indicado na lista de itens.
4. Informa as quantidades separadas e faltantes.
5. Registra as informações no sistema.
6. Finaliza o pedido quando todos os itens estiverem conferidos.

## Tecnologias utilizadas

- Java
- Android
- Android Studio
- SQLite
- Gradle

## Desenvolvimento

O projeto foi desenvolvido como parte de uma atividade acadêmica do curso de Ciência da Computação, utilizando como referência um cenário de operação logística.

A proposta inicial foi manter o desenvolvimento focado em uma versão funcional, priorizando as necessidades da separação de pedidos. Dessa forma, o sistema pode receber novas funcionalidades e melhorias em versões futuras.

## Observação

Esta versão corresponde ao MVP do SGO e tem como foco o processo de separação e conferência de pedidos.