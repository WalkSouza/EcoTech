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
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ecotech.app.R;

import java.util.Locale;

public class LocalizacaoActivity extends AppCompatActivity implements LocationListener {

    private static final int PEDIDO_PERMISSAO_LOCALIZACAO = 42;
    private static final long TEMPO_LIMITE_MS = 25_000L;

    private TextView txtStatus;
    private TextView txtLatitude;
    private TextView txtLongitude;
    private TextView txtPrecisao;
    private Button btnBuscar;
    private LocationManager locationManager;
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
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_localizacao);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLocalizacao), (view, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int padding = (int) (16 * getResources().getDisplayMetrics().density + 0.5f);
            view.setPadding(padding + barras.left, padding + barras.top,
                    padding + barras.right, padding + barras.bottom);
            return insets;
        });

        txtStatus = findViewById(R.id.txtStatusLocalizacao);
        txtLatitude = findViewById(R.id.txtLatitude);
        txtLongitude = findViewById(R.id.txtLongitude);
        txtPrecisao = findViewById(R.id.txtPrecisao);
        btnBuscar = findViewById(R.id.btnBuscarLocalizacao);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        btnBuscar.setOnClickListener(view -> verificarPermissaoEBuscar());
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
        txtLatitude.setText(String.format(Locale.getDefault(), "Latitude: %.6f", location.getLatitude()));
        txtLongitude.setText(String.format(Locale.getDefault(), "Longitude: %.6f", location.getLongitude()));
        txtPrecisao.setText(String.format(Locale.getDefault(), "Precisão: %.1f m", location.getAccuracy()));
        txtStatus.setText("Localização atualizada.");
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
        super.onDestroy();
    }
}
