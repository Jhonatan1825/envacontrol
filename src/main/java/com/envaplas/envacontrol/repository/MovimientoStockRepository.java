package com.envaplas.envacontrol.repository;

import com.envaplas.envacontrol.model.MovimientoStock;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {

    /** Últimos movimientos, más recientes primero. */
    @Query("select m from MovimientoStock m join fetch m.producto join fetch m.presentacion "
            + "order by m.fechaHora desc, m.id desc")
    List<MovimientoStock> ultimos(Pageable pageable);

    /** Kardex de un producto: historial cronológico inverso con datos relacionados cargados. */
    @Query("select m from MovimientoStock m join fetch m.producto join fetch m.presentacion "
            + "where m.producto.id = :productoId order by m.fechaHora desc, m.id desc")
    List<MovimientoStock> kardexPorProducto(@Param("productoId") Long productoId);
}
