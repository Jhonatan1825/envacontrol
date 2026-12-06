package com.envaplas.envacontrol.dto;

import com.envaplas.envacontrol.model.TipoPresentacion;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** HU-01 CA3: presentación con su equivalencia en unidades (entero mayor que cero). */
public class PresentacionForm {

    @NotNull(message = "Seleccione la presentación")
    private TipoPresentacion tipo;

    @NotNull(message = "Ingrese la equivalencia en unidades")
    @Min(value = 1, message = "La equivalencia debe ser un entero mayor que cero")
    private Integer equivalenciaUnidades;

    public TipoPresentacion getTipo() { return tipo; }
    public void setTipo(TipoPresentacion tipo) { this.tipo = tipo; }
    public Integer getEquivalenciaUnidades() { return equivalenciaUnidades; }
    public void setEquivalenciaUnidades(Integer equivalenciaUnidades) { this.equivalenciaUnidades = equivalenciaUnidades; }
}
