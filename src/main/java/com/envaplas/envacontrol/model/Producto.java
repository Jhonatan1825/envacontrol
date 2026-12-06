package com.envaplas.envacontrol.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** HU-01. Botella o tapa del catalogo. El stock se guarda en unidades. */
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoProducto tipo;

    private Integer capacidadMl;

    @Column(nullable = false, length = 40)
    private String material;

    @Column(length = 30)
    private String colorTapa;

    @Column(nullable = false)
    private long stockMinimo = 0;

    @Column(nullable = false)
    private long stockUnidades = 0;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(nullable = false, updatable = false, insertable = false)
    private LocalDateTime creadoEn;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("equivalenciaUnidades ASC")
    private List<Presentacion> presentaciones = new ArrayList<>();

    public void agregarPresentacion(Presentacion p) {
        p.setProducto(this);
        presentaciones.add(p);
    }

    /** HU-07: stock en unidades en o por debajo del minimo. */
    public boolean enAlerta() {
        return stockUnidades <= stockMinimo;
    }

    /** Texto corto para listados: "Botella PET 500 ml" o "Tapa Polipropileno Rojo". */
    public String getDescripcion() {
        if (tipo == TipoProducto.BOTELLA) {
            return "Botella " + material + (capacidadMl != null ? " " + capacidadMl + " ml" : "");
        }
        return "Tapa " + material + (colorTapa != null && !colorTapa.isBlank() ? " " + colorTapa : "");
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public TipoProducto getTipo() { return tipo; }
    public void setTipo(TipoProducto tipo) { this.tipo = tipo; }
    public Integer getCapacidadMl() { return capacidadMl; }
    public void setCapacidadMl(Integer capacidadMl) { this.capacidadMl = capacidadMl; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getColorTapa() { return colorTapa; }
    public void setColorTapa(String colorTapa) { this.colorTapa = colorTapa; }
    public long getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(long stockMinimo) { this.stockMinimo = stockMinimo; }
    public long getStockUnidades() { return stockUnidades; }
    public void setStockUnidades(long stockUnidades) { this.stockUnidades = stockUnidades; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public List<Presentacion> getPresentaciones() { return presentaciones; }
}
