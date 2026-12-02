
package com.ecotech.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ecotech.app.models.Equipamento;

import java.util.ArrayList;

public class EquipamentoDAO extends SQLiteOpenHelper {

    private static final String BANCO = "ecotech.db";
    private static final int VERSAO = 1;
    private static final String TABELA = "equipamentos";

    public EquipamentoDAO(Context context) {
        super(context, BANCO, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABELA + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nome TEXT NOT NULL, " +
                "categoria TEXT NOT NULL, " +
                "descricao TEXT, " +
                "quantidade INTEGER NOT NULL, " +
                "estado TEXT, " +
                "dataCadastro TEXT)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        // Preserva os dados existentes durante atualizações.
    }

    // CADASTRAR
    public long salvarEquipamento(Equipamento equipamento) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("nome", equipamento.getNome());
        valores.put("categoria", equipamento.getCategoria());
        valores.put("descricao", equipamento.getDescricao());
        valores.put("quantidade", equipamento.getQuantidade());
        valores.put("estado", equipamento.getEstado());
        valores.put("dataCadastro", equipamento.getDataCadastro());

        return db.insert(TABELA, null, valores);
    }

    // LISTAR
    public ArrayList<Equipamento> listarEquipamentos() {
        ArrayList<Equipamento> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABELA + " ORDER BY id DESC",
                null
        );

        try {
            while (cursor.moveToNext()) {
                Equipamento equipamento = new Equipamento();

                equipamento.setId(cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));
                equipamento.setNome(cursor.getString(
                        cursor.getColumnIndexOrThrow("nome")));
                equipamento.setCategoria(cursor.getString(
                        cursor.getColumnIndexOrThrow("categoria")));
                equipamento.setDescricao(cursor.getString(
                        cursor.getColumnIndexOrThrow("descricao")));
                equipamento.setQuantidade(cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantidade")));
                equipamento.setEstado(cursor.getString(
                        cursor.getColumnIndexOrThrow("estado")));
                equipamento.setDataCadastro(cursor.getString(
                        cursor.getColumnIndexOrThrow("dataCadastro")));

                lista.add(equipamento);
            }
        } finally {
            cursor.close();
        }

        return lista;
    }

    // ATUALIZAR
    public int alterarEquipamento(Equipamento equipamento) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("nome", equipamento.getNome());
        valores.put("categoria", equipamento.getCategoria());
        valores.put("descricao", equipamento.getDescricao());
        valores.put("quantidade", equipamento.getQuantidade());
        valores.put("estado", equipamento.getEstado());
        valores.put("dataCadastro", equipamento.getDataCadastro());

        return db.update(
                TABELA,
                valores,
                "id = ?",
                new String[]{String.valueOf(equipamento.getId())}
        );
    }

    // EXCLUIR
    public int deletarEquipamento(long id) {
        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABELA,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }
}
