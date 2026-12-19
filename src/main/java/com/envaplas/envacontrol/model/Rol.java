package com.envaplas.envacontrol.model;

/** HU-08: roles del sistema. */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    VENTAS("Ventas"),
    ALMACEN("Almacén");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
