package com.envaplas.envacontrol.model;

import jakarta.persistence.*;

/** HU-01. Forma de venta de un producto (unidad, paquete o millar) con su equivalencia en unidades. */
@Entity
@Table(name = "presentacion")
public class Presentacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoPresentacion tipo;

    @Column(nullable = false)
    private int equivalenciaUnidades;

    public Presentacion() { }

    public Presentacion(TipoPresentacion tipo, int equivalenciaUnidades) {
        this.tipo = tipo;
        this.equivalenciaUnidades = equivalenciaUnidades;
    }

    /** HU-05 CA1: cantidad en esta presentacion convertida a unidades. */
    public long aUnidades(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser un entero mayor que cero");
        }
        return (long) cantidad * equivalenciaUnidades;
    }

    /** Ejemplo: "Paquete (50 u)". */
    public String getEtiqueta() {
        return tipo.getEtiqueta() + " (" + equivalenciaUnidades + " u)";
    }

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public TipoPresentacion getTipo() { return tipo; }
    public void setTipo(TipoPresentacion tipo) { this.tipo = tipo; }
    public int getEquivalenciaUnidades() { return equivalenciaUnidades; }
    public void setEquivalenciaUnidades(int equivalenciaUnidades) { this.equivalenciaUnidades = equivalenciaUnidades; }
}
