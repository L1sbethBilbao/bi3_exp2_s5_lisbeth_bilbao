package com.duoc.gestioninventario.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests para RegistroVenta (inmutable, getters, y documentación del comportamiento actual).
 */
class RegistroVentaTest {

    @Test
    @DisplayName("Constructor y getters devuelven los valores esperados")
    void constructorYGetters_ok() {
        String productoId = "P-001";
        int cantidad = 3;
        double precioUnitario = 1990.5;
        LocalDateTime fecha = LocalDateTime.of(2025, 9, 14, 10, 30);

        RegistroVenta rv = new RegistroVenta(productoId, cantidad, precioUnitario, fecha);

        assertEquals(productoId, rv.getProductoId());
        assertEquals(cantidad, rv.getCantidad());
        assertEquals(precioUnitario, rv.getPrecioUnitario());
        assertEquals(fecha, rv.getFechaHora(), "Debe conservar la misma fecha/hora");
        // Sanity check adicional: total calculado externamente
        double totalEsperado = cantidad * precioUnitario;
        assertEquals(5971.5, totalEsperado, 0.0001);
    }

    @ParameterizedTest(name = "[{index}] cantidad={0}, precio={1}")
    @DisplayName("Variantes de cantidad/precio (incluye 0) se reflejan tal cual en getters")
    @CsvSource({
            "1, 100.0",
            "2, 0.0",
            "0, 2999.99"
    })
    void variantesCantidadYPrecio_seReflejan(int cantidad, double precio) {
        RegistroVenta rv = new RegistroVenta("X", cantidad, precio, LocalDateTime.now());
        assertEquals(cantidad, rv.getCantidad());
        assertEquals(precio, rv.getPrecioUnitario());
    }

    @Test
    @DisplayName("La clase es inmutable: campos declarados como final")
    void inmutabilidad_camposFinales() throws Exception {
        Field fProductoId = RegistroVenta.class.getDeclaredField("productoId");
        Field fCantidad = RegistroVenta.class.getDeclaredField("cantidad");
        Field fPrecio = RegistroVenta.class.getDeclaredField("precioUnitario");
        Field fFecha = RegistroVenta.class.getDeclaredField("fechaHora");

        assertTrue(Modifier.isFinal(fProductoId.getModifiers()));
        assertTrue(Modifier.isFinal(fCantidad.getModifiers()));
        assertTrue(Modifier.isFinal(fPrecio.getModifiers()));
        assertTrue(Modifier.isFinal(fFecha.getModifiers()));
    }

    @Test
    @DisplayName("Comportamiento actual: permite valores negativos/0 (no hay validaciones en la clase)")
    void documentaComportamiento_valoresNegativosYZero() {
        RegistroVenta rv1 = new RegistroVenta("P-NEG", -5, -10.0, LocalDateTime.now());
        assertEquals(-5, rv1.getCantidad());
        assertEquals(-10.0, rv1.getPrecioUnitario());

        RegistroVenta rv2 = new RegistroVenta("P-ZERO", 0, 0.0, LocalDateTime.now());
        assertEquals(0, rv2.getCantidad());
        assertEquals(0.0, rv2.getPrecioUnitario());
    }

    @Test
    @DisplayName("Comportamiento actual: acepta null en productoId y fechaHora (sin NPE)")
    void documentaComportamiento_nulosPermitidos() {
        RegistroVenta rv = new RegistroVenta(null, 1, 1000.0, null);
        assertNull(rv.getProductoId());
        assertNull(rv.getFechaHora());
    }
}
