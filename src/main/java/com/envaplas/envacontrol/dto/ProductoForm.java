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
        f.capacidadMl = p.getCapacidadMl();
        f.material = p.getMaterial();
        f.colorTapa = p.getColorTapa();
        return f;
    }

    public TipoProducto getTipo() { return tipo; }
    public void setTipo(TipoProducto tipo) { this.tipo = tipo; }
    public Integer getCapacidadMl() { return capacidadMl; }
    public void setCapacidadMl(Integer capacidadMl) { this.capacidadMl = capacidadMl; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getColorTapa() { return colorTapa; }
    public void setColorTapa(String colorTapa) { this.colorTapa = colorTapa; }
}
