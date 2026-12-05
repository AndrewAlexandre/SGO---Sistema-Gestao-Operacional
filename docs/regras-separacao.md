# Regras de Separação de Pedidos

O processo de separação do SGO foi desenvolvido para registrar as quantidades solicitadas, separadas e faltantes de cada produto.

## Funcionamento

1. O operador seleciona um pedido.
2. Identifica o produto por meio do código de barras.
3. Consulta o endereço de armazenagem apresentado na lista de itens.
4. Informa a quantidade total separada.
5. Informa a quantidade total faltante, quando houver.
6. Registra as quantidades no sistema.

## Regras de validação

- As quantidades devem ser números inteiros e não negativos.
- A soma das quantidades separadas e faltantes não pode ultrapassar a quantidade solicitada.
- Não é permitido registrar as duas quantidades como zero.
- Os registros são feitos considerando os valores totais, e não apenas a quantidade acrescentada naquela operação.
- Um pedido somente pode ser finalizado quando todos os itens tiverem suas quantidades totalmente registradas.

O objetivo dessas regras é evitar divergências durante a separação e manter o acompanhamento dos pedidos atualizado.