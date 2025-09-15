package com.duoc.gestioninventario.domain.port;

import com.duoc.gestioninventario.domain.Producto;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TCK/Contrato para ProductoRepository.
 * Crea una subclase que implemente newRepository() para ejecutar este set sobre tu implementación concreta.
 */
public abstract class ProductoRepositoryContractTest {

    protected ProductoRepository repo;

    /** Provee una instancia "limpia" de la implementación a testear. */
    protected abstract ProductoRepository newRepository();

    @BeforeEach
    void setUp() {
        repo = newRepository();
    }

    // ===== Helpers =====
    protected Producto p(String id, String nombre) {
        // Constructor real: (id, nombre, descripcion, precio, stock, categoria)
        return new Producto(id, nombre, "desc " + nombre, 1000.0, 10, "General");
    }

    // ===== Tests =====

    @Test
    @DisplayName("save: persiste y luego findById / existsById lo encuentran")
    void save_thenFindById_andExistsById() {
        Producto a = p("A", "Libro A");
        repo.save(a);

        Optional<Producto> got = repo.findById("A");
        assertTrue(got.isPresent(), "Debe existir tras save");
        assertEquals("A", got.get().getId());
        assertTrue(repo.existsById("A"));

        List<Producto> all = repo.findAll();
        assertEquals(1, all.size(), "Debe haber 1 registro");
        assertEquals("A", all.get(0).getId());
    }

    @Test
    @DisplayName("save con mismo id: reemplaza/actualiza el existente (put semantics)")
    void save_overwritesExistingId() {
        repo.save(p("X", "Nombre 1"));
        repo.save(p("X", "Nombre 2")); // se espera que prevalezca el último

        Producto got = repo.findById("X").orElseThrow();
        assertEquals("Nombre 2", got.getNombre(), "Debe reflejar la última versión guardada");
        assertEquals(1, repo.findAll().size(), "No debe duplicar entradas");
    }

    @Test
    @DisplayName("deleteById: true si existía y elimina; false si no existía")
    void deleteById_behaviour() {
        repo.save(p("B", "Bici"));
        assertTrue(repo.existsById("B"));

        assertTrue(repo.deleteById("B"), "Eliminar existente -> true");
        assertFalse(repo.existsById("B"));
        assertFalse(repo.deleteById("B"), "Eliminar de nuevo -> false");
    }

    @Test
    @DisplayName("findById: Optional.empty cuando no existe")
    void findById_emptyWhenMissing() {
        assertTrue(repo.findById("NOPE").isEmpty());
    }

    @Test
    @DisplayName("findByNombreContains: devuelve coincidencias por contains case-insensitive")
    void findByNombreContains_caseInsensitiveContains() {
        repo.save(p("1", "Zapato"));
        repo.save(p("2", "Zapatilla"));
        repo.save(p("3", "Camisa"));

        List<Producto> zapa = repo.findByNombreContains("zapa"); // lower
        assertEquals(2, zapa.size());
        assertTrue(zapa.stream().anyMatch(pr -> pr.getId().equals("1")));
        assertTrue(zapa.stream().anyMatch(pr -> pr.getId().equals("2")));

        List<Producto> upper = repo.findByNombreContains("ZAPA"); // upper
        assertEquals(2, upper.size());

        List<Producto> none = repo.findByNombreContains("xxx");
        assertTrue(none.isEmpty());
    }

    @Test
    @DisplayName("findAll: devuelve todos los guardados (sin asumir orden)")
    void findAll_returnsAll() {
        repo.save(p("A", "A"));
        repo.save(p("B", "B"));
        repo.save(p("C", "C"));

        List<Producto> all = repo.findAll();
        assertEquals(3, all.size());
        assertTrue(all.stream().anyMatch(p -> p.getId().equals("A")));
        assertTrue(all.stream().anyMatch(p -> p.getId().equals("B")));
        assertTrue(all.stream().anyMatch(p -> p.getId().equals("C")));
    }
}
