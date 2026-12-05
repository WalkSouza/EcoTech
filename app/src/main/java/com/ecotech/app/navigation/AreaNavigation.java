package com.ecotech.app.navigation;

import android.content.Intent;

import androidx.activity.ComponentActivity;

import com.ecotech.app.MainActivity;
import com.ecotech.app.R;
import com.ecotech.app.activities.DestinacaoActivity;
import com.ecotech.app.activities.EquipamentosActivity;
import com.ecotech.app.activities.FerramentasActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class AreaNavigation {

    private AreaNavigation() {
    }

    public static void configurar(ComponentActivity activity,
                                  BottomNavigationView navigation,
                                  int itemSelecionado) {
        WindowInsetsHelper.aplicar(activity, WindowInsetsHelper.raizConteudo(activity), navigation);
        navigation.setSelectedItemId(itemSelecionado);
        navigation.setOnItemSelectedListener(item -> {
            Class<?> destino;
            if (item.getItemId() == R.id.navInicio) {
                destino = MainActivity.class;
            } else if (item.getItemId() == R.id.navEquipamentos) {
                destino = EquipamentosActivity.class;
            } else if (item.getItemId() == R.id.navDestinacoes) {
                destino = DestinacaoActivity.class;
            } else if (item.getItemId() == R.id.navFerramentas) {
                destino = FerramentasActivity.class;
            } else {
                return false;
            }

            if (activity.getClass() != destino) {
                Intent intent = new Intent(activity, destino);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
            }
            return true;
        });
    }

    public static void abrirInicio(ComponentActivity activity) {
        Intent intent = new Intent(activity, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }
}
