package com.envaplas.envacontrol.repository;

import com.envaplas.envacontrol.model.PrecioCliente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PrecioClienteRepository extends JpaRepository<PrecioCliente, Long> {

    /** HU-03 CA2 y CA4: precio vigente de un cliente para una presentación. */
    Optional<PrecioCliente> findByClienteIdAndPresentacionIdAndVigenteHastaIsNull(Long clienteId, Long presentacionId);

    /** HU-04 CA1: todos los precios del cliente (vigentes e históricos), más recientes primero. */
    @Query("select pc from PrecioCliente pc join fetch pc.presentacion pr join fetch pr.producto "
            + "where pc.cliente.id = :clienteId order by pc.vigenteDesde desc, pc.id desc")
    List<PrecioCliente> historialDeCliente(@Param("clienteId") Long clienteId);
}
