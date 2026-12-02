package com.sgo.operacional.repository;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.sgo.operacional.database.BancoDados;
import com.sgo.operacional.model.Produto;

public class ProdutoRepository {

    private final BancoDados bancoDados;

    public ProdutoRepository(BancoDados bancoDados) {
        this.bancoDados = bancoDados;
    }

    public Produto buscarPorCodigoBarras(String codigo) {

        SQLiteDatabase db = bancoDados.getReadableDatabase();

        String sql =
                "SELECT " +
                        "p.id_produto, " +
                        "p.codigo_barras, " +
                        "p.descricao, " +
                        "e.rua, " +
                        "e.lado, " +
                        "e.posicao, " +
                        "e.andar " +
                        "FROM Produto p " +
                        "LEFT JOIN Endereco e ON p.id_endereco = e.id_endereco " +
                        "WHERE p.codigo_barras = ?";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{codigo.trim()}
        );

        Produto produto = null;

        try {
            if (cursor.moveToFirst()) {

                produto = new Produto(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id_produto")),
                        cursor.getString(cursor.getColumnIndexOrThrow("codigo_barras")),
                        cursor.getString(cursor.getColumnIndexOrThrow("descricao")),
                        cursor.getString(cursor.getColumnIndexOrThrow("rua")),
                        cursor.getString(cursor.getColumnIndexOrThrow("lado")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("posicao")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("andar"))
                );
            }
        } finally {
            cursor.close();
        }

        return produto;
    }
}