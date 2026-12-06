package com.envaplas.envacontrol.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.envaplas.envacontrol.dto.PrecioForm;
import com.envaplas.envacontrol.model.Cliente;
import com.envaplas.envacontrol.model.PrecioCliente;
import com.envaplas.envacontrol.model.Presentacion;
import com.envaplas.envacontrol.model.TipoPresentacion;
import com.envaplas.envacontrol.repository.ClienteRepository;
import com.envaplas.envacontrol.repository.PrecioClienteRepository;
import com.envaplas.envacontrol.repository.PresentacionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** Caso CP-04 (HU-03 CA2): un precio nuevo cierra el anterior. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PrecioServiceTest {

    @Mock
    PrecioClienteRepository precios;
    @Mock
    ClienteRepository clientes;
    @Mock
    PresentacionRepository presentaciones;
    @InjectMocks
    PrecioService service;

    private PrecioCliente actual;

    @BeforeEach
    void preparar() {
        when(clientes.findById(1L)).thenReturn(Optional.of(new Cliente()));
        when(presentaciones.findById(2L)).thenReturn(Optional.of(new Presentacion(TipoPresentacion.PAQUETE, 50)));
        when(precios.save(any(PrecioCliente.class))).thenAnswer(i -> i.getArgument(0));
        actual = new PrecioCliente();
        actual.setPrecio(new BigDecimal("45.00"));
        actual.setVigenteDesde(LocalDate.of(2026, 12, 1));
        when(precios.findByClienteIdAndPresentacionIdAndVigenteHastaIsNull(any(), any())).thenReturn(Optional.of(actual));
    }

    private PrecioForm form(String precio, LocalDate desde) {
        PrecioForm f = new PrecioForm();
        f.setClienteId(1L);
        f.setPresentacionId(2L);
        f.setPrecio(new BigDecimal(precio));
        f.setVigenteDesde(desde);
        return f;
    }

    @Test
    void precioNuevoQuedaVigenteYElAnteriorSeCierra() {
        PrecioCliente nuevo = service.registrar(form("48.00", LocalDate.of(2026, 12, 4)));
        assertTrue(nuevo.esVigente());
        assertEquals(new BigDecimal("48.00"), nuevo.getPrecio());
        assertEquals(LocalDate.of(2026, 12, 3), actual.getVigenteHasta());
    }

    @Test
    void fechaAnteriorALaDelPrecioVigenteSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> service.registrar(form("48.00", LocalDate.of(2026, 11, 30))));
    }

    @Test
    void precioCeroSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> service.registrar(form("0.00", LocalDate.of(2026, 12, 4))));
    }
}
