package com.duoc.gestioninventario.domain.port;

//lisbethBilbaoSemana4

import com.duoc.gestioninventario.domain.Producto;
import java.util.List;
import java.util.Optional;

/**
 * Define las acciones mínimas para guardar y consultar productos.
 * No dice cómo se guardan; solo qué debe poder hacerse.
 */
public interface ProductoRepository {

    void save(Producto producto);

    boolean deleteById(String id);

    Optional<Producto> findById(String id);

    List<Producto> findByNombreContains(String texto);

    List<Producto> findAll();

    boolean existsById(String id);
}