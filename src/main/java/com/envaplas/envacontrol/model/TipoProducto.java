package com.envaplas.envacontrol.model;

public enum TipoProducto {
    BOTELLA("Botella"),
    TAPA("Tapa");

    private final String etiqueta;

    TipoProducto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
