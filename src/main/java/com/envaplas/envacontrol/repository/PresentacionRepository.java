package com.envaplas.envacontrol.repository;

import com.envaplas.envacontrol.model.Presentacion;
import com.envaplas.envacontrol.model.TipoPresentacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PresentacionRepository extends JpaRepository<Presentacion, Long> {

    List<Presentacion> findByProductoId(Long productoId);

    boolean existsByProductoIdAndTipo(Long productoId, TipoPresentacion tipo);

    /** Opciones para listas desplegables de precios e ingresos. */
    @Query("select p from Presentacion p join fetch p.producto pr where pr.activo = true "
            + "order by pr.codigo, p.equivalenciaUnidades")
    List<Presentacion> listarActivasConProducto();

    @Query("select p from Presentacion p join fetch p.producto where p.id = :id")
    Optional<Presentacion> buscarConProducto(@Param("id") Long id);
}
