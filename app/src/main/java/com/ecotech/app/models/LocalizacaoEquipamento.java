package com.ecotech.app.models;

public class LocalizacaoEquipamento {

    private final long id;
    private final Long equipamentoId;
    private final double latitude;
    private final double longitude;
    private final float precisao;
    private final String dataRegistro;

    public LocalizacaoEquipamento(long id, Long equipamentoId, double latitude,
                                  double longitude, float precisao, String dataRegistro) {
        this.id = id;
        this.equipamentoId = equipamentoId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.precisao = precisao;
        this.dataRegistro = dataRegistro;
    }

    public long getId() { return id; }
    public Long getEquipamentoId() { return equipamentoId; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public float getPrecisao() { return precisao; }
    public String getDataRegistro() { return dataRegistro; }
}
