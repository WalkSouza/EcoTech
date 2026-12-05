
package com.ecotech.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ecotech.app.models.Equipamento;
import com.ecotech.app.models.Destinacao;
import com.ecotech.app.models.Fotografia;
import com.ecotech.app.models.GravacaoAudio;
import com.ecotech.app.models.LocalizacaoEquipamento;

import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EquipamentoDAO extends SQLiteOpenHelper {

    private static final String BANCO = "ecotech.db";
    private static final int VERSAO = 4;
    private static final String TABELA = "equipamentos";
    private static final String TABELA_FOTOGRAFIAS = "fotografias";
    private static final String TABELA_DESTINACOES = "destinacoes";
    private static final String TABELA_LOCALIZACOES = "localizacoes_equipamento";
    private static final String TABELA_GRAVACOES = "gravacoes_audio";
    public static final String MARCADOR_DEMONSTRACAO = "[DEMO ECOTECH:";
    private static final String PREFS_DEMONSTRACAO = "dados_demo_ecotech";
    private static final String CHAVE_DEMONSTRACAO_INSERIDA = "seed_v1_concluido";

    public static final String SITUACAO_AGUARDANDO_AVALIACAO = "Aguardando avaliação";
    public static final String SITUACAO_EM_AVALIACAO = "Em avaliação";
    public static final String SITUACAO_AGUARDANDO_DESTINACAO = "Aguardando destinação";
    public static final String SITUACAO_DESTINADO = "Destinado";

    public static final String DESTINACAO_REUTILIZACAO = "Reutilização";
    public static final String DESTINACAO_REPARO = "Reparo";
    public static final String DESTINACAO_RECICLAGEM = "Reciclagem";
    public static final String DESTINACAO_DESCARTE_ADEQUADO = "Descarte adequado";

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
                "situacao TEXT NOT NULL DEFAULT 'Aguardando avaliação' "
                        + "CHECK(situacao IN ('Aguardando avaliação', 'Em avaliação', "
                        + "'Aguardando destinação', 'Destinado')), " +
                "dataCadastro TEXT)";
        db.execSQL(sql);
        criarTabelaFotografias(db);
        criarTabelaDestinacoes(db);
        criarTabelasAssociacoes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        if (oldVersion < 2) {
            criarTabelaFotografias(db);
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABELA
                    + " ADD COLUMN situacao TEXT NOT NULL DEFAULT 'Aguardando avaliação' "
                    + "CHECK(situacao IN ('Aguardando avaliação', 'Em avaliação', "
                    + "'Aguardando destinação', 'Destinado'))");
            criarTabelaDestinacoes(db);
        }
        if (oldVersion < 4) {
            criarTabelasAssociacoes(db);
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

    private void criarTabelaDestinacoes(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABELA_DESTINACOES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "equipamento_id INTEGER NOT NULL, "
                + "tipo_destinacao TEXT NOT NULL CHECK(tipo_destinacao IN "
                + "('Reutilização', 'Reparo', 'Reciclagem', 'Descarte adequado')), "
                + "observacoes TEXT, "
                + "data_registro TEXT NOT NULL, "
                + "FOREIGN KEY(equipamento_id) REFERENCES " + TABELA + "(id))");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_destinacoes_equipamento "
                + "ON " + TABELA_DESTINACOES + " (equipamento_id)");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS trg_equipamento_destinado_insert "
                + "BEFORE INSERT ON " + TABELA + " WHEN NEW.situacao = 'Destinado' "
                + "AND NOT EXISTS (SELECT 1 FROM " + TABELA_DESTINACOES
                + " WHERE equipamento_id = NEW.id) BEGIN SELECT RAISE(ABORT, "
                + "'Destinacao obrigatoria'); END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS trg_equipamento_destinado_update "
                + "BEFORE UPDATE OF situacao ON " + TABELA
                + " WHEN NEW.situacao = 'Destinado' AND NOT EXISTS (SELECT 1 FROM "
                + TABELA_DESTINACOES + " WHERE equipamento_id = NEW.id) "
                + "BEGIN SELECT RAISE(ABORT, 'Destinacao obrigatoria'); END");
    }

    private void criarTabelasAssociacoes(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABELA_LOCALIZACOES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "equipamento_id INTEGER, "
                + "latitude REAL NOT NULL CHECK(latitude BETWEEN -90 AND 90), "
                + "longitude REAL NOT NULL CHECK(longitude BETWEEN -180 AND 180), "
                + "precisao REAL NOT NULL, "
                + "data_registro TEXT NOT NULL, "
                + "FOREIGN KEY(equipamento_id) REFERENCES " + TABELA
                + "(id) ON DELETE SET NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_localizacoes_equipamento "
                + "ON " + TABELA_LOCALIZACOES + " (equipamento_id)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABELA_GRAVACOES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "equipamento_id INTEGER, "
                + "caminho TEXT NOT NULL, "
                + "data_registro TEXT NOT NULL, "
                + "FOREIGN KEY(equipamento_id) REFERENCES " + TABELA
                + "(id) ON DELETE SET NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_gravacoes_equipamento "
                + "ON " + TABELA_GRAVACOES + " (equipamento_id)");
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

    public ArrayList<Fotografia> listarFotografiasDoEquipamento(long equipamentoId) {
        ArrayList<Fotografia> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT f.id, f.equipamento_id, f.caminho, f.data_captura, "
                        + "e.nome AS nome_equipamento FROM " + TABELA_FOTOGRAFIAS
                        + " f LEFT JOIN " + TABELA + " e ON e.id = f.equipamento_id "
                        + "WHERE f.equipamento_id = ? ORDER BY f.id DESC",
                new String[]{String.valueOf(equipamentoId)});
        try {
            while (cursor.moveToNext()) {
                lista.add(new Fotografia(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("equipamento_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("caminho")),
                        cursor.getString(cursor.getColumnIndexOrThrow("data_captura")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nome_equipamento"))));
            }
        } finally {
            cursor.close();
        }
        return lista;
    }

    public int deletarFotografia(long fotografiaId) {
        return getWritableDatabase().delete(TABELA_FOTOGRAFIAS,
                "id = ?", new String[]{String.valueOf(fotografiaId)});
    }

    public Equipamento buscarEquipamento(long equipamentoId) {
        for (Equipamento equipamento : listarEquipamentos()) {
            if (equipamento.getId() != null
                    && equipamento.getId().longValue() == equipamentoId) {
                return equipamento;
            }
        }
        return null;
    }

    public long salvarLocalizacao(Long equipamentoId, double latitude,
                                  double longitude, float precisao,
                                  String dataRegistro) {
        ContentValues valores = new ContentValues();
        if (equipamentoId == null) valores.putNull("equipamento_id");
        else valores.put("equipamento_id", equipamentoId);
        valores.put("latitude", latitude);
        valores.put("longitude", longitude);
        valores.put("precisao", precisao);
        valores.put("data_registro", dataRegistro);
        return getWritableDatabase().insert(TABELA_LOCALIZACOES, null, valores);
    }

    public ArrayList<LocalizacaoEquipamento> listarLocalizacoes(Long equipamentoId) {
        ArrayList<LocalizacaoEquipamento> lista = new ArrayList<>();
        String selecao = equipamentoId == null ? "equipamento_id IS NULL" : "equipamento_id = ?";
        String[] argumentos = equipamentoId == null ? null : new String[]{String.valueOf(equipamentoId)};
        Cursor cursor = getReadableDatabase().query(TABELA_LOCALIZACOES,
                new String[]{"id", "equipamento_id", "latitude", "longitude",
                        "precisao", "data_registro"},
                selecao, argumentos,
                null, null, "id DESC");
        try {
            while (cursor.moveToNext()) {
                int colunaEquipamento = cursor.getColumnIndexOrThrow("equipamento_id");
                lista.add(new LocalizacaoEquipamento(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.isNull(colunaEquipamento) ? null : cursor.getLong(colunaEquipamento),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")),
                        cursor.getFloat(cursor.getColumnIndexOrThrow("precisao")),
                        cursor.getString(cursor.getColumnIndexOrThrow("data_registro"))));
            }
        } finally {
            cursor.close();
        }
        return lista;
    }

    public ArrayList<GravacaoAudio> listarTodasGravacoes() {
        ArrayList<GravacaoAudio> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT a.id, a.equipamento_id, a.caminho, a.data_registro, e.nome AS nome_equipamento "
                        + "FROM " + TABELA_GRAVACOES + " a LEFT JOIN " + TABELA
                        + " e ON e.id = a.equipamento_id ORDER BY a.id DESC", null);
        try {
            while (cursor.moveToNext()) {
                int colunaEquipamento = cursor.getColumnIndexOrThrow("equipamento_id");
                lista.add(new GravacaoAudio(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.isNull(colunaEquipamento) ? null : cursor.getLong(colunaEquipamento),
                        cursor.getString(cursor.getColumnIndexOrThrow("caminho")),
                        cursor.getString(cursor.getColumnIndexOrThrow("data_registro")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nome_equipamento"))));
            }
        } finally {
            cursor.close();
        }
        return lista;
    }

    public long salvarGravacao(Long equipamentoId, String caminho,
                               String dataRegistro) {
        ContentValues valores = new ContentValues();
        if (equipamentoId == null) {
            valores.putNull("equipamento_id");
        } else {
            valores.put("equipamento_id", equipamentoId);
        }
        valores.put("caminho", caminho);
        valores.put("data_registro", dataRegistro);
        return getWritableDatabase().insert(TABELA_GRAVACOES, null, valores);
    }

    public ArrayList<GravacaoAudio> listarGravacoesDoEquipamento(long equipamentoId) {
        return consultarGravacoes("equipamento_id = ?",
                new String[]{String.valueOf(equipamentoId)});
    }

    public ArrayList<GravacaoAudio> listarGravacoesSemEquipamento() {
        return consultarGravacoes("equipamento_id IS NULL", null);
    }

    private ArrayList<GravacaoAudio> consultarGravacoes(String selecao,
                                                         String[] argumentos) {
        ArrayList<GravacaoAudio> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(TABELA_GRAVACOES,
                new String[]{"id", "equipamento_id", "caminho", "data_registro"},
                selecao, argumentos, null, null, "id DESC");
        try {
            while (cursor.moveToNext()) {
                int colunaEquipamento = cursor.getColumnIndexOrThrow("equipamento_id");
                Long equipamentoId = cursor.isNull(colunaEquipamento)
                        ? null : cursor.getLong(colunaEquipamento);
                lista.add(new GravacaoAudio(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        equipamentoId,
                        cursor.getString(cursor.getColumnIndexOrThrow("caminho")),
                        cursor.getString(cursor.getColumnIndexOrThrow("data_registro"))));
            }
        } finally {
            cursor.close();
        }
        return lista;
    }

    public int deletarGravacao(long gravacaoId) {
        return getWritableDatabase().delete(TABELA_GRAVACOES,
                "id = ?", new String[]{String.valueOf(gravacaoId)});
    }

    /** Insere uma vez os registros ilustrativos, preservando todos os dados já existentes. */
    public int inserirEquipamentosDemonstracao(Context context) {
        SharedPreferences preferencias = context.getSharedPreferences(
                PREFS_DEMONSTRACAO, Context.MODE_PRIVATE);
        if (preferencias.getBoolean(CHAVE_DEMONSTRACAO_INSERIDA, false)) return 0;

        String[][] exemplos = {
                {"NOTEBOOK_DELL", "Notebook Dell", "Informática", "Bom", "Computador portátil para tarefas administrativas."},
                {"MONITOR_LG", "Monitor LG", "Informática", "Regular", "Monitor de mesa com sinais moderados de uso."},
                {"IMPRESSORA_HP", "Impressora HP", "Informática", "Bom", "Impressora para documentos e materiais de apoio."},
                {"TECLADO_USB", "Teclado USB", "Acessórios e periféricos", "Bom", "Teclado externo com conexão USB."},
                {"MOUSE_SEM_FIO", "Mouse sem fio", "Acessórios e periféricos", "Bom", "Mouse sem fio com receptor USB."},
                {"SMARTPHONE_SAMSUNG", "Smartphone Samsung", "Telefonia", "Danificado", "Telefone celular com danos que exigem avaliação."},
                {"TABLET_LENOVO", "Tablet Lenovo", "Telefonia", "Regular", "Tablet usado para leitura e navegação."},
                {"TELEVISOR_LED", "Televisor LED", "Áudio e vídeo", "Bom", "Televisor LED para reprodução de conteúdo audiovisual."},
                {"LIQUIDIFICADOR", "Liquidificador", "Eletrodomésticos", "Regular", "Pequeno eletrodoméstico com desgaste de uso."},
                {"MICRO_ONDAS", "Micro-ondas", "Eletrodomésticos", "Inoperante", "Forno micro-ondas sem funcionamento para avaliação."}
        };

        SQLiteDatabase db = getWritableDatabase();
        int inseridos = 0;
        String dataInsercao = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                Locale.getDefault()).format(new Date());
        db.beginTransaction();
        try {
            for (String[] exemplo : exemplos) {
                Cursor existente = db.query(TABELA, new String[]{"id"},
                        "nome = ? COLLATE NOCASE", new String[]{exemplo[1]},
                        null, null, null, "1");
                boolean jaExiste;
                try {
                    jaExiste = existente.moveToFirst();
                } finally {
                    existente.close();
                }
                if (jaExiste) continue;

                ContentValues valores = new ContentValues();
                valores.put("nome", exemplo[1]);
                valores.put("categoria", exemplo[2]);
                valores.put("descricao", MARCADOR_DEMONSTRACAO + exemplo[0] + "] " + exemplo[4]);
                valores.put("quantidade", 1);
                valores.put("estado", exemplo[3]);
                valores.put("situacao", SITUACAO_AGUARDANDO_AVALIACAO);
                valores.put("dataCadastro", dataInsercao);
                if (db.insertOrThrow(TABELA, null, valores) > 0) inseridos++;
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        preferencias.edit().putBoolean(CHAVE_DEMONSTRACAO_INSERIDA, true).commit();
        return inseridos;
    }

    public static boolean ehEquipamentoDemonstracao(Equipamento equipamento) {
        return equipamento != null && equipamento.getDescricao() != null
                && equipamento.getDescricao().startsWith(MARCADOR_DEMONSTRACAO);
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
        valores.put("situacao", SITUACAO_AGUARDANDO_AVALIACAO);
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
                equipamento.setSituacao(cursor.getString(
                        cursor.getColumnIndexOrThrow("situacao")));
                equipamento.setDataCadastro(cursor.getString(
                        cursor.getColumnIndexOrThrow("dataCadastro")));

                lista.add(equipamento);
            }
        } finally {
            cursor.close();
        }

        return lista;
    }

    public int contarEquipamentos() {
        return (int) DatabaseUtils.longForQuery(
                getReadableDatabase(),
                "SELECT COUNT(*) FROM " + TABELA,
                null);
    }

    public int contarEquipamentosPorSituacao(String situacao) {
        return (int) DatabaseUtils.longForQuery(
                getReadableDatabase(),
                "SELECT COUNT(*) FROM " + TABELA + " WHERE situacao = ?",
                new String[]{situacao});
    }

    public ArrayList<String> listarAtividadesRecentes(int limite) {
        ArrayList<String> atividades = new ArrayList<>();
        String sql = "SELECT evento, data_registro FROM ("
                + "SELECT 'Equipamento cadastrado: ' || nome AS evento, "
                + "dataCadastro AS data_registro, "
                + "strftime('%Y-%m-%d %H:%M', substr(dataCadastro, 7, 4) || '-' "
                + "|| substr(dataCadastro, 4, 2) || '-' || substr(dataCadastro, 1, 2) "
                + "|| ' ' || substr(dataCadastro, 12, 5)) AS ordem "
                + "FROM " + TABELA + " WHERE dataCadastro IS NOT NULL "
                + "UNION ALL "
                + "SELECT 'Destinação: ' || e.nome || ' · ' || d.tipo_destinacao AS evento, "
                + "d.data_registro AS data_registro, "
                + "strftime('%Y-%m-%d %H:%M', substr(d.data_registro, 7, 4) || '-' "
                + "|| substr(d.data_registro, 4, 2) || '-' || substr(d.data_registro, 1, 2) "
                + "|| ' ' || substr(d.data_registro, 12, 5)) AS ordem "
                + "FROM " + TABELA_DESTINACOES + " d INNER JOIN " + TABELA
                + " e ON e.id = d.equipamento_id) "
                + "ORDER BY ordem DESC LIMIT ?";
        Cursor cursor = getReadableDatabase().rawQuery(
                sql, new String[]{String.valueOf(Math.max(0, limite))});
        try {
            while (cursor.moveToNext()) {
                atividades.add(cursor.getString(0) + " · " + cursor.getString(1));
            }
        } finally {
            cursor.close();
        }
        return atividades;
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

        Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABELA_DESTINACOES
                + " WHERE equipamento_id = ? LIMIT 1",
                new String[]{String.valueOf(id)});
        try {
            if (cursor.moveToFirst()) {
                return 0;
            }
        } finally {
            cursor.close();
        }

        return db.delete(
                TABELA,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    /** Avança a situação sem permitir pular etapas nem marcar como destinado. */
    public boolean avancarSituacao(long equipamentoId, String novaSituacao) {
        if (!SITUACAO_EM_AVALIACAO.equals(novaSituacao)
                && !SITUACAO_AGUARDANDO_DESTINACAO.equals(novaSituacao)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();
        String situacaoAnterior = SITUACAO_AGUARDANDO_AVALIACAO;
        if (SITUACAO_AGUARDANDO_DESTINACAO.equals(novaSituacao)) {
            situacaoAnterior = SITUACAO_EM_AVALIACAO;
        }

        ContentValues valores = new ContentValues();
        valores.put("situacao", novaSituacao);
        return db.update(TABELA, valores,
                "id = ? AND situacao = ?",
                new String[]{String.valueOf(equipamentoId), situacaoAnterior}) == 1;
    }

    /** Registra um evento de destinação e atualiza a situação na mesma transação. */
    public long registrarDestinacao(long equipamentoId, String tipo,
                                    String observacoes, String dataRegistro) {
        if (!tipoDestinacaoValido(tipo) || dataRegistro == null
                || dataRegistro.trim().isEmpty()) {
            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();
        long idDestinacao = -1;
        db.beginTransaction();
        try {
            Cursor cursor = db.query(TABELA, new String[]{"situacao"},
                    "id = ?", new String[]{String.valueOf(equipamentoId)},
                    null, null, null);
            try {
                if (!cursor.moveToFirst() || !SITUACAO_AGUARDANDO_DESTINACAO.equals(
                        cursor.getString(cursor.getColumnIndexOrThrow("situacao")))) {
                    return -1;
                }
            } finally {
                cursor.close();
            }

            ContentValues valores = new ContentValues();
            valores.put("equipamento_id", equipamentoId);
            valores.put("tipo_destinacao", tipo);
            valores.put("observacoes", observacoes);
            valores.put("data_registro", dataRegistro);
            idDestinacao = db.insertOrThrow(TABELA_DESTINACOES, null, valores);

            ContentValues situacao = new ContentValues();
            situacao.put("situacao", SITUACAO_DESTINADO);
            if (db.update(TABELA, situacao,
                    "id = ? AND situacao = ?",
                    new String[]{String.valueOf(equipamentoId),
                            SITUACAO_AGUARDANDO_DESTINACAO}) != 1) {
                idDestinacao = -1;
                return -1;
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return idDestinacao;
    }

    public ArrayList<Destinacao> listarDestinacoes(long equipamentoId) {
        ArrayList<Destinacao> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(TABELA_DESTINACOES,
                new String[]{"id", "equipamento_id", "tipo_destinacao",
                        "observacoes", "data_registro"},
                "equipamento_id = ?", new String[]{String.valueOf(equipamentoId)},
                null, null, "id DESC");
        try {
            while (cursor.moveToNext()) {
                lista.add(new Destinacao(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("equipamento_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("tipo_destinacao")),
                        cursor.getString(cursor.getColumnIndexOrThrow("observacoes")),
                        cursor.getString(cursor.getColumnIndexOrThrow("data_registro"))));
            }
        } finally {
            cursor.close();
        }
        return lista;
    }

    private boolean tipoDestinacaoValido(String tipo) {
        return DESTINACAO_REUTILIZACAO.equals(tipo)
                || DESTINACAO_REPARO.equals(tipo)
                || DESTINACAO_RECICLAGEM.equals(tipo)
                || DESTINACAO_DESCARTE_ADEQUADO.equals(tipo);
    }
}
