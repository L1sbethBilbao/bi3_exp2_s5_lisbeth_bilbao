package com.duoc.gestioninventario.domain;

//lisbethBilbaoSemana4

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias para la clase Producto.
 * Estas pruebas validan que los métodos de Producto funcionen
 * correctamente y que no se permitan valores inválidos.
 */
class ProductoTest {

    /**
     * Verifica que el precio pueda actualizarse correctamente.
     */
    @Test
    void actualizarPrecio_funciona() {
        Producto p = new Producto("P001", "Laptop", "Portátil", 1000.0, 5, "Electrónica");
        p.actualizarPrecio(1200.0);
        assertEquals(1200.0, p.getPrecio(), 0.0001);
    }

    /**
     * Verifica que el stock pueda aumentar y disminuir correctamente.
     */
    @Test
    void ajustarStock_sumaYresta() {
        Producto p = new Producto("P002", "Mouse", "Óptico", 20.0, 10, "Accesorios");

        p.ajustarStock(-3);
        assertEquals(7, p.getStock());

        p.ajustarStock(5);
        assertEquals(12, p.getStock());
    }

    /**
     * Verifica que se puedan cambiar nombre y categoría.
     */
    @Test
    void setNombreYCategoria_funciona() {
        Producto p = new Producto("P003", "Teclado", "Mecánico", 50.0, 8, "Accesorios");

        p.setNombre("Teclado Gamer");
        assertEquals("Teclado Gamer", p.getNombre());

        p.setCategoria("Periféricos");
        assertEquals("Periféricos", p.getCategoria());
    }

    /**
     * Verifica que no se pueda dejar stock en negativo.
     */
    @Test
    void noPermiteStockNegativo() {
        Producto p = new Producto("P004", "Monitor", "24\"", 150.0, 1, "Pantallas");
        assertThrows(IllegalArgumentException.class, () -> p.ajustarStock(-2));
        assertThrows(IllegalArgumentException.class, () -> p.setStock(-1));
    }

    /**
     * Verifica que no se pueda establecer un precio negativo.
     */
    @Test
    void noPermitePrecioNegativo() {
        Producto p = new Producto("P005", "USB", "32GB", 10.0, 3, "Almacenamiento");
        assertThrows(IllegalArgumentException.class, () -> p.actualizarPrecio(-5.0));
    }
}