package com.envaplas.envacontrol.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** HU-06: formulario para registrar una salida de almacén. */
public class SalidaForm {
    @NotNull(message = "Seleccione el producto y la presentación")
    private Long presentacionId;

    @NotNull(message = "Ingrese la cantidad")
    @Min(value = 1, message = "La cantidad debe ser un entero mayor que cero")
    private Integer cantidad;

    @Size(max = 200, message = "Máximo 200 caracteres")
    private String observacion;

    public Long getPresentacionId() { return presentacionId; }
    public void setPresentacionId(Long presentacionId) { this.presentacionId = presentacionId; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
