package com.sgo.operacional.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.sgo.operacional.database.BancoDados;
import com.sgo.operacional.model.ItemPedido;
import com.sgo.operacional.model.Pedido;
import com.sgo.operacional.model.Produto;

import java.util.ArrayList;
import java.util.List;

public class PedidoRepository {

    private final BancoDados bancoDados;

    public PedidoRepository(BancoDados bancoDados) {
        this.bancoDados = bancoDados;
    }

    public List<Pedido> listarPedidos() {

        List<Pedido> pedidos = new ArrayList<>();

        SQLiteDatabase db = bancoDados.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM Pedido ORDER BY id_pedido",
                null
        );

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id_pedido")
                );

                String codigo = cursor.getString(
                        cursor.getColumnIndexOrThrow("codigo_pedido")
                );

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                );

                Pedido pedido = new Pedido(id, codigo);

                pedido.restaurarStatus(status);
                pedido.adicionarItens(carregarItens(db, id));

                pedidos.add(pedido);
            }
        } finally {
            cursor.close();
        }

        return pedidos;
    }

    public Pedido buscarPorId(int idPedido) {

        SQLiteDatabase db = bancoDados.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM Pedido WHERE id_pedido = ?",
                new String[]{String.valueOf(idPedido)}
        );

        Pedido pedido = null;

        try {
            if (cursor.moveToFirst()) {

                String codigo = cursor.getString(
                        cursor.getColumnIndexOrThrow("codigo_pedido")
                );

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                );

                pedido = new Pedido(idPedido, codigo);

                pedido.restaurarStatus(status);
                pedido.adicionarItens(carregarItens(db, idPedido));
            }
        } finally {
            cursor.close();
        }

        return pedido;
    }

    private List<ItemPedido> carregarItens(SQLiteDatabase db, int idPedido) {

        List<ItemPedido> itens = new ArrayList<>();

        String sql =
                "SELECT " +
                        "i.id_item, " +
                        "i.quantidade_solicitada, " +
                        "i.quantidade_separada, " +
                        "i.quantidade_faltante, " +
                        "p.id_produto, " +
                        "p.codigo_barras, " +
                        "p.descricao, " +
                        "e.rua, " +
                        "e.lado, " +
                        "e.posicao, " +
                        "e.andar " +
                        "FROM ItemPedido i " +
                        "INNER JOIN Produto p ON i.id_produto = p.id_produto " +
                        "LEFT JOIN Endereco e ON p.id_endereco = e.id_endereco " +
                        "WHERE i.id_pedido = ?";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{String.valueOf(idPedido)}
        );

        try {
            while (cursor.moveToNext()) {

                Produto produto = new Produto(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id_produto")),
                        cursor.getString(cursor.getColumnIndexOrThrow("codigo_barras")),
                        cursor.getString(cursor.getColumnIndexOrThrow("descricao")),
                        cursor.getString(cursor.getColumnIndexOrThrow("rua")),
                        cursor.getString(cursor.getColumnIndexOrThrow("lado")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("posicao")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("andar"))
                );

                ItemPedido item = new ItemPedido(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id_item")),
                        produto,
                        cursor.getInt(cursor.getColumnIndexOrThrow("quantidade_solicitada"))
                );

                item.restaurarQuantidades(
                        cursor.getInt(cursor.getColumnIndexOrThrow("quantidade_separada")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("quantidade_faltante"))
                );

                itens.add(item);
            }
        } finally {
            cursor.close();
        }

        return itens;
    }

    public boolean atualizarQuantidades(
            int idItem,
            int quantidadeSeparada,
            int quantidadeFaltante) {

        if (quantidadeSeparada < 0 || quantidadeFaltante < 0) {
            return false;
        }

        SQLiteDatabase db = bancoDados.getWritableDatabase();

        ContentValues valores = new ContentValues();

        valores.put("quantidade_separada", quantidadeSeparada);
        valores.put("quantidade_faltante", quantidadeFaltante);

        int linhasAtualizadas = db.update(
                "ItemPedido",
                valores,
                "id_item = ? AND quantidade_solicitada >= ? + ?",
                new String[]{
                        String.valueOf(idItem),
                        String.valueOf(quantidadeSeparada),
                        String.valueOf(quantidadeFaltante)
                }
        );

        return linhasAtualizadas > 0;
    }

    public void atualizarQuantidade(int idItem, int quantidade) {

        SQLiteDatabase db = bancoDados.getWritableDatabase();

        ContentValues valores = new ContentValues();

        valores.put("quantidade_separada", quantidade);

        db.update(
                "ItemPedido",
                valores,
                "id_item = ? AND quantidade_solicitada >= ? + quantidade_faltante",
                new String[]{
                        String.valueOf(idItem),
                        String.valueOf(quantidade)
                }
        );
    }

    public void atualizarStatus(int idPedido, String status) {

        SQLiteDatabase db = bancoDados.getWritableDatabase();

        ContentValues valores = new ContentValues();

        valores.put("status", status);

        db.update(
                "Pedido",
                valores,
                "id_pedido = ?",
                new String[]{String.valueOf(idPedido)}
        );
    }
}