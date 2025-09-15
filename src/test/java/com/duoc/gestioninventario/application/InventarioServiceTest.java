package com.duoc.gestioninventario.application;

//lisbethBilbaoSemana4

import com.duoc.gestioninventario.domain.Producto;
import com.duoc.gestioninventario.infrastructure.InMemoryProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para InventarioService.
 * Se valida la lógica de negocio como agregar productos,
 * registrar ventas e informes del inventario.
 */
class InventarioServiceTest {

    private InventarioService service;

    /**
     * Se ejecuta antes de cada prueba para iniciar
     * un inventario vacío en memoria.
     */
    @BeforeEach
    void setup() {
        service = new InventarioService(new InMemoryProductoRepository());
    }

    /**
     * Verifica que al agregar un producto se genere
     * un ID automáticamente y quede guardado.
     */
    @Test
    void agregarProductoAuto_generarIdYguardar() {
        service.agregarProductoAuto("Laptop", "Dell 15", 1200.0, 5, "Electrónica");

        List<Producto> lista = service.listarTodos();
        assertEquals(1, lista.size());
        assertTrue(lista.get(0).getId().startsWith("P"));
        assertEquals("Laptop", lista.get(0).getNombre());
    }

    /**
     * Verifica que buscar un producto por ID funcione.
     */
    @Test
    void buscarPorId_funciona() {
        service.agregarProductoAuto("Mouse", "Óptico", 20.0, 10, "Accesorios");
        String id = service.listarTodos().get(0).getId();

        assertTrue(service.buscarPorId(id).isPresent());
        assertEquals("Mouse", service.buscarPorId(id).get().getNombre());
    }

    /**
     * Verifica que al registrar una venta se descuente
     * stock y se acumulen las ventas.
     */
    @Test
    void registrarVenta_restaStockYacumulaVenta() {
        service.agregarProductoAuto("Teclado", "Mecánico", 50.0, 8, "Periféricos");
        String id = service.listarTodos().get(0).getId();

        Producto actualizado = service.registrarVenta(id, 3);
        assertEquals(5, actualizado.getStock());
        assertEquals(3, service.getCantidadVendida(id));
        assertTrue(service.obtenerAlertaStock(id, 6).isPresent());
    }

    /**
     * Verifica que no se pueda registrar una venta mayor al stock disponible.
     */
    @Test
    void registrarVenta_lanzaSiNoHayStock() {
        service.agregarProductoAuto("Hub USB", "4 puertos", 15.0, 2, "Accesorios");
        String id = service.listarTodos().get(0).getId();

        assertThrows(IllegalArgumentException.class, () -> service.registrarVenta(id, 3));
    }

    /**
     * Verifica que los informes de sin stock y bajo stock funcionen.
     */
    @Test
    void informes_sinStock_y_bajoStock() {
        service.agregarProductoAuto("ProdA", "desc", 10.0, 0, "Cat");
        service.agregarProductoAuto("ProdB", "desc", 10.0, 2, "Cat");
        service.agregarProductoAuto("ProdC", "desc", 10.0, 5, "Cat");

        List<Producto> sin = service.getProductosSinStock();
        assertEquals(1, sin.size());
        assertEquals("ProdA", sin.get(0).getNombre());

        List<Producto> bajo = service.getProductosBajoStock(2);
        assertEquals(1, bajo.size());
        assertEquals("ProdB", bajo.get(0).getNombre());
    }

    /**
     * Verifica que se calcule bien el valor total del inventario.
     */
    @Test
    void calcularValorInventario_funciona() {
        service.agregarProductoAuto("Laptop", "Dell 15", 1000.0, 2, "Electrónica");
        service.agregarProductoAuto("Mouse", "Óptico", 20.0, 5, "Accesorios");

        double valor = service.calcularValorInventario();
        assertEquals(1000.0 * 2 + 20.0 * 5, valor, 0.0001);
    }

    /**
     * Verifica que el ranking de ventas ordene
     * de mayor a menor según cantidad vendida.
     */
    @Test
    void rankingVentas_descendentePorCantidad() {
        service.agregarProductoAuto("A", "desc", 10.0, 10, "Cat");
        service.agregarProductoAuto("B", "desc", 20.0, 10, "Cat");
        List<Producto> todos = service.listarTodos();
        String idA = todos.get(0).getId();
        String idB = todos.get(1).getId();

        service.registrarVenta(idA, 2);
        service.registrarVenta(idB, 5);

        List<Map.Entry<Producto, Integer>> ranking = service.getRankingVentas();
        assertEquals(2, ranking.size());
        assertEquals(idB, ranking.get(0).getKey().getId());
        assertEquals(5, ranking.get(0).getValue());
    }
}