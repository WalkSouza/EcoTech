package com.ecotech.app.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.ecotech.app.R;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.GravacaoAudio;
import com.ecotech.app.models.Equipamento;
import com.ecotech.app.navigation.InternalHeader;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Date;
import java.util.Locale;
import java.util.Set;

public class MicrofoneActivity extends AppCompatActivity {

    private static final int PEDIDO_PERMISSAO_AUDIO = 43;

    private TextView txtStatus;
    private Button btnIniciar;
    private Button btnParar;
    private Button btnReproduzir;
    private Button btnPararReproducao;
    private TextView txtContexto;
    private MaterialAutoCompleteTextView autoEquipamento;
    private TextView txtListaVazia;
    private LinearLayout containerGravacoes;
    private EquipamentoDAO equipamentoDAO;
    private ArrayList<Equipamento> equipamentos = new ArrayList<>();
    private Long equipamentoAssociadoId;
    private MediaRecorder gravador;
    private MediaPlayer reprodutor;
    private File arquivoPendente;
    private File ultimaGravacao;
    private boolean gravando;
    private String dataInicioGravacao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_microfone);
        InternalHeader.configurar(this, "Áudio e observações");

        txtStatus = findViewById(R.id.txtStatusMicrofone);
        btnIniciar = findViewById(R.id.btnIniciarGravacao);
        btnParar = findViewById(R.id.btnPararGravacao);
        btnReproduzir = findViewById(R.id.btnReproduzirGravacao);
        btnPararReproducao = findViewById(R.id.btnPararReproducao);
        txtContexto = findViewById(R.id.txtContextoAudio);
        autoEquipamento = findViewById(R.id.autoEquipamentoAudio);
        txtListaVazia = findViewById(R.id.txtListaAudiosVazia);
        containerGravacoes = findViewById(R.id.containerGravacoes);

        equipamentoDAO = new EquipamentoDAO(this);
        configurarEquipamentos();
        long idIntent = getIntent().getLongExtra("equipamento_id", -1L);
        if (idIntent > 0) {
            Equipamento equipamento = equipamentoDAO.buscarEquipamento(idIntent);
            if (equipamento != null) {
                equipamentoAssociadoId = idIntent;
                equipamentoAssociadoId = idIntent;
                selecionarEquipamento(idIntent);
            }
        }

        procurarGravacaoAnterior();
        carregarListaGravacoes();
        btnIniciar.setOnClickListener(view -> verificarPermissao());
        btnParar.setOnClickListener(view -> pararGravacao(true));
        btnReproduzir.setOnClickListener(view -> reproduzirGravacao());
        btnPararReproducao.setOnClickListener(view -> pararReproducao());
    }

    private void configurarEquipamentos() {
        equipamentos = equipamentoDAO.listarEquipamentos();
        ArrayList<String> opcoes = new ArrayList<>();
        opcoes.add("Sem equipamento associado");
        for (Equipamento equipamento : equipamentos) {
            opcoes.add(equipamento.getNome() + " · " + equipamento.getCategoria());
        }
        autoEquipamento.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, opcoes));
        autoEquipamento.setText(opcoes.get(0), false);
        autoEquipamento.setOnClickListener(view -> autoEquipamento.showDropDown());
        autoEquipamento.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                equipamentoAssociadoId = null;
                txtContexto.setText("As próximas gravações ficarão sem vínculo com equipamento.");
                txtContexto.setVisibility(View.VISIBLE);
            } else {
                selecionarEquipamento(equipamentos.get(position - 1).getId());
            }
            procurarGravacaoAnterior();
        });
    }

    private void selecionarEquipamento(Long id) {
        equipamentoAssociadoId = id;
        if (id == null) return;
        for (int i = 0; i < equipamentos.size(); i++) {
            Equipamento equipamento = equipamentos.get(i);
            if (id.equals(equipamento.getId())) {
                autoEquipamento.setText(equipamento.getNome() + " · "
                        + equipamento.getCategoria(), false);
                txtContexto.setText("Próxima gravação vinculada a: " + equipamento.getNome());
                txtContexto.setVisibility(View.VISIBLE);
                return;
            }
        }
    }

    private void procurarGravacaoAnterior() {
        if (equipamentoAssociadoId != null) {
            ultimaGravacao = null;
            for (GravacaoAudio gravacao : equipamentoDAO
                    .listarGravacoesDoEquipamento(equipamentoAssociadoId)) {
                File arquivoAssociado = new File(gravacao.getCaminho());
                if (arquivoAssociado.isFile()) {
                    ultimaGravacao = arquivoAssociado;
                    break;
                }
            }
            btnReproduzir.setEnabled(ultimaGravacao != null);
            txtStatus.setText(ultimaGravacao == null
                    ? "Nenhuma gravação vinculada a este equipamento."
                    : "Gravação disponível: " + ultimaGravacao.getName());
            return;
        }
        for (GravacaoAudio gravacao : equipamentoDAO.listarGravacoesSemEquipamento()) {
            File arquivo = new File(gravacao.getCaminho());
            if (arquivo.isFile()) {
                ultimaGravacao = arquivo;
                btnReproduzir.setEnabled(true);
                txtStatus.setText("Gravação disponível: " + ultimaGravacao.getName());
                return;
            }
        }
        Set<String> caminhosRegistrados = new HashSet<>();
        for (GravacaoAudio gravacao : equipamentoDAO.listarTodasGravacoes()) {
            if (gravacao.getCaminho() != null) caminhosRegistrados.add(new File(gravacao.getCaminho()).getAbsolutePath());
        }
        File pasta = new File(getFilesDir(), "gravacoes_audio");
        File[] arquivos = pasta.listFiles((dir, nome) -> nome.endsWith(".m4a"));
        if (arquivos == null || arquivos.length == 0) {
            txtStatus.setText("Nenhuma gravação encontrada. Toque em Iniciar gravação para começar.");
            return;
        }
        Arrays.sort(arquivos, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        ultimaGravacao = null;
        for (File arquivo : arquivos) {
            if (!caminhosRegistrados.contains(arquivo.getAbsolutePath())) {
                ultimaGravacao = arquivo;
                break;
            }
        }
        if (ultimaGravacao == null) {
            btnReproduzir.setEnabled(false);
            txtStatus.setText("Nenhuma gravação sem equipamento associado.");
            return;
        }
        btnReproduzir.setEnabled(true);
        txtStatus.setText("Gravação disponível: " + ultimaGravacao.getName());
    }

    private void carregarListaGravacoes() {
        ArrayList<GravacaoAudio> gravacoes = equipamentoDAO.listarTodasGravacoes();
        Set<String> caminhosRegistrados = new HashSet<>();
        for (GravacaoAudio gravacao : gravacoes) {
            if (gravacao.getCaminho() != null) caminhosRegistrados.add(new File(gravacao.getCaminho()).getAbsolutePath());
        }

        File pasta = new File(getFilesDir(), "gravacoes_audio");
        File[] arquivos = pasta.listFiles((dir, nome) -> nome.endsWith(".m4a"));
        if (arquivos != null) {
            Arrays.sort(arquivos, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            for (File arquivo : arquivos) {
                if (!caminhosRegistrados.contains(arquivo.getAbsolutePath())) {
                    gravacoes.add(new GravacaoAudio(-1L, null, arquivo.getAbsolutePath(),
                            formato.format(new Date(arquivo.lastModified())), null));
                }
            }
        }

        containerGravacoes.removeAllViews();
        txtListaVazia.setVisibility(gravacoes.isEmpty() ? View.VISIBLE : View.GONE);
        for (GravacaoAudio gravacao : gravacoes) adicionarCartaoGravacao(gravacao);
    }

    private void adicionarCartaoGravacao(GravacaoAudio gravacao) {
        File arquivo = new File(gravacao.getCaminho());
        MaterialCardView cartao = new MaterialCardView(this);
        cartao.setCardBackgroundColor(getColor(R.color.eco_surface));
        cartao.setCardElevation(0);
        cartao.setRadius(dp(16));
        cartao.setStrokeColor(getColor(R.color.eco_outline));
        cartao.setStrokeWidth(dp(1));

        LinearLayout conteudo = new LinearLayout(this);
        conteudo.setOrientation(LinearLayout.VERTICAL);
        conteudo.setPadding(dp(14), dp(12), dp(14), dp(12));
        TextView titulo = new TextView(this);
        titulo.setText(arquivo.getName());
        titulo.setTextColor(getColor(R.color.eco_text_primary));
        titulo.setTextSize(15);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        conteudo.addView(titulo);

        TextView detalhes = new TextView(this);
        String equipamento = gravacao.getNomeEquipamento() == null
                ? "Sem equipamento associado" : "Equipamento: " + gravacao.getNomeEquipamento();
        detalhes.setText(gravacao.getDataRegistro() + "\n" + equipamento
                + (arquivo.isFile() ? "" : "\nArquivo indisponível"));
        detalhes.setTextColor(getColor(R.color.eco_text_secondary));
        detalhes.setTextSize(13);
        detalhes.setPadding(0, dp(4), 0, dp(8));
        conteudo.addView(detalhes);

        LinearLayout acoes = new LinearLayout(this);
        acoes.setOrientation(LinearLayout.HORIZONTAL);
        com.google.android.material.button.MaterialButton reproduzir =
                new com.google.android.material.button.MaterialButton(this);
        reproduzir.setText("Reproduzir");
        reproduzir.setEnabled(arquivo.isFile());
        reproduzir.setOnClickListener(v -> reproduzirArquivo(arquivo));
        com.google.android.material.button.MaterialButton excluir =
                new com.google.android.material.button.MaterialButton(this);
        excluir.setText("Excluir");
        excluir.setOnClickListener(v -> confirmarExclusao(gravacao));
        LinearLayout.LayoutParams acaoParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        acaoParams.setMarginEnd(dp(6));
        acoes.addView(reproduzir, acaoParams);
        LinearLayout.LayoutParams excluirParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        excluirParams.setMarginStart(dp(6));
        acoes.addView(excluir, excluirParams);
        conteudo.addView(acoes);
        cartao.addView(conteudo);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        containerGravacoes.addView(cartao, params);
    }

    private void confirmarExclusao(GravacaoAudio gravacao) {
        File arquivo = new File(gravacao.getCaminho());
        new AlertDialog.Builder(this)
                .setTitle("Excluir gravação")
                .setMessage("Deseja excluir somente o arquivo " + arquivo.getName() + "?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> excluirGravacao(gravacao, arquivo))
                .show();
    }

    private void excluirGravacao(GravacaoAudio gravacao, File arquivo) {
        if (reprodutor != null && ultimaGravacao != null
                && ultimaGravacao.getAbsolutePath().equals(arquivo.getAbsolutePath())) {
            pararReproducao();
        }
        if (arquivo.exists() && !arquivo.delete()) {
            Toast.makeText(this, "Não foi possível excluir o arquivo de áudio.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            if (gravacao.getId() > 0 && equipamentoDAO.deletarGravacao(gravacao.getId()) <= 0) {
                Toast.makeText(this, "Arquivo removido, mas o registro não pôde ser atualizado.", Toast.LENGTH_LONG).show();
                carregarListaGravacoes();
                return;
            }
            if (ultimaGravacao != null && ultimaGravacao.getAbsolutePath().equals(arquivo.getAbsolutePath())) {
                ultimaGravacao = null;
            }
            Toast.makeText(this, "Gravação excluída.", Toast.LENGTH_SHORT).show();
            procurarGravacaoAnterior();
            carregarListaGravacoes();
        } catch (RuntimeException e) {
            Toast.makeText(this, "Arquivo removido, mas ocorreu um erro ao excluir o registro.", Toast.LENGTH_LONG).show();
            carregarListaGravacoes();
        }
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void verificarPermissao() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            iniciarGravacao();
            return;
        }
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)) {
            new AlertDialog.Builder(this)
                    .setTitle("Permissão do microfone")
                    .setMessage("O EcoTech precisa acessar o microfone enquanto você grava o áudio.")
                    .setPositiveButton("Continuar", (dialog, which) -> solicitarPermissao())
                    .setNegativeButton("Cancelar", null)
                    .show();
        } else {
            solicitarPermissao();
        }
    }

    private void solicitarPermissao() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.RECORD_AUDIO}, PEDIDO_PERMISSAO_AUDIO);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != PEDIDO_PERMISSAO_AUDIO) return;
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            iniciarGravacao();
        } else {
            txtStatus.setText("Permissão do microfone negada. Autorize o acesso para gravar áudio.");
            Toast.makeText(this, "A gravação precisa da permissão do microfone.", Toast.LENGTH_LONG).show();
        }
    }

    private void iniciarGravacao() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            txtStatus.setText("Permissão do microfone não disponível.");
            return;
        }
        File pasta = new File(getFilesDir(), "gravacoes_audio");
        if (!pasta.exists() && !pasta.mkdirs()) {
            txtStatus.setText("Não foi possível criar o armazenamento de áudio.");
            return;
        }
        String nome = "ECOTECH_AUDIO_" + new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US)
                .format(new Date()) + ".m4a";
        arquivoPendente = new File(pasta, nome);
        dataInicioGravacao = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                Locale.getDefault()).format(new Date());

        try {
            gravador = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    ? new MediaRecorder(this) : new MediaRecorder();
            gravador.setAudioSource(MediaRecorder.AudioSource.MIC);
            gravador.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            gravador.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            gravador.setAudioEncodingBitRate(128000);
            gravador.setAudioSamplingRate(44100);
            gravador.setOutputFile(arquivoPendente.getAbsolutePath());
            gravador.prepare();
            gravador.start();
            gravando = true;
            btnIniciar.setEnabled(false);
            btnParar.setEnabled(true);
            btnReproduzir.setEnabled(false);
            txtStatus.setText("Gravando áudio… toque em Parar e salvar quando terminar.");
        } catch (IOException | RuntimeException e) {
            liberarGravador();
            apagarArquivoPendente();
            txtStatus.setText("Não foi possível iniciar a gravação. Verifique se o microfone está disponível.");
            Toast.makeText(this, "Falha ao iniciar gravação de áudio.", Toast.LENGTH_LONG).show();
        }
    }

    private void pararGravacao(boolean informarResultado) {
        if (!gravando || gravador == null) return;
        boolean salvo = false;
        try {
            gravador.stop();
            salvo = arquivoPendente != null && arquivoPendente.exists()
                    && arquivoPendente.length() > 0;
        } catch (RuntimeException e) {
            apagarArquivoPendente();
        } finally {
            liberarGravador();
            gravando = false;
            btnIniciar.setEnabled(true);
            btnParar.setEnabled(false);
        }

        if (salvo) {
            ultimaGravacao = arquivoPendente;
            try {
                long idRegistro = equipamentoDAO.salvarGravacao(
                        equipamentoAssociadoId,
                        ultimaGravacao.getAbsolutePath(),
                        dataInicioGravacao == null ? new SimpleDateFormat(
                                "dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date())
                                : dataInicioGravacao);
                if (idRegistro < 0) {
                    txtStatus.setText("Áudio salvo, mas o vínculo no histórico não foi gravado.");
                }
            } catch (RuntimeException e) {
                txtStatus.setText("Áudio salvo no armazenamento, mas o histórico falhou.");
            }
            btnReproduzir.setEnabled(true);
            if (txtStatus.getText().toString().startsWith("Gravando")
                    || !txtStatus.getText().toString().startsWith("Áudio salvo")) {
                txtStatus.setText("Áudio salvo: " + ultimaGravacao.getName());
            }
            carregarListaGravacoes();
            if (informarResultado) Toast.makeText(this, "Gravação salva.", Toast.LENGTH_SHORT).show();
        } else {
            btnReproduzir.setEnabled(ultimaGravacao != null && ultimaGravacao.exists());
            txtStatus.setText("A gravação ficou muito curta ou não pôde ser salva. Tente novamente.");
            if (informarResultado) Toast.makeText(this, "Não foi possível salvar o áudio.", Toast.LENGTH_LONG).show();
        }
        arquivoPendente = null;
    }

    private void reproduzirGravacao() {
        if (ultimaGravacao == null || !ultimaGravacao.exists()) {
            procurarGravacaoAnterior();
            if (ultimaGravacao == null) {
                txtStatus.setText("Nenhuma gravação disponível para reproduzir.");
                return;
            }
        }
        reproduzirArquivo(ultimaGravacao);
    }

    private void reproduzirArquivo(File arquivo) {
        if (arquivo == null || !arquivo.isFile()) {
            txtStatus.setText("O arquivo desta gravação não está disponível.");
            carregarListaGravacoes();
            return;
        }
        ultimaGravacao = arquivo;
        liberarReprodutor();
        try {
            reprodutor = new MediaPlayer();
            reprodutor.setDataSource(arquivo.getAbsolutePath());
            reprodutor.setOnCompletionListener(player -> {
                liberarReprodutor();
                btnPararReproducao.setEnabled(false);
                txtStatus.setText("Reprodução concluída: " + arquivo.getName());
            });
            reprodutor.setOnErrorListener((player, what, extra) -> {
                liberarReprodutor();
                btnPararReproducao.setEnabled(false);
                txtStatus.setText("Não foi possível reproduzir esta gravação.");
                return true;
            });
            reprodutor.prepare();
            reprodutor.start();
            btnPararReproducao.setEnabled(true);
            txtStatus.setText("Reproduzindo áudio: " + arquivo.getName());
        } catch (IOException | IllegalStateException e) {
            liberarReprodutor();
            txtStatus.setText("Não foi possível abrir o arquivo de áudio.");
        }
    }

    private void pararReproducao() {
        liberarReprodutor();
        btnPararReproducao.setEnabled(false);
        txtStatus.setText("Reprodução interrompida.");
    }

    private void liberarGravador() {
        if (gravador != null) {
            try {
                gravador.reset();
            } catch (RuntimeException ignored) {
                // O gravador pode já estar em estado inválido após uma falha.
            }
            gravador.release();
            gravador = null;
        }
    }

    private void apagarArquivoPendente() {
        if (arquivoPendente != null && arquivoPendente.exists()) arquivoPendente.delete();
    }

    private void liberarReprodutor() {
        if (reprodutor != null) {
            try {
                reprodutor.stop();
            } catch (IllegalStateException ignored) {
                // O player pode ainda não ter iniciado ou já ter terminado.
            }
            reprodutor.release();
            reprodutor = null;
        }
        if (btnPararReproducao != null) {
            btnPararReproducao.setEnabled(false);
        }
    }

    @Override
    protected void onStop() {
        if (gravando) pararGravacao(false);
        liberarReprodutor();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (gravando) pararGravacao(false);
        liberarGravador();
        liberarReprodutor();
        if (equipamentoDAO != null) {
            equipamentoDAO.close();
        }
        super.onDestroy();
    }
}
