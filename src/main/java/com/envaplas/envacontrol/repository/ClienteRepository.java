package com.envaplas.envacontrol.repository;

import com.envaplas.envacontrol.model.Cliente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByNumeroDocumentoAndIdNot(String numeroDocumento, Long id);

    List<Cliente> findAllByOrderByNombreAsc();

    List<Cliente> findByActivoTrueOrderByNombreAsc();

    /** HU-02 CA3: búsqueda por nombre o documento. */
    List<Cliente> findByNombreContainingIgnoreCaseOrNumeroDocumentoContainingOrderByNombreAsc(String nombre, String documento);
}
