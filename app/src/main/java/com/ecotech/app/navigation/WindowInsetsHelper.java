package com.ecotech.app.navigation;

import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.ComponentActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Aplica os insets do sistema sem deslocar a navegação inferior para cima. */
public final class WindowInsetsHelper {

    private WindowInsetsHelper() {
    }

    public static void aplicar(ComponentActivity activity, View raiz,
                               BottomNavigationView navegacaoInferior) {
        EdgeToEdge.enable(activity);
        if (raiz == null) return;

        final int esquerda = raiz.getPaddingLeft();
        final int topo = raiz.getPaddingTop();
        final int direita = raiz.getPaddingRight();
        final int inferior = raiz.getPaddingBottom();
        final int navEsquerda = navegacaoInferior == null ? 0 : navegacaoInferior.getPaddingLeft();
        final int navTopo = navegacaoInferior == null ? 0 : navegacaoInferior.getPaddingTop();
        final int navDireita = navegacaoInferior == null ? 0 : navegacaoInferior.getPaddingRight();
        final int navInferior = navegacaoInferior == null ? 0 : navegacaoInferior.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (view, windowInsets) -> {
            Insets barras = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(esquerda + barras.left, topo + barras.top,
                    direita + barras.right,
                    navegacaoInferior == null ? inferior + barras.bottom : inferior);

            if (navegacaoInferior != null) {
                navegacaoInferior.setPadding(navEsquerda, navTopo,
                        navDireita, navInferior + barras.bottom);
                navegacaoInferior.setClipToPadding(false);
            }
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(raiz);
    }

    public static View raizConteudo(ComponentActivity activity) {
        View content = activity.findViewById(android.R.id.content);
        return content instanceof android.view.ViewGroup
                && ((android.view.ViewGroup) content).getChildCount() > 0
                ? ((android.view.ViewGroup) content).getChildAt(0) : content;
    }
}
