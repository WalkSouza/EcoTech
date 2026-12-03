package com.ecotech.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.ecotech.app.R;
import com.ecotech.app.adapters.EquipamentoAdapter;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.Equipamento;

import java.util.ArrayList;

public class EquipamentosActivity extends AppCompatActivity {

    private ListView listViewEquipamentos;
    private TextView txtVazio;
    private Button btnNovoEquipamento;

    private EquipamentoDAO equipamentoDAO;
    private ArrayList<Equipamento> listaEquipamentos;
    private EquipamentoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_equipamentos);

        listViewEquipamentos = findViewById(R.id.listViewEquipamentos);
        txtVazio = findViewById(R.id.txtVazio);
        btnNovoEquipamento = findViewById(R.id.btnNovoEquipamento);

        equipamentoDAO = new EquipamentoDAO(this);
        listaEquipamentos = new ArrayList<>();

        adapter = new EquipamentoAdapter(this, listaEquipamentos);
        listViewEquipamentos.setAdapter(adapter);

        btnNovoEquipamento.setOnClickListener(v -> {
            Intent intent = new Intent(
                    EquipamentosActivity.this,
                    CadastroEquipamentoActivity.class
            );
            startActivity(intent);
        });

        // Toque simples: editar equipamento
        listViewEquipamentos.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Equipamento equipamento =
                            listaEquipamentos.get(position);

                    Intent intent = new Intent(
                            EquipamentosActivity.this,
                            CadastroEquipamentoActivity.class
                    );

                    intent.putExtra(
                            "equipamento_id",
                            equipamento.getId()
                    );

                    startActivity(intent);
                }
        );

        // Toque longo: excluir equipamento
        listViewEquipamentos.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    Equipamento equipamento =
                            listaEquipamentos.get(position);

                    confirmarExclusao(equipamento);

                    return true;
                }
        );
    }

    private void carregarEquipamentos() {

        listaEquipamentos.clear();
        listaEquipamentos.addAll(
                equipamentoDAO.listarEquipamentos()
        );

        adapter.notifyDataSetChanged();

        if (listaEquipamentos.isEmpty()) {
            txtVazio.setVisibility(View.VISIBLE);
            listViewEquipamentos.setVisibility(View.GONE);
        } else {
            txtVazio.setVisibility(View.GONE);
            listViewEquipamentos.setVisibility(View.VISIBLE);
        }
    }

    private void confirmarExclusao(Equipamento equipamento) {

        new AlertDialog.Builder(this)
                .setTitle("Excluir equipamento")
                .setMessage(
                        "Deseja realmente excluir o equipamento \""
                                + equipamento.getNome() + "\"?"
                )
                .setPositiveButton("Excluir", (dialog, which) -> {

                    int resultado = equipamentoDAO.deletarEquipamento(
                            equipamento.getId()
                    );

                    if (resultado > 0) {
                        Toast.makeText(
                                this,
                                "Equipamento excluído com sucesso!",
                                Toast.LENGTH_SHORT
                        ).show();

                        carregarEquipamentos();

                    } else {
                        Toast.makeText(
                                this,
                                "Não foi possível excluir o equipamento.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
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
