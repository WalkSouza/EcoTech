package com.ecotech.app.models;

public class GravacaoAudio {

    private final long id;
    private final Long equipamentoId;
    private final String caminho;
    private final String dataRegistro;
    private final String nomeEquipamento;

    public GravacaoAudio(long id, Long equipamentoId, String caminho,
                         String dataRegistro) {
        this(id, equipamentoId, caminho, dataRegistro, null);
    }

    public GravacaoAudio(long id, Long equipamentoId, String caminho,
                         String dataRegistro, String nomeEquipamento) {
        this.id = id;
        this.equipamentoId = equipamentoId;
        this.caminho = caminho;
        this.dataRegistro = dataRegistro;
        this.nomeEquipamento = nomeEquipamento;
    }

    public long getId() { return id; }
    public Long getEquipamentoId() { return equipamentoId; }
    public String getCaminho() { return caminho; }
    public String getDataRegistro() { return dataRegistro; }
    public String getNomeEquipamento() { return nomeEquipamento; }
}
