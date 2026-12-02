# Estrutura do Projeto SGO

O projeto SGO foi organizado em partes para facilitar o desenvolvimento e a manutenção do aplicativo.

## Organização dos arquivos

- *model:* contém as classes que representam os dados do sistema, como Pedido, Produto e ItemPedido.
- *repository:* responsável pelo acesso e pela consulta dos dados armazenados.
- *service:* concentra as regras de funcionamento da separação de pedidos.
- *database:* contém a estrutura e o gerenciamento do banco de dados SQLite.
- *adapter:* organiza a apresentação dos itens na lista de pedidos.
- *res:* reúne os layouts XML e os recursos visuais do aplicativo.

## Arquivos principais

- MainActivity.java: tela principal do aplicativo.
- SeparacaoActivity.java: tela utilizada durante a separação dos pedidos.
- BancoDados.java: gerenciamento do banco de dados.
- PedidoRepository.java: consultas e atualizações dos pedidos.
- ProdutoRepository.java: consulta dos produtos.
- SeparacaoService.java: regras da operação de separação.

Essa organização permite separar a interface, os dados e as regras de funcionamento do sistema.