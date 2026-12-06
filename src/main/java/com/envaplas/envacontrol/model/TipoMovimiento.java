package com.envaplas.envacontrol.model;

public enum TipoMovimiento {
    INGRESO("Ingreso"),
    SALIDA("Salida");

    private final String etiqueta;

    TipoMovimiento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
