
package com.ecotech.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ecotech.app.R;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.Equipamento;

import java.util.ArrayList;

public class EquipamentosActivity extends AppCompatActivity {

    private ListView listViewEquipamentos;
    private TextView txtVazio;
    private Button btnNovoEquipamento;

    private EquipamentoDAO equipamentoDAO;
    private ArrayList<Equipamento> listaEquipamentos;
    private ArrayAdapter<Equipamento> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_equipamentos);

        // Inicialização dos componentes
        listViewEquipamentos = findViewById(R.id.listViewEquipamentos);
        txtVazio = findViewById(R.id.txtVazio);
        btnNovoEquipamento = findViewById(R.id.btnNovoEquipamento);

        // Inicialização do banco de dados
        equipamentoDAO = new EquipamentoDAO(this);

        // Configuração do botão de cadastro
        btnNovoEquipamento.setOnClickListener(v -> {
            // A tela de cadastro será implementada na próxima etapa.
        });

        // Configuração da lista
        listaEquipamentos = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listaEquipamentos
        );

        listViewEquipamentos.setAdapter(adapter);
    }

    // Carrega os equipamentos cadastrados no SQLite
    private void carregarEquipamentos() {

        listaEquipamentos.clear();
        listaEquipamentos.addAll(equipamentoDAO.listarEquipamentos());

        adapter.notifyDataSetChanged();

        if (listaEquipamentos.isEmpty()) {
            txtVazio.setVisibility(View.VISIBLE);
            listViewEquipamentos.setVisibility(View.GONE);
        } else {
            txtVazio.setVisibility(View.GONE);
            listViewEquipamentos.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (equipamentoDAO != null) {
            carregarEquipamentos();
        }
    }

    @Override
    protected void onDestroy() {

        if (equipamentoDAO != null) {
            equipamentoDAO.close();
        }

        super.onDestroy();
    }
}
