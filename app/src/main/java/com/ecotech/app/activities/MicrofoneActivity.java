package com.ecotech.app.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ecotech.app.R;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

public class MicrofoneActivity extends AppCompatActivity {

    private static final int PEDIDO_PERMISSAO_AUDIO = 43;

    private TextView txtStatus;
    private Button btnIniciar;
    private Button btnParar;
    private Button btnReproduzir;
    private MediaRecorder gravador;
    private MediaPlayer reprodutor;
    private File arquivoPendente;
    private File ultimaGravacao;
    private boolean gravando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_microfone);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootMicrofone), (view, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int padding = (int) (16 * getResources().getDisplayMetrics().density + 0.5f);
            view.setPadding(padding + barras.left, padding + barras.top,
                    padding + barras.right, padding + barras.bottom);
            return insets;
        });

        txtStatus = findViewById(R.id.txtStatusMicrofone);
        btnIniciar = findViewById(R.id.btnIniciarGravacao);
        btnParar = findViewById(R.id.btnPararGravacao);
        btnReproduzir = findViewById(R.id.btnReproduzirGravacao);

        procurarGravacaoAnterior();
        btnIniciar.setOnClickListener(view -> verificarPermissao());
        btnParar.setOnClickListener(view -> pararGravacao(true));
        btnReproduzir.setOnClickListener(view -> reproduzirGravacao());
    }

    private void procurarGravacaoAnterior() {
        File pasta = new File(getFilesDir(), "gravacoes_audio");
        File[] arquivos = pasta.listFiles((dir, nome) -> nome.endsWith(".m4a"));
        if (arquivos == null || arquivos.length == 0) {
            txtStatus.setText("Nenhuma gravação encontrada. Toque em Iniciar gravação para começar.");
            return;
        }
        Arrays.sort(arquivos, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        ultimaGravacao = arquivos[0];
        btnReproduzir.setEnabled(true);
        txtStatus.setText("Gravação disponível: " + ultimaGravacao.getName());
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
            btnReproduzir.setEnabled(true);
            txtStatus.setText("Áudio salvo: " + ultimaGravacao.getName());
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
        liberarReprodutor();
        try {
            reprodutor = new MediaPlayer();
            reprodutor.setDataSource(ultimaGravacao.getAbsolutePath());
            reprodutor.setOnCompletionListener(player -> {
                liberarReprodutor();
                txtStatus.setText("Reprodução concluída: " + ultimaGravacao.getName());
            });
            reprodutor.setOnErrorListener((player, what, extra) -> {
                liberarReprodutor();
                txtStatus.setText("Não foi possível reproduzir esta gravação.");
                return true;
            });
            reprodutor.prepare();
            reprodutor.start();
            txtStatus.setText("Reproduzindo áudio…");
        } catch (IOException | IllegalStateException e) {
            liberarReprodutor();
            txtStatus.setText("Não foi possível abrir o arquivo de áudio.");
        }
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
        super.onDestroy();
    }
}
