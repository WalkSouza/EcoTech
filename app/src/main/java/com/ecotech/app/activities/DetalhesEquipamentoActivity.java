package com.ecotech.app.activities;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.ecotech.app.R;
import com.ecotech.app.adapters.DemoEquipamentoVisual;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.Destinacao;
import com.ecotech.app.models.Equipamento;
import com.ecotech.app.models.Fotografia;
import com.ecotech.app.models.GravacaoAudio;
import com.ecotech.app.models.LocalizacaoEquipamento;
import com.ecotech.app.navigation.InternalHeader;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DetalhesEquipamentoActivity extends AppCompatActivity implements LocationListener {

    private static final int PEDIDO_PERMISSAO_LOCALIZACAO = 73;
    private static final long TEMPO_LIMITE_LOCALIZACAO_MS = 25_000L;

    private EquipamentoDAO equipamentoDAO;
    private long equipamentoId;
    private Equipamento equipamento;
    private LocationManager locationManager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean buscandoLocalizacao;
    private LocalizacaoEquipamento localizacaoAtual;
    private android.media.MediaPlayer reprodutor;

    private TextView txtNome;
    private TextView txtSituacao;
    private TextView txtCategoria;
    private TextView txtQuantidade;
    private TextView txtDescricao;
    private TextView txtEstado;
    private TextView txtDataCadastro;
    private View cardIlustracaoDemonstracao;
    private ImageView imgIlustracaoDemonstracao;
    private TextView txtFotosVazio;
    private LinearLayout containerFotos;
    private TextView txtLocalizacaoVazia;
    private TextView txtCoordenadas;
    private TextView txtDataLocalizacao;
    private Button btnAbrirMapa;
    private TextView txtAudiosVazio;
    private LinearLayout containerAudios;
    private Button btnPararAudio;
    private LinearLayout containerDestinacoes;

    private final Runnable limiteBusca = () -> {
        if (buscandoLocalizacao) {
            pararBuscaLocalizacao();
            Toast.makeText(this, "Não foi possível obter a localização. Verifique o sinal e tente novamente.",
                    Toast.LENGTH_LONG).show();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_equipamento);
        equipamentoId = getIntent().getLongExtra("equipamento_id", -1L);
        equipamentoDAO = new EquipamentoDAO(this);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        vincularViews();

        if (equipamentoId <= 0 || !carregarEquipamento()) {
            Toast.makeText(this, "Equipamento não encontrado.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        configurarAcoes();
        carregarDadosAssociados();
    }

    private void vincularViews() {
        txtNome = findViewById(R.id.txtNomeDetalhe);
        txtSituacao = findViewById(R.id.txtSituacaoDetalhe);
        txtCategoria = findViewById(R.id.txtCategoriaDetalhe);
        txtQuantidade = findViewById(R.id.txtQuantidadeDetalhe);
        txtDescricao = findViewById(R.id.txtDescricaoDetalhe);
        txtEstado = findViewById(R.id.txtEstadoDetalhe);
        txtDataCadastro = findViewById(R.id.txtDataCadastroDetalhe);
        cardIlustracaoDemonstracao = findViewById(R.id.cardIlustracaoDemonstracao);
        imgIlustracaoDemonstracao = findViewById(R.id.imgIlustracaoDemonstracaoDetalhe);
        txtFotosVazio = findViewById(R.id.txtFotosVazio);
        containerFotos = findViewById(R.id.containerFotosEquipamento);
        txtLocalizacaoVazia = findViewById(R.id.txtLocalizacaoVazia);
        txtCoordenadas = findViewById(R.id.txtCoordenadasEquipamento);
        txtDataLocalizacao = findViewById(R.id.txtDataLocalizacao);
        btnAbrirMapa = findViewById(R.id.btnAbrirMapa);
        txtAudiosVazio = findViewById(R.id.txtAudiosVazio);
        containerAudios = findViewById(R.id.containerAudiosEquipamento);
        btnPararAudio = findViewById(R.id.btnPararAudio);
        containerDestinacoes = findViewById(R.id.containerDestinacoesEquipamento);
    }

    private boolean carregarEquipamento() {
        equipamento = equipamentoDAO.buscarEquipamento(equipamentoId);
        if (equipamento == null) {
            return false;
        }
        InternalHeader.configurar(this, equipamento.getNome());
        txtNome.setText(equipamento.getNome());
        txtSituacao.setText("Situação atual · " + equipamento.getSituacao());
        txtCategoria.setText("Categoria: " + equipamento.getCategoria());
        txtQuantidade.setText("Quantidade: " + equipamento.getQuantidade());
        txtEstado.setText("Estado de conservação: " + textoOuTraco(equipamento.getEstado()));
        txtDataCadastro.setText("Cadastrado em " + textoOuTraco(equipamento.getDataCadastro()));
        int ilustracao = DemoEquipamentoVisual.drawable(equipamento);
        if (ilustracao != 0) {
            imgIlustracaoDemonstracao.setImageResource(ilustracao);
            cardIlustracaoDemonstracao.setVisibility(View.VISIBLE);
        } else {
            cardIlustracaoDemonstracao.setVisibility(View.GONE);
        }
        String descricao = equipamento.getDescricao();
        if (descricao != null && descricao.startsWith(EquipamentoDAO.MARCADOR_DEMONSTRACAO)) {
            int fimMarcador = descricao.indexOf("] ");
            if (fimMarcador >= 0) descricao = descricao.substring(fimMarcador + 2);
        }
        txtDescricao.setText("Descrição: " + textoOuTraco(descricao));
        return true;
    }

    private void configurarAcoes() {
        findViewById(R.id.btnEditarEquipamento).setOnClickListener(v -> {
            Intent intent = new Intent(this, CadastroEquipamentoActivity.class);
            intent.putExtra("equipamento_id", equipamentoId);
            startActivity(intent);
        });
        findViewById(R.id.btnAbrirFotografias).setOnClickListener(v -> abrirFotografias(null));
        findViewById(R.id.btnAtualizarLocalizacao).setOnClickListener(v -> verificarPermissaoLocalizacao());
        btnAbrirMapa.setOnClickListener(v -> abrirMapa());
        findViewById(R.id.btnGravarAudio).setOnClickListener(v -> {
            Intent intent = new Intent(this, MicrofoneActivity.class);
            intent.putExtra("equipamento_id", equipamentoId);
            startActivity(intent);
        });
        btnPararAudio.setOnClickListener(v -> pararReproducao());
        findViewById(R.id.btnAbrirDestinacao).setOnClickListener(v -> {
            Intent intent = new Intent(this, DestinacaoActivity.class);
            intent.putExtra("equipamento_id", equipamentoId);
            startActivity(intent);
        });
    }

    private void carregarDadosAssociados() {
        carregarFotografias();
        carregarLocalizacoes();
        carregarGravacoes();
        carregarDestinacoes();
    }

    private void carregarFotografias() {
        ArrayList<Fotografia> fotografias = equipamentoDAO
                .listarFotografiasDoEquipamento(equipamentoId);
        containerFotos.removeAllViews();
        txtFotosVazio.setVisibility(fotografias.isEmpty() ? View.VISIBLE : View.GONE);
        for (Fotografia fotografia : fotografias) {
            MaterialCardView card = criarCartaoLista();
            LinearLayout conteudo = colunaInterna(card);
            ImageView imagem = new ImageView(this);
            imagem.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));
            imagem.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imagem.setContentDescription("Fotografia capturada em " + fotografia.getDataCaptura());
            Bitmap bitmap = decodificarMiniatura(fotografia.getCaminho());
            if (bitmap != null) {
                imagem.setImageBitmap(bitmap);
            } else {
                imagem.setBackgroundColor(getColor(R.color.eco_surface_muted));
                imagem.setContentDescription("Arquivo de fotografia indisponível");
            }
            imagem.setOnClickListener(v -> abrirFotografias(fotografia.getId()));
            conteudo.addView(imagem);

            TextView data = textoLinha("Capturada em " + fotografia.getDataCaptura(), true);
            conteudo.addView(data);
            LinearLayout acoes = new LinearLayout(this);
            acoes.setOrientation(LinearLayout.HORIZONTAL);
            Button abrir = botao("Abrir", false);
            abrir.setOnClickListener(v -> abrirFotografias(fotografia.getId()));
            Button excluir = botao("Excluir", true);
            excluir.setOnClickListener(v -> confirmarExclusaoFoto(fotografia));
            acoes.addView(abrir, pesoLayout());
            acoes.addView(excluir, pesoLayout());
            conteudo.addView(acoes);
            containerFotos.addView(card, margemInferior());
        }
    }

    private void abrirFotografias(Long fotografiaId) {
        Intent intent = new Intent(this, FotografiasActivity.class);
        intent.putExtra("equipamento_id", equipamentoId);
        if (fotografiaId != null) {
            intent.putExtra("fotografia_id", fotografiaId);
        }
        startActivity(intent);
    }

    private void confirmarExclusaoFoto(Fotografia fotografia) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir fotografia")
                .setMessage("Remover a fotografia capturada em " + fotografia.getDataCaptura() + "?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    File arquivo = new File(fotografia.getCaminho());
                    if (arquivo.exists() && !arquivo.delete()) {
                        Toast.makeText(this, "Não foi possível excluir o arquivo da fotografia.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (equipamentoDAO.deletarFotografia(fotografia.getId()) == 1) {
                        carregarFotografias();
                        Toast.makeText(this, "Fotografia excluída.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "O registro da fotografia não foi encontrado.",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void carregarLocalizacoes() {
        ArrayList<LocalizacaoEquipamento> localizacoes = equipamentoDAO
                .listarLocalizacoes(equipamentoId);
        localizacaoAtual = localizacoes.isEmpty() ? null : localizacoes.get(0);
        if (localizacaoAtual == null) {
            txtLocalizacaoVazia.setVisibility(View.VISIBLE);
            txtCoordenadas.setVisibility(View.GONE);
            txtDataLocalizacao.setVisibility(View.GONE);
            btnAbrirMapa.setEnabled(false);
            return;
        }
        txtLocalizacaoVazia.setVisibility(View.GONE);
        txtCoordenadas.setVisibility(View.VISIBLE);
        txtDataLocalizacao.setVisibility(View.VISIBLE);
        txtCoordenadas.setText(String.format(Locale.getDefault(),
                "Latitude %.6f · Longitude %.6f\nPrecisão %.1f m",
                localizacaoAtual.getLatitude(), localizacaoAtual.getLongitude(),
                localizacaoAtual.getPrecisao()));
        txtDataLocalizacao.setText("Registrada em " + localizacaoAtual.getDataRegistro());
        btnAbrirMapa.setEnabled(true);
    }

    private void verificarPermissaoLocalizacao() {
        boolean fina = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean aproximada = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!fina && !aproximada) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, PEDIDO_PERMISSAO_LOCALIZACAO);
            return;
        }
        iniciarBuscaLocalizacao();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != PEDIDO_PERMISSAO_LOCALIZACAO) return;
        boolean concedida = false;
        for (int resultado : grantResults) {
            concedida |= resultado == PackageManager.PERMISSION_GRANTED;
        }
        if (concedida) {
            iniciarBuscaLocalizacao();
        } else {
            Toast.makeText(this, "Permissão de localização negada.", Toast.LENGTH_LONG).show();
        }
    }

    private void iniciarBuscaLocalizacao() {
        try {
            boolean fina = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            String provedor = fina && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    ? LocationManager.GPS_PROVIDER : LocationManager.NETWORK_PROVIDER;
            if (!locationManager.isProviderEnabled(provedor)) {
                Toast.makeText(this, "Ative o GPS ou o provedor de localização e tente novamente.",
                        Toast.LENGTH_LONG).show();
                return;
            }
            pararBuscaLocalizacao();
            buscandoLocalizacao = true;
            locationManager.requestLocationUpdates(provedor, 0L, 0f, this, Looper.getMainLooper());
            handler.postDelayed(limiteBusca, TEMPO_LIMITE_LOCALIZACAO_MS);
            Toast.makeText(this, "Buscando localização do equipamento…", Toast.LENGTH_SHORT).show();
        } catch (SecurityException | IllegalArgumentException e) {
            pararBuscaLocalizacao();
            Toast.makeText(this, "Não foi possível iniciar o GPS. Confira as permissões.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        pararBuscaLocalizacao();
        String data = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());
        try {
            long id = equipamentoDAO.salvarLocalizacao(equipamentoId,
                    location.getLatitude(), location.getLongitude(),
                    location.hasAccuracy() ? location.getAccuracy() : 0f, data);
            if (id > 0) {
                carregarLocalizacoes();
                Toast.makeText(this, "Localização vinculada ao equipamento.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Não foi possível salvar a localização.", Toast.LENGTH_LONG).show();
            }
        } catch (SQLiteException e) {
            Toast.makeText(this, "Erro ao salvar a localização do equipamento.", Toast.LENGTH_LONG).show();
        }
    }

    private void pararBuscaLocalizacao() {
        handler.removeCallbacks(limiteBusca);
        if (buscandoLocalizacao) {
            try {
                locationManager.removeUpdates(this);
            } catch (SecurityException ignored) {
                // A permissão pode ter sido revogada durante a busca.
            }
        }
        buscandoLocalizacao = false;
    }

    private void abrirMapa() {
        if (localizacaoAtual == null) return;
        String coordenadas = localizacaoAtual.getLatitude() + "," + localizacaoAtual.getLongitude();
        Uri uri = Uri.parse("geo:" + coordenadas + "?q=" + coordenadas
                + "(" + Uri.encode(equipamento.getNome()) + ")");
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Não há aplicativo de mapas disponível.", Toast.LENGTH_LONG).show();
        }
    }

    private void carregarGravacoes() {
        ArrayList<GravacaoAudio> gravacoes = equipamentoDAO
                .listarGravacoesDoEquipamento(equipamentoId);
        containerAudios.removeAllViews();
        txtAudiosVazio.setVisibility(gravacoes.isEmpty() ? View.VISIBLE : View.GONE);
        for (GravacaoAudio gravacao : gravacoes) {
            MaterialCardView card = criarCartaoLista();
            LinearLayout conteudo = colunaInterna(card);
            TextView titulo = textoLinha("Gravação · " + gravacao.getDataRegistro(), true);
            conteudo.addView(titulo);
            TextView nomeArquivo = textoLinha(new File(gravacao.getCaminho()).getName(), false);
            conteudo.addView(nomeArquivo);
            LinearLayout acoes = new LinearLayout(this);
            Button reproduzir = botao("Reproduzir", false);
            reproduzir.setOnClickListener(v -> reproduzirGravacao(gravacao));
            Button excluir = botao("Excluir", true);
            excluir.setOnClickListener(v -> confirmarExclusaoAudio(gravacao));
            acoes.addView(reproduzir, pesoLayout());
            acoes.addView(excluir, pesoLayout());
            conteudo.addView(acoes);
            containerAudios.addView(card, margemInferior());
        }
    }

    private void reproduzirGravacao(GravacaoAudio gravacao) {
        File arquivo = new File(gravacao.getCaminho());
        if (!arquivo.isFile()) {
            Toast.makeText(this, "O arquivo desta gravação não está disponível.", Toast.LENGTH_LONG).show();
            return;
        }
        pararReproducao();
        try {
            reprodutor = new android.media.MediaPlayer();
            reprodutor.setDataSource(arquivo.getAbsolutePath());
            reprodutor.setOnCompletionListener(player -> pararReproducao());
            reprodutor.setOnErrorListener((player, what, extra) -> {
                pararReproducao();
                Toast.makeText(this, "Não foi possível reproduzir o áudio.", Toast.LENGTH_LONG).show();
                return true;
            });
            reprodutor.prepare();
            reprodutor.start();
            btnPararAudio.setEnabled(true);
        } catch (Exception e) {
            pararReproducao();
            Toast.makeText(this, "Não foi possível abrir a gravação.", Toast.LENGTH_LONG).show();
        }
    }

    private void pararReproducao() {
        if (reprodutor != null) {
            try {
                if (reprodutor.isPlaying()) reprodutor.stop();
            } catch (IllegalStateException ignored) {
                // O player pode ter encerrado entre a verificação e a parada.
            }
            reprodutor.release();
            reprodutor = null;
        }
        if (btnPararAudio != null) btnPararAudio.setEnabled(false);
    }

    private void confirmarExclusaoAudio(GravacaoAudio gravacao) {
        String nome = new File(gravacao.getCaminho()).getName();
        new AlertDialog.Builder(this)
                .setTitle("Excluir gravação")
                .setMessage("Remover a gravação " + nome + " (" + gravacao.getDataRegistro() + ")?")
                .setPositiveButton("Excluir", (dialog, which) -> excluirGravacao(gravacao))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirGravacao(GravacaoAudio gravacao) {
        File arquivo = new File(gravacao.getCaminho());
        if (arquivo.exists() && !arquivo.delete()) {
            Toast.makeText(this, "Não foi possível excluir o arquivo de áudio.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            if (equipamentoDAO.deletarGravacao(gravacao.getId()) == 1) {
                pararReproducao();
                carregarGravacoes();
                Toast.makeText(this, "Gravação excluída.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "O registro da gravação não foi encontrado.", Toast.LENGTH_LONG).show();
            }
        } catch (SQLiteException e) {
            Toast.makeText(this, "Não foi possível atualizar o histórico de áudio.", Toast.LENGTH_LONG).show();
        }
    }

    private void carregarDestinacoes() {
        containerDestinacoes.removeAllViews();
        ArrayList<Destinacao> destinacoes = equipamentoDAO.listarDestinacoes(equipamentoId);
        if (destinacoes.isEmpty()) {
            TextView vazio = textoLinha("Nenhuma destinação registrada.", false);
            containerDestinacoes.addView(vazio);
            return;
        }
        for (Destinacao destinacao : destinacoes) {
            String resumo = destinacao.getTipo() + " · " + destinacao.getDataRegistro()
                    + (destinacao.getObservacoes() == null
                    || destinacao.getObservacoes().trim().isEmpty()
                    ? "" : "\n" + destinacao.getObservacoes());
            containerDestinacoes.addView(textoLinha(resumo, false), margemInferior());
        }
    }

    private Bitmap decodificarMiniatura(String caminho) {
        BitmapFactory.Options limites = new BitmapFactory.Options();
        limites.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(caminho, limites);
        if (limites.outWidth <= 0 || limites.outHeight <= 0) return null;
        BitmapFactory.Options opcoes = new BitmapFactory.Options();
        opcoes.inSampleSize = Math.max(1, Math.max(limites.outWidth / 600,
                limites.outHeight / 300));
        return BitmapFactory.decodeFile(caminho, opcoes);
    }

    private MaterialCardView criarCartaoLista() {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(getColor(R.color.eco_surface));
        card.setCardElevation(0);
        card.setRadius(dp(14));
        card.setStrokeColor(getColor(R.color.eco_outline));
        card.setStrokeWidth(dp(1));
        return card;
    }

    private LinearLayout colunaInterna(MaterialCardView card) {
        LinearLayout coluna = new LinearLayout(this);
        coluna.setOrientation(LinearLayout.VERTICAL);
        coluna.setPadding(dp(10), dp(10), dp(10), dp(10));
        card.addView(coluna);
        return coluna;
    }

    private TextView textoLinha(String texto, boolean destaque) {
        TextView view = new TextView(this);
        view.setText(texto);
        view.setTextColor(getColor(destaque ? R.color.eco_text_primary : R.color.eco_text_secondary));
        view.setTextSize(destaque ? 15 : 13);
        if (destaque) view.setTypeface(null, android.graphics.Typeface.BOLD);
        view.setPadding(0, dp(5), 0, dp(5));
        return view;
    }

    private Button botao(String texto, boolean outlined) {
        Button button = new com.google.android.material.button.MaterialButton(this);
        button.setText(texto);
        if (outlined) {
            button.setTextColor(getColor(R.color.eco_primary));
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    getColor(R.color.eco_primary_container)));
        }
        return button;
    }

    private LinearLayout.LayoutParams pesoLayout() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(dp(3), dp(3), dp(3), 0);
        return params;
    }

    private LinearLayout.LayoutParams margemInferior() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        return params;
    }

    private String textoOuTraco(String texto) {
        return texto == null || texto.trim().isEmpty() ? "—" : texto;
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (equipamentoDAO != null && equipamentoId > 0 && carregarEquipamento()) {
            carregarDadosAssociados();
        }
    }

    @Override
    protected void onStop() {
        pararReproducao();
        if (buscandoLocalizacao) pararBuscaLocalizacao();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        pararBuscaLocalizacao();
        pararReproducao();
        if (equipamentoDAO != null) equipamentoDAO.close();
        super.onDestroy();
    }
}
