package com.envaplas.envacontrol.service;

import com.envaplas.envacontrol.dto.PrecioForm;
import com.envaplas.envacontrol.model.Cliente;
import com.envaplas.envacontrol.model.PrecioCliente;
import com.envaplas.envacontrol.model.Presentacion;
import com.envaplas.envacontrol.repository.ClienteRepository;
import com.envaplas.envacontrol.repository.PrecioClienteRepository;
import com.envaplas.envacontrol.repository.PresentacionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** HU-03 (precio por cliente) y HU-04 (historial). */
@Service
public class PrecioService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PrecioClienteRepository precios;
    private final ClienteRepository clientes;
    private final PresentacionRepository presentaciones;

    public PrecioService(PrecioClienteRepository precios, ClienteRepository clientes,
                         PresentacionRepository presentaciones) {
        this.precios = precios;
        this.clientes = clientes;
        this.presentaciones = presentaciones;
    }

    /**
     * CA1 y CA2: registra el precio. Si ya había uno vigente para el mismo cliente y presentación,
     * el anterior se cierra con su fecha de fin (un día antes del inicio del nuevo) y queda como histórico.
     */
    @Transactional
    public PrecioCliente registrar(PrecioForm f) {
        Cliente cliente = clientes.findById(f.getClienteId())
                .orElseThrow(() -> new ReglaNegocioException("clienteId", "El cliente no existe"));
        if (!cliente.isActivo()) {
            throw new ReglaNegocioException("clienteId", "El cliente está desactivado; no se le pueden asignar precios nuevos");
        }
        Presentacion presentacion = presentaciones.findById(f.getPresentacionId())
                .orElseThrow(() -> new ReglaNegocioException("presentacionId", "La presentación no existe"));

        BigDecimal precio = f.getPrecio().setScale(2, RoundingMode.HALF_UP);
        if (precio.signum() <= 0) {
            throw new ReglaNegocioException("precio", "El precio debe ser mayor que cero");
        }

        Optional<PrecioCliente> vigente = precios
                .findByClienteIdAndPresentacionIdAndVigenteHastaIsNull(cliente.getId(), presentacion.getId());
        if (vigente.isPresent()) {
            PrecioCliente actual = vigente.get();
            if (!f.getVigenteDesde().isAfter(actual.getVigenteDesde())) {
                throw new ReglaNegocioException("vigenteDesde",
                        "La fecha de inicio debe ser posterior a la del precio vigente (" + actual.getVigenteDesde().format(FECHA) + ")");
            }
            actual.setVigenteHasta(f.getVigenteDesde().minusDays(1));
        }

        PrecioCliente nuevo = new PrecioCliente();
        nuevo.setCliente(cliente);
        nuevo.setPresentacion(presentacion);
        nuevo.setPrecio(precio);
        nuevo.setVigenteDesde(f.getVigenteDesde());
        return precios.save(nuevo);
    }

    /** CA4: precios vigentes de un cliente, ordenados por producto y presentación. */
    @Transactional(readOnly = true)
    public List<PrecioCliente> vigentes(Long clienteId) {
        return precios.historialDeCliente(clienteId).stream()
                .filter(PrecioCliente::esVigente)
                .sorted(Comparator
                        .comparing((PrecioCliente p) -> p.getPresentacion().getProducto().getCodigo())
                        .thenComparing(p -> p.getPresentacion().getEquivalenciaUnidades()))
                .toList();
    }

    /** HU-04 CA1 y CA2: historial con filtros opcionales por producto y por rango de fechas de inicio. */
    @Transactional(readOnly = true)
    public List<PrecioCliente> historial(Long clienteId, Long productoId, LocalDate desde, LocalDate hasta) {
        return precios.historialDeCliente(clienteId).stream()
                .filter(p -> productoId == null || productoId.equals(p.getPresentacion().getProducto().getId()))
                .filter(p -> desde == null || !p.getVigenteDesde().isBefore(desde))
                .filter(p -> hasta == null || !p.getVigenteDesde().isAfter(hasta))
                .toList();
    }
}
