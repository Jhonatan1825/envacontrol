package com.envaplas.envacontrol.dto;

import com.envaplas.envacontrol.model.Producto;
import com.envaplas.envacontrol.model.TipoProducto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** HU-01: formulario de producto. */
public class ProductoForm {

    @NotNull(message = "Seleccione el tipo de producto")
    private TipoProducto tipo;

    @NotNull(message = "Ingrese el stock mínimo")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Long stockMinimo = 0L;

    @Min(value = 1, message = "La capacidad debe ser mayor que cero")
    private Integer capacidadMl;

    @NotBlank(message = "El material es obligatorio")
    @Size(max = 40, message = "Máximo 40 caracteres")
    private String material;

    @Size(max = 30, message = "Máximo 30 caracteres")
    private String colorTapa;

    public static ProductoForm desde(Producto p) {
        ProductoForm f = new ProductoForm();
        f.tipo = p.getTipo();
        f.stockMinimo = p.getStockMinimo();
        f.capacidadMl = p.getCapacidadMl();
        f.material = p.getMaterial();
        f.colorTapa = p.getColorTapa();
        return f;
    }

    public Long getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Long stockMinimo) { this.stockMinimo = stockMinimo; }
    public TipoProducto getTipo() { return tipo; }
    public void setTipo(TipoProducto tipo) { this.tipo = tipo; }
    public Integer getCapacidadMl() { return capacidadMl; }
    public void setCapacidadMl(Integer capacidadMl) { this.capacidadMl = capacidadMl; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getColorTapa() { return colorTapa; }
    public void setColorTapa(String colorTapa) { this.colorTapa = colorTapa; }
}
