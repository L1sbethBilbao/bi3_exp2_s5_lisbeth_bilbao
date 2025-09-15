package com.duoc.gestioninventario.ui.view;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class DatosProductoInputTest {

    @Test
    @DisplayName("Getters devuelven exactamente lo entregado al constructor")
    void getters_ok() {
        DatosProductoInput in = new DatosProductoInput(
                "Laptop", "Ultraliviana 14\"", 999.99, 10, "Electrónica"
        );

        assertAll(
                () -> assertEquals("Laptop", in.getNombre()),
                () -> assertEquals("Ultraliviana 14\"", in.getDescripcion()),
                () -> assertEquals(999.99, in.getPrecio(), 0.0001),
                () -> assertEquals(10, in.getStock()),
                () -> assertEquals("Electrónica", in.getCategoria())
        );
    }

    @Test
    @DisplayName("Acepta valores edge (nulls, negativos, cero, caracteres especiales)")
    void acepta_valores_edge() {
        DatosProductoInput in = new DatosProductoInput(
                null, null, -1.0, 0, "Útiles & Otros®"
        );

        assertAll(
                () -> assertNull(in.getNombre()),
                () -> assertNull(in.getDescripcion()),
                () -> assertEquals(-1.0, in.getPrecio(), 0.0001),
                () -> assertEquals(0, in.getStock()),
                () -> assertEquals("Útiles & Otros®", in.getCategoria())
        );
    }

    @Test
    @DisplayName("Inmutabilidad básica: campos final y sin setters públicos")
    void inmutabilidad_basica() throws Exception {
        // Campos 'final'
        Field[] fields = DatosProductoInput.class.getDeclaredFields();
        for (Field f : fields) {
            assertTrue(Modifier.isFinal(f.getModifiers()),
                    "El campo '" + f.getName() + "' debería ser final");
        }

        // No existen métodos 'set*' públicos
        for (Method m : DatosProductoInput.class.getDeclaredMethods()) {
            String name = m.getName();
            if (name.startsWith("set") && Modifier.isPublic(m.getModifiers())) {
                fail("No debería haber setters públicos, encontrado: " + name);
            }
        }
    }
}
