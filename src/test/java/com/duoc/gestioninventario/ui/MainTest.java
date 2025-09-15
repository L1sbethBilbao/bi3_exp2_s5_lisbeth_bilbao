package com.duoc.gestioninventario.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    private InputStream originalIn;
    private PrintStream originalOut;

    @BeforeEach
    void saveIO() {
        originalIn = System.in;
        originalOut = System.out;
    }

    @AfterEach
    void restoreIO() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private String runMainWithInput(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

        Main.main(new String[0]); // ejecuta la app real (repo+service+view+controller)

        System.out.flush();
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Main: opción 0 → sale mostrando 'Saliendo...'")
    void main_exit_inmediately() throws Exception {
        String output = runMainWithInput("0\n");

        assertTrue(output.contains("GESTIÓN DE INVENTARIO")); // menú mostrado
        assertTrue(output.contains("Elige una opción"));       // prompt
        assertTrue(output.contains("Saliendo..."));            // mensaje de salida del controller
    }

    @Test
    @DisplayName("Main: listar (2) con repo vacío → '(sin productos)' y luego salir (0)")
    void main_list_then_exit() throws Exception {
        // 2 = Listar productos  → repo recién creado está vacío
        // 0 = Salir
        String output = runMainWithInput("2\n0\n");

        assertTrue(output.contains("GESTIÓN DE INVENTARIO"));
        assertTrue(output.contains("(sin productos)"));
        assertTrue(output.contains("Saliendo..."));
    }

    @Test
    @DisplayName("Main: entrada inválida, reintenta y luego salir")
    void main_invalid_then_exit() throws Exception {
        // 'abc' (no número) → debe pedir número válido, luego 0 para salir
        String output = runMainWithInput("abc\n0\n");

        assertTrue(output.contains("Ingresa un número.")); // validación de ConsoleViewImpl
        assertTrue(output.contains("Saliendo..."));
    }
}
