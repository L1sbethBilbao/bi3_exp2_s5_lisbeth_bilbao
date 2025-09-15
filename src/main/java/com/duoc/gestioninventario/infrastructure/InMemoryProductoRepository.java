package com.duoc.gestioninventario.infrastructure;

//lisbethBilbaoSemana4

import com.duoc.gestioninventario.domain.Producto;
import com.duoc.gestioninventario.domain.port.ProductoRepository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Guarda los productos en memoria mientras el programa está corriendo.
 * Es simple y útil para pruebas y prototipos.
 */
public class InMemoryProductoRepository implements ProductoRepository {

    private final Map<String, Producto> data = new HashMap<>();

    @Override
    public void save(Producto producto) {
        data.put(producto.getId(), producto);
    }

    @Override
    public boolean deleteById(String id) {
        return data.remove(id) != null;
    }

    @Override
    public Optional<Producto> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Producto> findByNombreContains(String texto) {
        String q = texto == null ? "" : texto.toLowerCase(Locale.ROOT);
        return data.values().stream()
                .filter(p -> p.getNombre().toLowerCase(Locale.ROOT).contains(q))
                .sorted(Comparator.comparing(Producto::getNombre))
                .collect(Collectors.toList());
    }

    @Override
    public List<Producto> findAll() {
        return data.values().stream()
                .sorted(Comparator.comparing(Producto::getId))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(String id) {
        return data.containsKey(id);
    }
}