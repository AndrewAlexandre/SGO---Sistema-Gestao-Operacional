package com.sgo.operacional.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BancoDados extends SQLiteOpenHelper {

    private static final String NOME_BANCO = "sgo.db";
    private static final int VERSAO = 2;

    // Construtor utilizado normalmente pelo aplicativo.
    // Continua utilizando o banco oficial sgo.db.
    public BancoDados(Context context) {
        this(context, NOME_BANCO);
    }

    // Construtor que permite escolher outro banco.
    // Será utilizado pelos testes de integração.
    public BancoDados(Context context, String nomeBanco) {
        super(context, nomeBanco, null, VERSAO);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Tabela de pedidos
        db.execSQL("CREATE TABLE Pedido (" +
                "id_pedido INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "codigo_pedido TEXT NOT NULL UNIQUE, " +
                "status TEXT NOT NULL)");

        // Tabela de endereços físicos
        criarTabelaEndereco(db);

        // Tabela de produtos
        db.execSQL("CREATE TABLE Produto (" +
                "id_produto INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "codigo_barras TEXT NOT NULL UNIQUE, " +
                "descricao TEXT NOT NULL, " +
                "id_endereco INTEGER UNIQUE, " +
                "FOREIGN KEY(id_endereco) REFERENCES Endereco(id_endereco))");

        // Tabela de itens dos pedidos
        db.execSQL("CREATE TABLE ItemPedido (" +
                "id_item INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_pedido INTEGER NOT NULL, " +
                "id_produto INTEGER NOT NULL, " +
                "quantidade_solicitada INTEGER NOT NULL, " +
                "quantidade_separada INTEGER NOT NULL DEFAULT 0, " +
                "quantidade_faltante INTEGER NOT NULL DEFAULT 0, " +
                "FOREIGN KEY(id_pedido) REFERENCES Pedido(id_pedido), " +
                "FOREIGN KEY(id_produto) REFERENCES Produto(id_produto))");

        // Cadastra os pedidos, produtos e itens iniciais
        inserirDadosIniciais(db);

        // Cria os 30 endereços e associa aos produtos
        inserirEnderecos(db);
    }

    private void criarTabelaEndereco(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE Endereco (" +
                "id_endereco INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "rua TEXT NOT NULL, " +
                "lado TEXT NOT NULL, " +
                "posicao INTEGER NOT NULL, " +
                "andar INTEGER NOT NULL, " +
                "UNIQUE(rua, lado, posicao, andar))");
    }

    private void inserirDadosIniciais(SQLiteDatabase db) {

        // 10 pedidos
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0248', 'pendente')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0249', 'pendente')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0250', 'pendente')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0251', 'em_separacao')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0252', 'pendente')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0253', 'pendente')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0254', 'concluido')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0255', 'pendente')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0256', 'em_separacao')");
        db.execSQL("INSERT INTO Pedido (codigo_pedido, status) VALUES ('0257', 'pendente')");

        // 30 produtos
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000012', 'Parafuso sextavado 8mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000013', 'Porca 8mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000014', 'Arruela 8mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000015', 'Parafuso sextavado 10mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000016', 'Porca 10mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000017', 'Arruela 10mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000018', 'Parafuso allen M6x20mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000019', 'Parafuso allen M8x25mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000020', 'Porca autotravante M8')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000021', 'Porca autotravante M10')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000022', 'Arruela de pressão 8mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000023', 'Arruela de pressão 10mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000024', 'Barra roscada 1/4 pol 1m')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000025', 'Barra roscada 3/8 pol 1m')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000026', 'Bucha de nylon 8mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000027', 'Bucha de nylon 10mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000028', 'Parafuso chipboard 4,5x40mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000029', 'Parafuso autobrocante 4,2x19mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000030', 'Rebite de alumínio 4x10mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000031', 'Rebite de alumínio 4x12mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000032', 'Abraçadeira de nylon 200mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000033', 'Abraçadeira de nylon 300mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000034', 'Abraçadeira metálica 19-32mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000035', 'Fita isolante 19mmx20m')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000036', 'Fita veda rosca 18mmx50m')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000037', 'Fita crepe 24mmx50m')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000038', 'Disco de corte 115mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000039', 'Disco de desbaste 115mm')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000040', 'Lubrificante desengripante 300ml')");
        db.execSQL("INSERT INTO Produto (codigo_barras, descricao) VALUES ('789100000041', 'Luva de proteção pigmentada')");

        // Itens dos pedidos
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (1, 1, 10)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (1, 2, 5)");

        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (2, 3, 20)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (2, 4, 15)");

        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (3, 5, 12)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (3, 6, 12)");

        // Pedido 0251: em separação, com quantidades parciais
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada, quantidade_separada) VALUES (4, 7, 8, 3)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada, quantidade_separada) VALUES (4, 8, 6, 2)");

        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (5, 9, 25)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (5, 11, 25)");

        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (6, 13, 4)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (6, 15, 30)");

        // Pedido 0254: concluído, com todas as unidades separadas
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada, quantidade_separada) VALUES (7, 17, 50, 50)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada, quantidade_separada) VALUES (7, 19, 40, 40)");

        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (8, 21, 100)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (8, 24, 3)");

        // Pedido 0256: em separação, com quantidades parciais
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada, quantidade_separada) VALUES (9, 25, 2, 1)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada, quantidade_separada) VALUES (9, 27, 5, 2)");

        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (10, 29, 2)");
        db.execSQL("INSERT INTO ItemPedido (id_pedido, id_produto, quantidade_solicitada) VALUES (10, 30, 4)");
    }

    private void inserirEnderecos(SQLiteDatabase db) {

        // Cada produto recebe um endereço exclusivo.
        // São 10 posições, alternando entre os lados ímpar e par.
        // Cada posição possui 3 andares.

        for (int produtoId = 1; produtoId <= 30; produtoId++) {

            int posicao = ((produtoId - 1) / 3) + 1;
            int andar = ((produtoId - 1) % 3) + 1;

            String lado = (posicao % 2 == 1) ? "impar" : "par";

            db.execSQL(
                    "INSERT INTO Endereco (rua, lado, posicao, andar) VALUES (?, ?, ?, ?)",
                    new Object[]{"01", lado, posicao, andar}
            );

            db.execSQL(
                    "UPDATE Produto SET id_endereco = (" +
                            "SELECT id_endereco FROM Endereco " +
                            "WHERE rua = '01' AND lado = ? AND posicao = ? AND andar = ?) " +
                            "WHERE id_produto = ?",
                    new Object[]{lado, posicao, andar, produtoId}
            );
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int versaoAntiga, int versaoNova) {

        if (versaoAntiga < 2) {

            // Cria a nova tabela de endereços
            criarTabelaEndereco(db);

            // Acrescenta o endereço aos produtos já cadastrados
            db.execSQL("ALTER TABLE Produto ADD COLUMN id_endereco INTEGER REFERENCES Endereco(id_endereco)");

            // Impede que dois produtos usem o mesmo endereço
            db.execSQL("CREATE UNIQUE INDEX idx_produto_endereco ON Produto(id_endereco)");

            // Acrescenta a quantidade faltante aos itens já cadastrados
            // Os registros antigos começam com quantidade faltante igual a zero
            db.execSQL("ALTER TABLE ItemPedido ADD COLUMN quantidade_faltante INTEGER NOT NULL DEFAULT 0");

            // Cria e associa os 30 endereços aos produtos existentes
            inserirEnderecos(db);
        }
    }
}