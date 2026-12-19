package com.envaplas.envacontrol.service;

import com.envaplas.envacontrol.dto.PresentacionForm;
import com.envaplas.envacontrol.dto.ProductoForm;
import com.envaplas.envacontrol.model.Presentacion;
import com.envaplas.envacontrol.model.Producto;
import com.envaplas.envacontrol.model.TipoProducto;
import com.envaplas.envacontrol.repository.PresentacionRepository;
import com.envaplas.envacontrol.repository.ProductoRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** HU-01: catálogo de productos y presentaciones. */
@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final PresentacionRepository presentaciones;

    public ProductoService(ProductoRepository productos, PresentacionRepository presentaciones) {
        this.productos = productos;
        this.presentaciones = presentaciones;
    }

    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return productos.listarConPresentaciones();
    }

    @Transactional(readOnly = true)
    public Producto obtener(Long id) {
        return productos.buscarConPresentaciones(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Presentacion> listarPresentaciones() {
        return presentaciones.listarActivasConProducto();
    }

    /** CA1: crea el producto y le asigna un código único (BOT-0001, TAP-0002...). */
    @Transactional
    public Producto crear(ProductoForm f) {
        Producto p = new Producto();
        aplicar(p, f);
        p.setCodigo("TMP-" + UUID.randomUUID().toString().substring(0, 8));
        p = productos.save(p);
        String prefijo = p.getTipo() == TipoProducto.BOTELLA ? "BOT" : "TAP";
        p.setCodigo(String.format("%s-%04d", prefijo, p.getId()));
        return p;
    }

    /** CA4: edición de datos. El código no cambia. */
    @Transactional
    public Producto actualizar(Long id, ProductoForm f) {
        Producto p = productos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
        aplicar(p, f);
        return p;
    }

    /** CA3: agrega una presentación con su equivalencia en unidades (entero mayor que cero). */
    @Transactional
    public void agregarPresentacion(Long productoId, PresentacionForm f) {
        Producto p = productos.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
        if (f.getEquivalenciaUnidades() == null || f.getEquivalenciaUnidades() <= 0) {
            throw new ReglaNegocioException("equivalenciaUnidades", "La equivalencia debe ser un entero mayor que cero");
        }
        if (presentaciones.existsByProductoIdAndTipo(productoId, f.getTipo())) {
            throw new ReglaNegocioException("tipo", "Este producto ya tiene la presentación " + f.getTipo().getEtiqueta());
        }
        Presentacion pr = new Presentacion(f.getTipo(), f.getEquivalenciaUnidades());
        p.agregarPresentacion(pr);
        presentaciones.save(pr);
    }

    private void aplicar(Producto p, ProductoForm f) {
        p.setTipo(f.getTipo());
        p.setStockMinimo(f.getStockMinimo());
        p.setMaterial(f.getMaterial().trim());
        if (f.getTipo() == TipoProducto.BOTELLA) {
            p.setCapacidadMl(f.getCapacidadMl());
            p.setColorTapa(null);
        } else {
            p.setCapacidadMl(null);
            p.setColorTapa(f.getColorTapa() == null ? null : f.getColorTapa().trim());
        }
    }
}
