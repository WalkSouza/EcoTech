package com.ecotech.app.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ecotech.app.R;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.Equipamento;
import com.ecotech.app.navigation.InternalHeader;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CadastroEquipamentoActivity extends AppCompatActivity {

    private EditText edtNome;
    private MaterialAutoCompleteTextView edtCategoria;
    private EditText edtDescricao;
    private EditText edtQuantidade;
    private MaterialAutoCompleteTextView edtEstado;

    private Button btnSalvar;
    private Button btnCancelar;

    private TextView txtTituloCadastro;

    private EquipamentoDAO equipamentoDAO;
    private Equipamento equipamentoEdicao;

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

        txtTituloCadastro = findViewById(R.id.txtTituloCadastro);

        equipamentoDAO = new EquipamentoDAO(this);
        configurarSeletores();

        // Verifica se a tela foi aberta para edição
        if (getIntent().hasExtra("equipamento_id")) {

            long id = getIntent().getLongExtra(
                    "equipamento_id",
                    -1
            );

            carregarEquipamentoParaEdicao(id);
        }

        InternalHeader.configurar(this, txtTituloCadastro.getText().toString());

        btnSalvar.setOnClickListener(v -> salvarEquipamento());

        btnCancelar.setOnClickListener(v -> finish());
    }

    private void configurarSeletores() {
        configurarSeletor(edtCategoria, new String[]{
                "Informática", "Telefonia", "Eletrodomésticos",
                "Áudio e vídeo", "Acessórios e periféricos", "Outros"
        });
        configurarSeletor(edtEstado, new String[]{
                "Novo", "Bom", "Regular", "Danificado", "Inoperante"
        });
    }

    private void configurarSeletor(MaterialAutoCompleteTextView campo, String[] opcoes) {
        campo.setInputType(android.text.InputType.TYPE_NULL);
        campo.setKeyListener(null);
        campo.setOnClickListener(v -> campo.showDropDown());
        campo.setAdapter(new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, opcoes));
    }

    private void incluirValorLegadoSeNecessario(MaterialAutoCompleteTextView campo,
                                                 String valor, String[] oficiais) {
        if (valor == null || valor.trim().isEmpty()) return;
        for (String oficial : oficiais) {
            if (oficial.equalsIgnoreCase(valor.trim())) {
                campo.setText(valor, false);
                return;
            }
        }
        String[] opcoesComLegado = new String[oficiais.length + 1];
        System.arraycopy(oficiais, 0, opcoesComLegado, 0, oficiais.length);
        opcoesComLegado[oficiais.length] = valor;
        campo.setAdapter(new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, opcoesComLegado));
        campo.setText(valor, false);
    }

    private void carregarEquipamentoParaEdicao(long id) {

        for (Equipamento equipamento : equipamentoDAO.listarEquipamentos()) {

            if (equipamento.getId() != null
                    && equipamento.getId() == id) {

                equipamentoEdicao = equipamento;

                edtNome.setText(equipamento.getNome());
                incluirValorLegadoSeNecessario(edtCategoria, equipamento.getCategoria(), new String[]{
                        "Informática", "Telefonia", "Eletrodomésticos",
                        "Áudio e vídeo", "Acessórios e periféricos", "Outros"
                });
                edtDescricao.setText(equipamento.getDescricao());
                edtQuantidade.setText(
                        String.valueOf(equipamento.getQuantidade())
                );
                incluirValorLegadoSeNecessario(edtEstado, equipamento.getEstado(), new String[]{
                        "Novo", "Bom", "Regular", "Danificado", "Inoperante"
                });

                txtTituloCadastro.setText("Editar equipamento");
                btnSalvar.setText("Salvar alterações");

                return;
            }
        }

        Toast.makeText(
                this,
                "Equipamento não encontrado.",
                Toast.LENGTH_SHORT
        ).show();

        finish();
    }

    private void salvarEquipamento() {

        String nome = edtNome.getText().toString().trim();
        String categoria = edtCategoria.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        String quantidadeTexto = edtQuantidade.getText().toString().trim();
        String estado = edtEstado.getText().toString().trim();

        if (nome.isEmpty() || categoria.isEmpty()
                || quantidadeTexto.isEmpty()) {

            Toast.makeText(
                    this,
                    "Preencha nome, categoria e quantidade.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int quantidade;

        try {
            quantidade = Integer.parseInt(quantidadeTexto);

            if (quantidade < 0) {
                Toast.makeText(
                        this,
                        "A quantidade não pode ser negativa.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Informe uma quantidade válida.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String dataCadastro;

        if (equipamentoEdicao != null) {

            // Preserva a data original do cadastro
            dataCadastro = equipamentoEdicao.getDataCadastro();

        } else {

            dataCadastro = new SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.getDefault()
            ).format(new Date());
        }

        Equipamento equipamento = new Equipamento(
                equipamentoEdicao == null
                        ? null
                        : equipamentoEdicao.getId(),
                nome,
                categoria,
                descricao,
                quantidade,
                estado,
                dataCadastro
        );

        if (equipamentoEdicao == null) {

            long resultado = equipamentoDAO.salvarEquipamento(equipamento);

            if (resultado != -1) {

                Toast.makeText(
                        this,
                        "Equipamento cadastrado com sucesso!",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Erro ao cadastrar equipamento.",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } else {

            int resultado = equipamentoDAO.alterarEquipamento(equipamento);

            if (resultado > 0) {

                Toast.makeText(
                        this,
                        "Equipamento atualizado com sucesso!",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Erro ao atualizar equipamento.",
                        Toast.LENGTH_SHORT
                ).show();
            }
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
