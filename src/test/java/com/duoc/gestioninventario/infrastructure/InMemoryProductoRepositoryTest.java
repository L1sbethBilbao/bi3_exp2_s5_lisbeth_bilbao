package com.duoc.gestioninventario.infrastructure;

import com.duoc.gestioninventario.domain.Producto;
import com.duoc.gestioninventario.domain.port.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryProductoRepositoryTest {

    private ProductoRepository repo;

    @BeforeEach
    void setUp() {
        repo = new InMemoryProductoRepository();
    }

    // --- Helper para crear productos válidos conforme a tu constructor ---
    private Producto p(String id, String nombre) {
        return new Producto(id, nombre, "desc " + nombre, 1000.0, 10, "General");
    }

    @Test
    @DisplayName("save + findById + existsById: persiste y recupera por id")
    void save_findById_existsById() {
        Producto a = p("A", "Libro A");
        repo.save(a);

        assertTrue(repo.existsById("A"));
        var got = repo.findById("A").orElseThrow();
        assertEquals("A", got.getId());
        assertEquals("Libro A", got.getNombre());

        List<Producto> all = repo.findAll();
        assertEquals(1, all.size());
        assertEquals("A", all.get(0).getId());
    }

    @Test
    @DisplayName("save con el mismo id sobrescribe (put semantics)")
    void save_overwrites_same_id() {
        repo.save(p("X", "Nombre 1"));
        repo.save(p("X", "Nombre 2"));

        var got = repo.findById("X").orElseThrow();
        assertEquals("Nombre 2", got.getNombre(), "Debe reflejar el último guardado");
        assertEquals(1, repo.findAll().size(), "No debe duplicar entradas");
    }

    @Test
    @DisplayName("deleteById: true si existía y lo elimina; false si no existía")
    void deleteById_behaviour() {
        repo.save(p("B", "Bici"));
        assertTrue(repo.existsById("B"));

        assertTrue(repo.deleteById("B"), "Eliminar existente => true");
        assertFalse(repo.existsById("B"));

        assertFalse(repo.deleteById("B"), "Eliminar no existente => false");
        assertTrue(repo.findById("B").isEmpty());
    }

    @Test
    @DisplayName("findById: Optional.empty cuando no existe")
    void findById_empty_when_missing() {
        assertTrue(repo.findById("NOPE").isEmpty());
        assertFalse(repo.existsById("NOPE"));
    }

    @Test
    @DisplayName("findByNombreContains: contains case-insensitive y ordenado por nombre")
    void findByNombreContains_case_insensitive_sorted_by_name() {
        repo.save(p("1", "Zapato"));
        repo.save(p("2", "Zapatilla"));
        repo.save(p("3", "Camisa"));

        // lower
        var zapa = repo.findByNombreContains("zapa");
        assertEquals(2, zapa.size());
        assertEquals(List.of("Zapatilla", "Zapato"),
                zapa.stream().map(Producto::getNombre).toList(),
                "Debe ordenar alfabéticamente por nombre");

        // upper
        var zapaUpper = repo.findByNombreContains("ZAPA");
        assertEquals(2, zapaUpper.size());

        // none
        assertTrue(repo.findByNombreContains("xxx").isEmpty());
    }

    @Test
    @DisplayName("findByNombreContains(null): retorna todos ordenados por nombre (consulta vacía)")
    void findByNombreContains_null_returns_all_sorted_by_name() {
        repo.save(p("B", "Beta"));
        repo.save(p("A", "Alfa"));
        repo.save(p("C", "Charlie"));

        var allByName = repo.findByNombreContains(null);
        assertEquals(3, allByName.size());
        assertEquals(List.of("Alfa", "Beta", "Charlie"),
                allByName.stream().map(Producto::getNombre).toList());
    }

    @Test
    @DisplayName("findAll: devuelve todos ordenados por id ascendente")
    void findAll_sorted_by_id() {
        repo.save(p("C", "Cosa"));
        repo.save(p("A", "Algo"));
        repo.save(p("B", "Barra"));

        var all = repo.findAll();
        assertEquals(List.of("A", "B", "C"),
                all.stream().map(Producto::getId).toList(),
                "Debe ordenar por id ascendente");
    }

    @Test
    @DisplayName("La lista devuelta por findAll es independiente del estado interno del repo")
    void findAll_list_independent_from_internal_map() {
        repo.save(p("A", "A"));
        repo.save(p("B", "B"));

        var snapshot = repo.findAll();
        // Modifico la lista devuelta...
        snapshot.remove(0);
        // ...pero el repo debe seguir intacto:
        assertEquals(2, repo.findAll().size(), "Modificar la lista devuelta no debe afectar el repo");
        assertTrue(repo.existsById("A"));
        assertTrue(repo.existsById("B"));
    }

    @Test
    @DisplayName("Guardar y luego mutar el objeto Producto refleja cambios (referencia compartida)")
    void save_then_mutate_producto_reflects_changes() {
        var prod = p("Z", "Zeta");
        repo.save(prod);

        prod.setNombre("Zeta 2"); // misma referencia
        var got = repo.findById("Z").orElseThrow();
        assertEquals("Zeta 2", got.getNombre(), "El repo guarda la misma instancia en memoria");
    }
}
