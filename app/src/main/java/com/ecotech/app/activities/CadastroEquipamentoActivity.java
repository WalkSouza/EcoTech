package com.ecotech.app.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ecotech.app.R;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.Equipamento;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CadastroEquipamentoActivity extends AppCompatActivity {

    private EditText edtNome;
    private EditText edtCategoria;
    private EditText edtDescricao;
    private EditText edtQuantidade;
    private EditText edtEstado;

    private Button btnSalvar;
    private Button btnCancelar;

    private EquipamentoDAO equipamentoDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_equipamento);

        edtNome = findViewById(R.id.edtNome);
        edtCategoria = findViewById(R.id.edtCategoria);
        edtDescricao = findViewById(R.id.edtDescricao);
        edtQuantidade = findViewById(R.id.edtQuantidade);
        edtEstado = findViewById(R.id.edtEstado);

        btnSalvar = findViewById(R.id.btnSalvar);
        btnCancelar = findViewById(R.id.btnCancelar);

        equipamentoDAO = new EquipamentoDAO(this);

        btnSalvar.setOnClickListener(v -> salvarEquipamento());

        btnCancelar.setOnClickListener(v -> finish());
    }

    private void salvarEquipamento() {

        String nome = edtNome.getText().toString().trim();
        String categoria = edtCategoria.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        String quantidadeTexto = edtQuantidade.getText().toString().trim();
        String estado = edtEstado.getText().toString().trim();

        if (nome.isEmpty() || categoria.isEmpty()
                || quantidadeTexto.isEmpty()) {

            Toast.makeText(this,
                    "Preencha nome, categoria e quantidade.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int quantidade;

        try {
            quantidade = Integer.parseInt(quantidadeTexto);

            if (quantidade < 0) {
                Toast.makeText(this,
                        "A quantidade não pode ser negativa.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Informe uma quantidade válida.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String dataCadastro = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date());

        Equipamento equipamento = new Equipamento(
                null,
                nome,
                categoria,
                descricao,
                quantidade,
                estado,
                dataCadastro
        );

        long resultado = equipamentoDAO.salvarEquipamento(equipamento);

        if (resultado != -1) {
            Toast.makeText(this,
                    "Equipamento cadastrado com sucesso!",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {
            Toast.makeText(this,
                    "Erro ao cadastrar equipamento.",
                    Toast.LENGTH_SHORT).show();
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