package com.envaplas.envacontrol.model;

public enum TipoDocumento {
    RUC("RUC"),
    DNI("DNI");

    private final String etiqueta;

    TipoDocumento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
