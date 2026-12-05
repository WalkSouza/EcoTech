
package com.ecotech.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ecotech.app.models.Equipamento;
import com.ecotech.app.models.Fotografia;

import java.util.ArrayList;

public class EquipamentoDAO extends SQLiteOpenHelper {

    private static final String BANCO = "ecotech.db";
    private static final int VERSAO = 2;
    private static final String TABELA = "equipamentos";
    private static final String TABELA_FOTOGRAFIAS = "fotografias";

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
        criarTabelaFotografias(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        if (oldVersion < 2) {
            criarTabelaFotografias(db);
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    private void criarTabelaFotografias(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABELA_FOTOGRAFIAS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "equipamento_id INTEGER, "
                + "caminho TEXT NOT NULL, "
                + "data_captura TEXT NOT NULL, "
                + "FOREIGN KEY(equipamento_id) REFERENCES " + TABELA
                + "(id) ON DELETE SET NULL)");
    }

    public long salvarFotografia(Long equipamentoId, String caminho,
                                 String dataCaptura) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        if (equipamentoId == null) {
            valores.putNull("equipamento_id");
        } else {
            valores.put("equipamento_id", equipamentoId);
        }
        valores.put("caminho", caminho);
        valores.put("data_captura", dataCaptura);
        return db.insert(TABELA_FOTOGRAFIAS, null, valores);
    }

    public ArrayList<Fotografia> listarFotografias() {
        ArrayList<Fotografia> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT f.id, f.equipamento_id, f.caminho, "
                        + "f.data_captura, e.nome AS nome_equipamento "
                        + "FROM " + TABELA_FOTOGRAFIAS + " f "
                        + "LEFT JOIN " + TABELA + " e "
                        + "ON e.id = f.equipamento_id "
                        + "ORDER BY f.id DESC",
                null
        );
        try {
            while (cursor.moveToNext()) {
                int colunaEquipamento = cursor.getColumnIndexOrThrow(
                        "equipamento_id");
                Long equipamentoId = cursor.isNull(colunaEquipamento)
                        ? null
                        : cursor.getLong(colunaEquipamento);
                lista.add(new Fotografia(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        equipamentoId,
                        cursor.getString(cursor.getColumnIndexOrThrow("caminho")),
                        cursor.getString(cursor.getColumnIndexOrThrow("data_captura")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nome_equipamento"))
                ));
            }
        } finally {
            cursor.close();
        }
        return lista;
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
