package com.ecotech.app.models;

public class Fotografia {

    private long id;
    private Long equipamentoId;
    private String caminho;
    private String dataCaptura;
    private String nomeEquipamento;

    public Fotografia(long id, Long equipamentoId, String caminho,
                      String dataCaptura, String nomeEquipamento) {
        this.id = id;
        this.equipamentoId = equipamentoId;
        this.caminho = caminho;
        this.dataCaptura = dataCaptura;
        this.nomeEquipamento = nomeEquipamento;
    }

    public long getId() {
        return id;
    }

    public Long getEquipamentoId() {
        return equipamentoId;
    }

    public String getCaminho() {
        return caminho;
    }

    public String getDataCaptura() {
        return dataCaptura;
    }

    public String getNomeEquipamento() {
        return nomeEquipamento;
    }

    @Override
    public String toString() {
        String equipamento = nomeEquipamento == null
                || nomeEquipamento.trim().isEmpty()
                ? "Sem equipamento"
                : nomeEquipamento;
        return dataCaptura + " - " + equipamento;
    }
}
