package com.ecotech.app.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.ecotech.app.R;
import com.ecotech.app.navigation.AreaNavigation;

public class FerramentasActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ferramentas);

        AreaNavigation.configurar(this,
                findViewById(R.id.navegacaoPrincipal), R.id.navFerramentas);

        findViewById(R.id.abrirFotografias).setOnClickListener(v -> abrir(FotografiasActivity.class));
        findViewById(R.id.abrirLocalizacao).setOnClickListener(v -> abrir(LocalizacaoActivity.class));
        findViewById(R.id.abrirMicrofone).setOnClickListener(v -> abrir(MicrofoneActivity.class));
        findViewById(R.id.abrirGiroscopio).setOnClickListener(v -> abrir(GiroscopioActivity.class));
        findViewById(R.id.abrirInternet).setOnClickListener(v -> abrir(InternetActivity.class));
    }

    private void abrir(Class<?> atividade) {
        startActivity(new Intent(this, atividade));
    }
}
