package com.ecotech.app.activities;

import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ecotech.app.R;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.Destinacao;
import com.ecotech.app.models.Equipamento;
import com.ecotech.app.navigation.AreaNavigation;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DestinacaoActivity extends AppCompatActivity {

    private MaterialAutoCompleteTextView autoEquipamento;
    private MaterialAutoCompleteTextView autoTipoDestinacao;
    private TextInputEditText edtObservacoes;
    private TextView txtSemEquipamentos;
    private View cardEquipamentoSelecionado;
    private View cardRegistrarDestinacao;
    private View cardHistorico;
    private View btnIniciarAvaliacao;
    private View btnConcluirAvaliacao;
    private View txtAguardandoDestinacao;
    private View txtDestinado;
    private TextView txtNomeEquipamento;
    private TextView txtCategoriaEquipamento;
    private TextView txtSituacaoEquipamento;
    private TextView txtHistoricoVazio;
    private LinearLayout containerHistorico;

    private EquipamentoDAO equipamentoDAO;
    private ArrayList<Equipamento> equipamentos = new ArrayList<>();
    private Equipamento equipamentoSelecionado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_destinacao);

        equipamentoDAO = new EquipamentoDAO(this);
        AreaNavigation.configurar(this,
                findViewById(R.id.navegacaoPrincipal), R.id.navDestinacoes);
        vincularViews();
        configurarOpcoesDestinacao();
        configurarAcoes();
        long idInicial = getIntent().getLongExtra("equipamento_id", -1L);
        carregarEquipamentos(idInicial > 0 ? idInicial : null);
    }

    private void vincularViews() {
        autoEquipamento = findViewById(R.id.autoEquipamento);
        autoTipoDestinacao = findViewById(R.id.autoTipoDestinacao);
        edtObservacoes = findViewById(R.id.edtObservacoes);
        txtSemEquipamentos = findViewById(R.id.txtSemEquipamentos);
        cardEquipamentoSelecionado = findViewById(R.id.cardEquipamentoSelecionado);
        cardRegistrarDestinacao = findViewById(R.id.cardRegistrarDestinacao);
        cardHistorico = findViewById(R.id.cardHistorico);
        btnIniciarAvaliacao = findViewById(R.id.btnIniciarAvaliacao);
        btnConcluirAvaliacao = findViewById(R.id.btnConcluirAvaliacao);
        txtAguardandoDestinacao = findViewById(R.id.txtAguardandoDestinacao);
        txtDestinado = findViewById(R.id.txtDestinado);
        txtNomeEquipamento = findViewById(R.id.txtNomeEquipamento);
        txtCategoriaEquipamento = findViewById(R.id.txtCategoriaEquipamento);
        txtSituacaoEquipamento = findViewById(R.id.txtSituacaoEquipamento);
        txtHistoricoVazio = findViewById(R.id.txtHistoricoVazio);
        containerHistorico = findViewById(R.id.containerHistorico);
    }

    private void configurarOpcoesDestinacao() {
        String[] tipos = {
                EquipamentoDAO.DESTINACAO_REUTILIZACAO,
                EquipamentoDAO.DESTINACAO_REPARO,
                EquipamentoDAO.DESTINACAO_RECICLAGEM,
                EquipamentoDAO.DESTINACAO_DESCARTE_ADEQUADO
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, tipos);
        autoTipoDestinacao.setAdapter(adapter);
        autoTipoDestinacao.setOnClickListener(v -> autoTipoDestinacao.showDropDown());
    }

    private void configurarAcoes() {
        autoEquipamento.setOnClickListener(v -> autoEquipamento.showDropDown());
        autoEquipamento.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < equipamentos.size()) {
                equipamentoSelecionado = equipamentos.get(position);
                autoTipoDestinacao.setText("", false);
                edtObservacoes.setText("");
                atualizarEquipamentoSelecionado();
            }
        });

        findViewById(R.id.btnIniciarAvaliacao).setOnClickListener(v ->
                avancarSituacao(EquipamentoDAO.SITUACAO_EM_AVALIACAO,
                        "Avaliação iniciada."));
        findViewById(R.id.btnConcluirAvaliacao).setOnClickListener(v ->
                avancarSituacao(EquipamentoDAO.SITUACAO_AGUARDANDO_DESTINACAO,
                        "Avaliação concluída. Registre a destinação."));
        findViewById(R.id.btnSalvarDestinacao).setOnClickListener(v -> salvarDestinacao());
    }

    private void carregarEquipamentos(Long equipamentoIdSelecionado) {
        equipamentos = equipamentoDAO.listarEquipamentos();
        ArrayList<String> nomes = new ArrayList<>();
        for (Equipamento equipamento : equipamentos) {
            nomes.add(equipamento.getNome() + " · " + equipamento.getCategoria());
        }
        autoEquipamento.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, nomes));
        txtSemEquipamentos.setVisibility(equipamentos.isEmpty() ? View.VISIBLE : View.GONE);

        equipamentoSelecionado = null;
        if (equipamentoIdSelecionado != null) {
            for (int i = 0; i < equipamentos.size(); i++) {
                Equipamento equipamento = equipamentos.get(i);
                if (equipamento.getId() != null
                        && equipamento.getId().longValue() == equipamentoIdSelecionado) {
                    equipamentoSelecionado = equipamento;
                    autoEquipamento.setText(nomes.get(i), false);
                    break;
                }
            }
        } else {
            autoEquipamento.setText("", false);
        }
        atualizarEquipamentoSelecionado();
    }

    private void atualizarEquipamentoSelecionado() {
        if (equipamentoSelecionado == null) {
            cardEquipamentoSelecionado.setVisibility(View.GONE);
            cardRegistrarDestinacao.setVisibility(View.GONE);
            cardHistorico.setVisibility(View.GONE);
            return;
        }

        cardEquipamentoSelecionado.setVisibility(View.VISIBLE);
        cardHistorico.setVisibility(View.VISIBLE);
        txtNomeEquipamento.setText(equipamentoSelecionado.getNome());
        txtCategoriaEquipamento.setText("Categoria: " + equipamentoSelecionado.getCategoria());
        String situacao = equipamentoSelecionado.getSituacao();
        txtSituacaoEquipamento.setText("Situação: " + situacao);

        boolean aguardandoAvaliacao = EquipamentoDAO.SITUACAO_AGUARDANDO_AVALIACAO.equals(situacao);
        boolean emAvaliacao = EquipamentoDAO.SITUACAO_EM_AVALIACAO.equals(situacao);
        boolean aguardandoDestinacao = EquipamentoDAO.SITUACAO_AGUARDANDO_DESTINACAO.equals(situacao);
        boolean destinado = EquipamentoDAO.SITUACAO_DESTINADO.equals(situacao);

        btnIniciarAvaliacao.setVisibility(aguardandoAvaliacao ? View.VISIBLE : View.GONE);
        btnConcluirAvaliacao.setVisibility(emAvaliacao ? View.VISIBLE : View.GONE);
        txtAguardandoDestinacao.setVisibility(aguardandoDestinacao ? View.VISIBLE : View.GONE);
        txtDestinado.setVisibility(destinado ? View.VISIBLE : View.GONE);
        cardRegistrarDestinacao.setVisibility(aguardandoDestinacao ? View.VISIBLE : View.GONE);
        carregarHistorico(equipamentoSelecionado.getId());
    }

    private void avancarSituacao(String novaSituacao, String mensagemSucesso) {
        if (equipamentoSelecionado == null || equipamentoSelecionado.getId() == null) {
            Toast.makeText(this, "Selecione um equipamento.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (equipamentoDAO.avancarSituacao(equipamentoSelecionado.getId(), novaSituacao)) {
            Toast.makeText(this, mensagemSucesso, Toast.LENGTH_SHORT).show();
            carregarEquipamentos(equipamentoSelecionado.getId());
        } else {
            Toast.makeText(this, "A situação mudou. Atualize a seleção e tente novamente.",
                    Toast.LENGTH_LONG).show();
            carregarEquipamentos(equipamentoSelecionado.getId());
        }
    }

    private void salvarDestinacao() {
        if (equipamentoSelecionado == null || equipamentoSelecionado.getId() == null) {
            Toast.makeText(this, "Selecione um equipamento antes de registrar.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String tipo = autoTipoDestinacao.getText().toString().trim();
        if (tipo.isEmpty()) {
            autoTipoDestinacao.setError("Selecione o tipo de destinação.");
            return;
        }

        String observacoes = edtObservacoes.getText() == null
                ? "" : edtObservacoes.getText().toString().trim();
        String dataRegistro = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                Locale.getDefault()).format(new Date());

        try {
            long id = equipamentoDAO.registrarDestinacao(
                    equipamentoSelecionado.getId(), tipo, observacoes, dataRegistro);
            if (id > 0) {
                Toast.makeText(this, "Destinação registrada com sucesso.",
                        Toast.LENGTH_SHORT).show();
                autoTipoDestinacao.setText("", false);
                edtObservacoes.setText("");
                carregarEquipamentos(equipamentoSelecionado.getId());
            } else {
                Toast.makeText(this,
                        "Não foi possível registrar. Verifique a situação do equipamento.",
                        Toast.LENGTH_LONG).show();
                carregarEquipamentos(equipamentoSelecionado.getId());
            }
        } catch (SQLiteException e) {
            Toast.makeText(this, "Erro ao salvar a destinação. Tente novamente.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void carregarHistorico(long equipamentoId) {
        ArrayList<Destinacao> destinacoes = equipamentoDAO.listarDestinacoes(equipamentoId);
        containerHistorico.removeAllViews();
        txtHistoricoVazio.setVisibility(destinacoes.isEmpty() ? View.VISIBLE : View.GONE);

        for (Destinacao destinacao : destinacoes) {
            MaterialCardView card = new MaterialCardView(this);
            card.setCardBackgroundColor(getColor(R.color.eco_surface_muted));
            card.setCardElevation(0);
            card.setRadius(dp(14));
            card.setStrokeColor(getColor(R.color.eco_outline));
            card.setStrokeWidth(dp(1));

            TextView texto = new TextView(this);
            texto.setText(destinacao.getTipo() + "\nRegistrada em "
                    + destinacao.getDataRegistro()
                    + (destinacao.getObservacoes() == null
                    || destinacao.getObservacoes().trim().isEmpty()
                    ? "" : "\n" + destinacao.getObservacoes()));
            texto.setTextColor(getColor(R.color.eco_text_primary));
            texto.setTextSize(14);
            texto.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.addView(texto);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(9);
            containerHistorico.addView(card, params);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        if (equipamentoDAO != null) {
            equipamentoDAO.close();
        }
        super.onDestroy();
    }
}
