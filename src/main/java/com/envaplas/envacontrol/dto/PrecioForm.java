package com.envaplas.envacontrol.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** HU-03: formulario de precio por cliente y presentación. */
public class PrecioForm {

    @NotNull(message = "Seleccione el cliente")
    private Long clienteId;

    @NotNull(message = "Seleccione el producto y la presentación")
    private Long presentacionId;

    @NotNull(message = "Ingrese el precio")
    @DecimalMin(value = "0.00", inclusive = false, message = "El precio debe ser mayor que cero")
    @Digits(integer = 8, fraction = 2, message = "Use hasta 2 decimales")
    private BigDecimal precio;

    @NotNull(message = "Ingrese la fecha de inicio de vigencia")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate vigenteDesde;

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Long getPresentacionId() { return presentacionId; }
    public void setPresentacionId(Long presentacionId) { this.presentacionId = presentacionId; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public LocalDate getVigenteDesde() { return vigenteDesde; }
    public void setVigenteDesde(LocalDate vigenteDesde) { this.vigenteDesde = vigenteDesde; }
}
