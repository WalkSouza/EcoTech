package com.ecotech.app.activities;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.ecotech.app.R;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.Equipamento;
import com.ecotech.app.models.LocalizacaoEquipamento;
import com.ecotech.app.navigation.InternalHeader;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class LocalizacaoActivity extends AppCompatActivity implements LocationListener {

    private static final int PEDIDO_PERMISSAO_LOCALIZACAO = 42;
    private static final long TEMPO_LIMITE_MS = 25_000L;

    private TextView txtStatus;
    private TextView txtLatitude;
    private TextView txtLongitude;
    private TextView txtPrecisao;
    private Button btnBuscar;
    private Button btnAbrirMapa;
    private MaterialAutoCompleteTextView autoEquipamento;
    private TextView txtHistoricoVazio;
    private LinearLayout containerHistorico;
    private LocationManager locationManager;
    private EquipamentoDAO equipamentoDAO;
    private final ArrayList<Equipamento> equipamentos = new ArrayList<>();
    private Long equipamentoSelecionadoId;
    private Location ultimaLocalizacao;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean buscando;

    private final Runnable tempoLimite = () -> {
        if (buscando) {
            pararBusca();
            txtStatus.setText("Ainda não foi possível obter a localização. Verifique o sinal do GPS e tente novamente.");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_localizacao);
        InternalHeader.configurar(this, "Localização e mapas");

        txtStatus = findViewById(R.id.txtStatusLocalizacao);
        txtLatitude = findViewById(R.id.txtLatitude);
        txtLongitude = findViewById(R.id.txtLongitude);
        txtPrecisao = findViewById(R.id.txtPrecisao);
        btnBuscar = findViewById(R.id.btnBuscarLocalizacao);
        btnAbrirMapa = findViewById(R.id.btnAbrirMapaLocalizacao);
        autoEquipamento = findViewById(R.id.autoEquipamentoLocalizacao);
        txtHistoricoVazio = findViewById(R.id.txtLocalizacoesVazias);
        containerHistorico = findViewById(R.id.containerHistoricoLocalizacoes);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        equipamentoDAO = new EquipamentoDAO(this);

        carregarEquipamentos();
        autoEquipamento.setOnClickListener(view -> autoEquipamento.showDropDown());
        autoEquipamento.setOnItemClickListener((parent, view, position, id) -> {
            equipamentoSelecionadoId = position == 0 ? null : equipamentos.get(position - 1).getId();
            atualizarHistorico();
        });

        btnBuscar.setOnClickListener(view -> verificarPermissaoEBuscar());
        btnAbrirMapa.setOnClickListener(view -> abrirNoGoogleMaps());
    }

    private void carregarEquipamentos() {
        equipamentos.clear();
        equipamentos.addAll(equipamentoDAO.listarEquipamentos());
        ArrayList<String> opcoes = new ArrayList<>();
        opcoes.add("Sem equipamento associado — somente posição atual");
        for (Equipamento equipamento : equipamentos) {
            opcoes.add(equipamento.getNome() + " · " + equipamento.getCategoria());
        }
        autoEquipamento.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, opcoes));
        autoEquipamento.setText(opcoes.get(0), false);
        atualizarHistorico();
    }

    private void atualizarHistorico() {
        ArrayList<LocalizacaoEquipamento> localizacoes =
                equipamentoDAO.listarLocalizacoes(equipamentoSelecionadoId);
        containerHistorico.removeAllViews();
        txtHistoricoVazio.setVisibility(localizacoes.isEmpty() ? TextView.VISIBLE : TextView.GONE);
        for (LocalizacaoEquipamento localizacao : localizacoes) {
            TextView item = new TextView(this);
            item.setText(String.format(Locale.getDefault(),
                    "%.6f, %.6f · precisão %.1f m\n%s",
                    localizacao.getLatitude(), localizacao.getLongitude(),
                    localizacao.getPrecisao(), localizacao.getDataRegistro()));
            item.setTextColor(getColor(R.color.eco_text_primary));
            item.setTextSize(14);
            item.setPadding(dp(12), dp(10), dp(12), dp(10));
            containerHistorico.addView(item);
        }
    }

    private void verificarPermissaoEBuscar() {
        boolean precisaFina = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED;
        boolean precisaAproximada = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED;
        if (precisaFina || precisaAproximada) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, PEDIDO_PERMISSAO_LOCALIZACAO);
            return;
        }
        iniciarBusca();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != PEDIDO_PERMISSAO_LOCALIZACAO) return;
        boolean permitido = false;
        for (int resultado : grantResults) {
            permitido |= resultado == PackageManager.PERMISSION_GRANTED;
        }
        if (permitido) {
            iniciarBusca();
        } else {
            txtStatus.setText("Permissão de localização negada. Autorize o acesso para consultar sua posição.");
        }
    }

    private void iniciarBusca() {
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            txtStatus.setText("O GPS está desativado. Ative a localização do dispositivo e tente novamente.");
            Toast.makeText(this, "GPS desativado", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean temPermissaoFina = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean temPermissaoAproximada = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!temPermissaoFina && !temPermissaoAproximada) {
            txtStatus.setText("Permissão de localização não disponível.");
            return;
        }

        try {
            pararBusca();
            String provedor = temPermissaoFina ? LocationManager.GPS_PROVIDER : LocationManager.NETWORK_PROVIDER;
            if (!locationManager.isProviderEnabled(provedor)) {
                txtStatus.setText("O provedor de localização não está disponível neste dispositivo.");
                return;
            }
            buscando = true;
            txtStatus.setText("Buscando localização atual… aguarde alguns instantes.");
            btnBuscar.setEnabled(false);
            locationManager.requestLocationUpdates(provedor, 0L, 0f, this, Looper.getMainLooper());
            handler.postDelayed(tempoLimite, TEMPO_LIMITE_MS);
            Location ultima = locationManager.getLastKnownLocation(provedor);
            if (ultima != null && System.currentTimeMillis() - ultima.getTime() < 60_000L) {
                exibirLocalizacao(ultima);
            }
        } catch (SecurityException | IllegalArgumentException e) {
            pararBusca();
            txtStatus.setText("Não foi possível iniciar a localização. Confira as permissões e tente novamente.");
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        exibirLocalizacao(location);
    }

    private void exibirLocalizacao(Location location) {
        pararBusca();
        ultimaLocalizacao = location;
        btnAbrirMapa.setEnabled(true);
        txtLatitude.setText(String.format(Locale.getDefault(), "Latitude: %.6f", location.getLatitude()));
        txtLongitude.setText(String.format(Locale.getDefault(), "Longitude: %.6f", location.getLongitude()));
        txtPrecisao.setText(String.format(Locale.getDefault(), "Precisão: %.1f m", location.getAccuracy()));
        txtStatus.setText("Localização atualizada.");
        String data = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                .format(new Date(location.getTime()));
        try {
            long id = equipamentoDAO.salvarLocalizacao(equipamentoSelecionadoId,
                    location.getLatitude(), location.getLongitude(), location.getAccuracy(), data);
            if (id > 0) {
                txtStatus.setText(equipamentoSelecionadoId == null
                        ? "Posição atual salva sem vínculo com equipamento."
                        : "Localização salva para o equipamento selecionado.");
                atualizarHistorico();
            } else {
                txtStatus.setText("Localização obtida, mas não foi possível salvar o registro.");
            }
        } catch (RuntimeException e) {
            txtStatus.setText("Localização obtida, mas ocorreu um erro ao salvar o registro.");
        }
    }

    private void abrirNoGoogleMaps() {
        if (ultimaLocalizacao == null) return;
        Uri uri = Uri.parse("geo:" + ultimaLocalizacao.getLatitude() + ","
                + ultimaLocalizacao.getLongitude() + "?q="
                + ultimaLocalizacao.getLatitude() + "," + ultimaLocalizacao.getLongitude());
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");
        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            try {
                startActivity(Intent.createChooser(new Intent(Intent.ACTION_VIEW, uri),
                        "Abrir localização"));
            } catch (android.content.ActivityNotFoundException semMapa) {
                new AlertDialog.Builder(this).setMessage(
                        "Nenhum aplicativo de mapas está disponível neste dispositivo.")
                        .setPositiveButton("OK", null).show();
            }
        }
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void pararBusca() {
        handler.removeCallbacks(tempoLimite);
        if (buscando) {
            try {
                locationManager.removeUpdates(this);
            } catch (SecurityException ignored) {
                // A permissão pode ter sido revogada durante a busca.
            }
        }
        buscando = false;
        if (btnBuscar != null) btnBuscar.setEnabled(true);
    }

    @Override
    protected void onDestroy() {
        pararBusca();
        if (equipamentoDAO != null) equipamentoDAO.close();
        super.onDestroy();
    }
}
