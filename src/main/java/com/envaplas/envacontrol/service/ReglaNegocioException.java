package com.envaplas.envacontrol.service;

import org.springframework.validation.BindingResult;

/** Error de regla de negocio. Si indica un campo, el controlador lo muestra junto a ese campo. */
public class ReglaNegocioException extends RuntimeException {

    private final String campo;

    public ReglaNegocioException(String mensaje) {
        this(null, mensaje);
    }

    public ReglaNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }

    public void aplicarA(BindingResult result) {
        if (campo == null) {
            result.reject("regla", getMessage());
        } else {
            result.rejectValue(campo, "regla", getMessage());
        }
    }
}
