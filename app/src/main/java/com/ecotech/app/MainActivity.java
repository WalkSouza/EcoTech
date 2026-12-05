
package com.ecotech.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ecotech.app.activities.CadastroEquipamentoActivity;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.navigation.AreaNavigation;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EquipamentoDAO equipamentoDAO;
    private TextView txtTotal;
    private TextView txtAguardandoAvaliacao;
    private TextView txtEmAvaliacao;
    private TextView txtAguardandoDestinacao;
    private TextView txtDestinados;
    private TextView txtSemAtividades;
    private LinearLayout containerAtividades;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main_dashboard);

        equipamentoDAO = new EquipamentoDAO(this);
        equipamentoDAO.inserirEquipamentosDemonstracao(this);
        txtTotal = findViewById(R.id.txtTotalEquipamentos);
        txtAguardandoAvaliacao = findViewById(R.id.txtAguardandoAvaliacao);
        txtEmAvaliacao = findViewById(R.id.txtEmAvaliacao);
        txtAguardandoDestinacao = findViewById(R.id.txtAguardandoDestinacao);
        txtDestinados = findViewById(R.id.txtDestinados);
        txtSemAtividades = findViewById(R.id.txtSemAtividades);
        containerAtividades = findViewById(R.id.containerAtividadesRecentes);

        findViewById(R.id.btnCadastrarEquipamento).setOnClickListener(v ->
                startActivity(new Intent(this, CadastroEquipamentoActivity.class)));
        findViewById(R.id.cardEquipamentos).setOnClickListener(v ->
                abrirArea(R.id.navEquipamentos));
        findViewById(R.id.cardDestinacao).setOnClickListener(v ->
                abrirArea(R.id.navDestinacoes));

        AreaNavigation.configurar(this,
                findViewById(R.id.navegacaoPrincipal), R.id.navInicio);
    }

    private void abrirArea(int itemId) {
        BottomNavigationView navigation = findViewById(R.id.navegacaoPrincipal);
        navigation.setSelectedItemId(itemId);
    }

    private void atualizarPainel() {
        if (equipamentoDAO == null) {
            return;
        }
        txtTotal.setText(String.valueOf(equipamentoDAO.contarEquipamentos()));
        txtAguardandoAvaliacao.setText(String.valueOf(
                equipamentoDAO.contarEquipamentosPorSituacao(
                        EquipamentoDAO.SITUACAO_AGUARDANDO_AVALIACAO)));
        txtEmAvaliacao.setText(String.valueOf(
                equipamentoDAO.contarEquipamentosPorSituacao(
                        EquipamentoDAO.SITUACAO_EM_AVALIACAO)));
        txtAguardandoDestinacao.setText(String.valueOf(
                equipamentoDAO.contarEquipamentosPorSituacao(
                        EquipamentoDAO.SITUACAO_AGUARDANDO_DESTINACAO)));
        txtDestinados.setText(String.valueOf(
                equipamentoDAO.contarEquipamentosPorSituacao(
                        EquipamentoDAO.SITUACAO_DESTINADO)));

        ArrayList<String> atividades = equipamentoDAO.listarAtividadesRecentes(5);
        containerAtividades.removeAllViews();
        txtSemAtividades.setVisibility(atividades.isEmpty() ? View.VISIBLE : View.GONE);
        for (int i = 0; i < atividades.size(); i++) {
            TextView item = new TextView(this);
            item.setText(atividades.get(i));
            item.setTextColor(getColor(R.color.eco_text_secondary));
            item.setTextSize(14);
            item.setPadding(0, dp(8), 0, dp(8));
            containerAtividades.addView(item, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            if (i < atividades.size() - 1) {
                View divisor = new View(this);
                divisor.setBackgroundColor(getColor(R.color.eco_outline));
                containerAtividades.addView(divisor, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            }
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarPainel();
    }

    @Override
    protected void onDestroy() {
        if (equipamentoDAO != null) {
            equipamentoDAO.close();
        }
        super.onDestroy();
    }
}
