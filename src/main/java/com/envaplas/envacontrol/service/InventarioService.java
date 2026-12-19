package com.envaplas.envacontrol.service;

import com.envaplas.envacontrol.dto.IngresoForm;
import com.envaplas.envacontrol.model.MovimientoStock;
import com.envaplas.envacontrol.model.Presentacion;
import com.envaplas.envacontrol.model.Producto;
import com.envaplas.envacontrol.model.TipoMovimiento;
import com.envaplas.envacontrol.repository.MovimientoStockRepository;
import com.envaplas.envacontrol.repository.PresentacionRepository;
import com.envaplas.envacontrol.repository.ProductoRepository;
import java.util.List;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** HU-05: ingresos de producción. (Salidas y kardex llegan con HU-06.) */
@Service
public class InventarioService {

    private final ProductoRepository productos;
    private final PresentacionRepository presentaciones;
    private final MovimientoStockRepository movimientos;

    public InventarioService(ProductoRepository productos, PresentacionRepository presentaciones,
                             MovimientoStockRepository movimientos) {
        this.productos = productos;
        this.presentaciones = presentaciones;
        this.movimientos = movimientos;
    }

    /**
     * CA1 y CA2: suma al stock la cantidad por la equivalencia de la presentación y deja el movimiento
     * con fecha, producto, presentación y cantidad.
     */
    @Transactional
    public MovimientoStock registrarIngreso(IngresoForm f) {
        Presentacion presentacion = presentaciones.buscarConProducto(f.getPresentacionId())
                .orElseThrow(() -> new ReglaNegocioException("presentacionId", "La presentación no existe"));
        Producto producto = productos.buscarParaActualizar(presentacion.getProducto().getId())
                .orElseThrow(() -> new ReglaNegocioException("presentacionId", "El producto no existe"));
        if (!producto.isActivo()) {
            throw new ReglaNegocioException("presentacionId", "El producto está inactivo");
        }

        long unidades;
        try {
            unidades = presentacion.aUnidades(f.getCantidad());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ReglaNegocioException("cantidad", "La cantidad debe ser un entero mayor que cero");
        }

        producto.setStockUnidades(producto.getStockUnidades() + unidades);

        MovimientoStock m = new MovimientoStock();
        m.setProducto(producto);
        m.setPresentacion(presentacion);
        m.setTipo(TipoMovimiento.INGRESO);
        m.setCantidad(f.getCantidad());
        m.setUnidades(unidades);
        m.setStockResultante(producto.getStockUnidades());
        String obs = f.getObservacion();
        m.setObservacion(obs == null || obs.isBlank() ? null : obs.trim());
        m.setUsuario(usuarioActual());
        return movimientos.save(m);
    }

    /** HU-08: nombre del usuario con sesión iniciada; null si no hay sesión (por ejemplo, en pruebas unitarias). */
    private String usuarioActual() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || a instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return a.getName();
    }

    @Transactional(readOnly = true)
    public List<MovimientoStock> ultimosMovimientos(int cantidad) {
        return movimientos.ultimos(PageRequest.of(0, cantidad));
    }
}
