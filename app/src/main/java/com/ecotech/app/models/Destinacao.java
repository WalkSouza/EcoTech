package com.ecotech.app.models;

public class Destinacao {

    private final long id;
    private final long equipamentoId;
    private final String tipo;
    private final String observacoes;
    private final String dataRegistro;

    public Destinacao(long id, long equipamentoId, String tipo,
                      String observacoes, String dataRegistro) {
        this.id = id;
        this.equipamentoId = equipamentoId;
        this.tipo = tipo;
        this.observacoes = observacoes;
        this.dataRegistro = dataRegistro;
    }

    public long getId() {
        return id;
    }

    public long getEquipamentoId() {
        return equipamentoId;
    }

    public String getTipo() {
        return tipo;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public String getDataRegistro() {
        return dataRegistro;
    }
}
