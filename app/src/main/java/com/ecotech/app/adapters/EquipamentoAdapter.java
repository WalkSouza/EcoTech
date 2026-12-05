package com.ecotech.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.ecotech.app.R;
import com.ecotech.app.models.Equipamento;

import java.util.ArrayList;

public class EquipamentoAdapter extends ArrayAdapter<Equipamento> {

    private final Context context;
    private final ArrayList<Equipamento> equipamentos;

    public EquipamentoAdapter(Context context,
                              ArrayList<Equipamento> equipamentos) {
        super(context, 0, equipamentos);
        this.context = context;
        this.equipamentos = equipamentos;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_equipamento, parent, false);
        }

        Equipamento equipamento = equipamentos.get(position);

        TextView txtNome = convertView.findViewById(
                R.id.txtNomeEquipamento);

        TextView txtCategoria = convertView.findViewById(
                R.id.txtCategoriaEquipamento);

        TextView txtQuantidade = convertView.findViewById(
                R.id.txtQuantidadeEquipamento);

        TextView txtEstado = convertView.findViewById(
                R.id.txtEstadoEquipamento);
        TextView txtBadgeDemonstracao = convertView.findViewById(
                R.id.txtBadgeDemonstracao);
        android.widget.ImageView imgIlustracao = convertView.findViewById(
                R.id.imgIlustracaoDemo);

        txtNome.setText(equipamento.getNome());

        txtCategoria.setText("Categoria: "
                + equipamento.getCategoria());

        txtQuantidade.setText("Quantidade: "
                + equipamento.getQuantidade());

        txtEstado.setText("Estado: "
                + equipamento.getEstado());

        int ilustracao = DemoEquipamentoVisual.drawable(equipamento);
        boolean demonstracao = ilustracao != 0;
        txtBadgeDemonstracao.setVisibility(demonstracao ? View.VISIBLE : View.GONE);
        imgIlustracao.setVisibility(demonstracao ? View.VISIBLE : View.GONE);
        if (demonstracao) {
            imgIlustracao.setImageResource(ilustracao);
            imgIlustracao.setContentDescription(
                    "Ilustração de referência para " + equipamento.getNome());
        } else {
            imgIlustracao.setImageDrawable(null);
            imgIlustracao.setContentDescription(null);
        }

        return convertView;
    }
}
