package com.envaplas.envacontrol.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.envaplas.envacontrol.dto.IngresoForm;
import com.envaplas.envacontrol.dto.SalidaForm;
import com.envaplas.envacontrol.model.MovimientoStock;
import com.envaplas.envacontrol.model.Presentacion;
import com.envaplas.envacontrol.model.Producto;
import com.envaplas.envacontrol.model.TipoMovimiento;
import com.envaplas.envacontrol.model.TipoPresentacion;
import com.envaplas.envacontrol.repository.MovimientoStockRepository;
import com.envaplas.envacontrol.repository.PresentacionRepository;
import com.envaplas.envacontrol.repository.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** Casos CP-05 y CP-06 (HU-05 CA1 y CA3). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InventarioServiceTest {

    @Mock
    ProductoRepository productos;
    @Mock
    PresentacionRepository presentaciones;
    @Mock
    MovimientoStockRepository movimientos;
    @InjectMocks
    InventarioService service;

    private Producto producto;

    @BeforeEach
    void preparar() {
        producto = new Producto();
        producto.setStockUnidades(100);
        Presentacion paquete = new Presentacion(TipoPresentacion.PAQUETE, 50);
        producto.agregarPresentacion(paquete);
        when(presentaciones.buscarConProducto(1L)).thenReturn(Optional.of(paquete));
        when(productos.buscarParaActualizar(any())).thenReturn(Optional.of(producto));
        when(movimientos.save(any(MovimientoStock.class))).thenAnswer(i -> i.getArgument(0));
    }

    private IngresoForm form(Integer cantidad) {
        IngresoForm f = new IngresoForm();
        f.setPresentacionId(1L);
        f.setCantidad(cantidad);
        return f;
    }

    @Test
    void tresPaquetesDe50SumanCientoCincuentaUnidadesAlStock() {
        MovimientoStock m = service.registrarIngreso(form(3));
        assertEquals(250L, producto.getStockUnidades());
        assertEquals(150L, m.getUnidades());
        assertEquals(250L, m.getStockResultante());
        assertEquals(TipoMovimiento.INGRESO, m.getTipo());
    }

    @Test
    void salidaDescuentaUnidadesYRegistraTipoSalida() {
        SalidaForm f = new SalidaForm();
        f.setPresentacionId(1L);
        f.setCantidad(1);
        MovimientoStock m = service.registrarSalida(f);
        assertEquals(50L, producto.getStockUnidades());
        assertEquals(50L, m.getUnidades());
        assertEquals(50L, m.getStockResultante());
        assertEquals(TipoMovimiento.SALIDA, m.getTipo());
    }

    @Test
    void salidaConStockInsuficienteSeRechazaSinModificarElStock() {
        SalidaForm f = new SalidaForm();
        f.setPresentacionId(1L);
        f.setCantidad(3);
        assertThrows(ReglaNegocioException.class, () -> service.registrarSalida(f));
        assertEquals(100L, producto.getStockUnidades());
    }

    @Test
    void cantidadCeroONegativaSeRechazaYNoCambiaElStock() {
        assertThrows(ReglaNegocioException.class, () -> service.registrarIngreso(form(0)));
        assertThrows(ReglaNegocioException.class, () -> service.registrarIngreso(form(-5)));
        assertEquals(100L, producto.getStockUnidades());
    }
}
