package com.ecotech.app.navigation;

import android.widget.TextView;

import androidx.activity.ComponentActivity;
import com.ecotech.app.R;

public final class InternalHeader {

    private InternalHeader() {
    }

    public static void configurar(ComponentActivity activity, String titulo) {
        WindowInsetsHelper.aplicar(activity, WindowInsetsHelper.raizConteudo(activity), null);
        TextView txtTitulo = activity.findViewById(R.id.txtTituloHeader);
        if (txtTitulo != null) {
            txtTitulo.setText(titulo);
        }
        activity.findViewById(R.id.btnHeaderVoltar).setOnClickListener(v -> activity.finish());
        activity.findViewById(R.id.btnHeaderInicio).setOnClickListener(v ->
                AreaNavigation.abrirInicio(activity));
    }
}
