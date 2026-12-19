package com.envaplas.envacontrol.repository;

import com.envaplas.envacontrol.model.Producto;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** HU-01: listado con sus presentaciones (evita cargas perezosas en la vista). */
    @Query("select distinct p from Producto p left join fetch p.presentaciones order by p.codigo")
    List<Producto> listarConPresentaciones();

    @Query("select p from Producto p left join fetch p.presentaciones where p.id = :id")
    Optional<Producto> buscarConPresentaciones(@Param("id") Long id);

    /** HU-05: bloquea la fila mientras se actualiza el stock. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> buscarParaActualizar(@Param("id") Long id);

    /** HU-07: productos activos cuyo stock actual alcanzó su propio mínimo. */
    @Query("select p from Producto p where p.activo = true and p.stockUnidades <= p.stockMinimo "
            + "order by p.stockUnidades asc, p.codigo asc")
    List<Producto> findActivosEnAlerta();
}
