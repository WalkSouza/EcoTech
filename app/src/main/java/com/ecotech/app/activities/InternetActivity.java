package com.ecotech.app.activities;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ecotech.app.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;

public class InternetActivity extends AppCompatActivity {

    private static final String API_URL = "https://api.github.com/repos/WalkSouza/EcoTech";
    private static final String REPOSITORY_URL = "https://github.com/WalkSouza/EcoTech";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile HttpsURLConnection conexaoAtiva;

    private ProgressBar progresso;
    private TextView txtStatus;
    private TextView txtNome;
    private TextView txtDescricao;
    private TextView txtEstrelas;
    private TextView txtForks;
    private TextView txtAtualizacao;
    private TextView txtLink;
    private Button btnAtualizar;
    private Button btnAbrir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_internet);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootInternet), (view, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        progresso = findViewById(R.id.progressoInternet);
        txtStatus = findViewById(R.id.txtStatusInternet);
        txtNome = findViewById(R.id.txtNomeRepositorio);
        txtDescricao = findViewById(R.id.txtDescricaoRepositorio);
        txtEstrelas = findViewById(R.id.txtEstrelas);
        txtForks = findViewById(R.id.txtForks);
        txtAtualizacao = findViewById(R.id.txtAtualizacaoRepositorio);
        txtLink = findViewById(R.id.txtLinkRepositorio);
        btnAtualizar = findViewById(R.id.btnAtualizarRepositorio);
        btnAbrir = findViewById(R.id.btnAbrirRepositorio);

        btnAtualizar.setOnClickListener(view -> consultarRepositorio());
        btnAbrir.setOnClickListener(view -> abrirRepositorio());
    }

    private void consultarRepositorio() {
        if (!temConexaoValidada()) {
            txtStatus.setText("Sem conexão com a Internet. Conecte-se e tente novamente.");
            Toast.makeText(this, "Sem conexão com a Internet.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnAtualizar.setEnabled(false);
        progresso.setVisibility(View.VISIBLE);
        txtStatus.setText("Consultando o GitHub…");
        executor.execute(() -> {
            try {
                RepositoryData data = buscarRepositorio();
                mainHandler.post(() -> exibirRepositorio(data));
            } catch (InvalidResponseException e) {
                mainHandler.post(() -> exibirErro("A resposta da API do GitHub é inválida."));
            } catch (IOException e) {
                String mensagem = e.getMessage() == null ? "erro de rede" : e.getMessage();
                mainHandler.post(() -> exibirErro("Falha na consulta ao GitHub: " + mensagem));
            }
        });
    }

    private boolean temConexaoValidada() {
        ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) return false;
        Network rede = manager.getActiveNetwork();
        if (rede == null) return false;
        NetworkCapabilities capacidades = manager.getNetworkCapabilities(rede);
        return capacidades != null
                && capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private RepositoryData buscarRepositorio() throws IOException, InvalidResponseException {
        HttpsURLConnection conexao = null;
        try {
            conexao = (HttpsURLConnection) new URL(API_URL).openConnection();
            conexaoAtiva = conexao;
            conexao.setRequestMethod("GET");
            conexao.setConnectTimeout(15000);
            conexao.setReadTimeout(15000);
            conexao.setRequestProperty("Accept", "application/vnd.github+json");
            conexao.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
            conexao.setRequestProperty("User-Agent", "EcoTech-Android-App");

            int codigo = conexao.getResponseCode();
            InputStream fluxo = codigo >= 200 && codigo < 300
                    ? conexao.getInputStream() : conexao.getErrorStream();
            String resposta = lerResposta(fluxo);
            if (codigo != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + codigo);
            }
            return interpretarResposta(resposta);
        } catch (JSONException | IllegalArgumentException e) {
            throw new InvalidResponseException(e);
        } finally {
            conexaoAtiva = null;
            if (conexao != null) conexao.disconnect();
        }
    }

    private String lerResposta(InputStream fluxo) throws IOException {
        if (fluxo == null) return "";
        StringBuilder resposta = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(fluxo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) resposta.append(linha);
        }
        return resposta.toString();
    }

    private RepositoryData interpretarResposta(String resposta)
            throws JSONException, InvalidResponseException {
        JSONObject json = new JSONObject(resposta);
        String nome = json.optString("name", "").trim();
        String descricao = json.isNull("description")
                ? "Sem descrição informada"
                : json.optString("description", "").trim();
        String atualizado = json.optString("updated_at", "").trim();
        String link = json.optString("html_url", "").trim();
        if (nome.isEmpty() || atualizado.isEmpty() || !REPOSITORY_URL.equals(link)
                || !json.has("stargazers_count") || !json.has("forks_count")) {
            throw new InvalidResponseException();
        }
        int estrelas = json.getInt("stargazers_count");
        int forks = json.getInt("forks_count");
        if (estrelas < 0 || forks < 0) throw new InvalidResponseException();
        return new RepositoryData(nome, descricao, estrelas, forks, atualizado, link);
    }

    private void exibirRepositorio(RepositoryData data) {
        if (isFinishing() || isDestroyed()) return;
        txtNome.setText("Repositório: " + data.nome);
        txtDescricao.setText("Descrição: " + data.descricao);
        txtEstrelas.setText("Estrelas: " + data.estrelas);
        txtForks.setText("Forks: " + data.forks);
        txtAtualizacao.setText("Última atualização: " + data.atualizado);
        txtLink.setText(data.link);
        btnAbrir.setEnabled(true);
        txtStatus.setText("Dados do repositório carregados.");
        finalizarCarregamento();
    }

    private void exibirErro(String mensagem) {
        if (isFinishing() || isDestroyed()) return;
        txtStatus.setText(mensagem);
        finalizarCarregamento();
    }

    private void finalizarCarregamento() {
        progresso.setVisibility(View.GONE);
        btnAtualizar.setEnabled(true);
    }

    private void abrirRepositorio() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(REPOSITORY_URL)));
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, "Não há navegador disponível para abrir o repositório.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        HttpsURLConnection conexao = conexaoAtiva;
        if (conexao != null) conexao.disconnect();
        super.onDestroy();
    }

    private static class RepositoryData {
        final String nome;
        final String descricao;
        final int estrelas;
        final int forks;
        final String atualizado;
        final String link;

        RepositoryData(String nome, String descricao, int estrelas, int forks,
                       String atualizado, String link) {
            this.nome = nome;
            this.descricao = descricao;
            this.estrelas = estrelas;
            this.forks = forks;
            this.atualizado = atualizado;
            this.link = link;
        }
    }

    private static class InvalidResponseException extends Exception {
        InvalidResponseException() { super(); }
        InvalidResponseException(Throwable cause) { super(cause); }
    }
}
