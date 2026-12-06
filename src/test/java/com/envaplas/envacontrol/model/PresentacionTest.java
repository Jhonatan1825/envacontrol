package com.envaplas.envacontrol.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Pruebas unitarias de reglas de HU-05 y HU-07. No necesitan base de datos. */
class PresentacionTest {

    @Test
    void ingresoDeTresPaquetesDe50SumaCientoCincuentaUnidades() {
        Presentacion paquete = new Presentacion(TipoPresentacion.PAQUETE, 50);
        assertEquals(150L, paquete.aUnidades(3));
    }

    @Test
    void cantidadCeroONegativaSeRechaza() {
        Presentacion paquete = new Presentacion(TipoPresentacion.PAQUETE, 50);
        assertThrows(IllegalArgumentException.class, () -> paquete.aUnidades(0));
        assertThrows(IllegalArgumentException.class, () -> paquete.aUnidades(-5));
    }

    @Test
    void productoEnAlertaCuandoElStockLlegaAlMinimo() {
        Producto p = new Producto();
        p.setStockMinimo(100);
        p.setStockUnidades(100);
        assertTrue(p.enAlerta());
    }
}
