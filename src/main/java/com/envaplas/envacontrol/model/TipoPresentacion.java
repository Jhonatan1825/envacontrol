package com.envaplas.envacontrol.model;

public enum TipoPresentacion {
    UNIDAD("Unidad"),
    PAQUETE("Paquete"),
    MILLAR("Millar");

    private final String etiqueta;

    TipoPresentacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
