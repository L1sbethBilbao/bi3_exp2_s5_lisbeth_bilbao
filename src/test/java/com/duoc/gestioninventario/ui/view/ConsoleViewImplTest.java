package com.duoc.gestioninventario.ui.view;

import com.duoc.gestioninventario.domain.Producto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleViewImplTest {

    private InputStream originalIn = System.in;
    private PrintStream originalOut = System.out;

    @AfterEach
    void restoreIO() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private String runWithIO(String input, Consumer<ConsoleViewImpl> action) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

        ConsoleViewImpl view = new ConsoleViewImpl();
        action.accept(view);

        System.out.flush();
        return out.toString(StandardCharsets.UTF_8);
    }

    private Producto p(String id, String nombre, String cat, String desc, double precio, int stock) {
        return new Producto(id, nombre, desc, precio, stock, cat);
    }

    @Test
    @DisplayName("mostrarListado: vacío -> '(sin productos)'")
    void mostrarListado_vacio() throws Exception {
        String out = runWithIO("", v -> v.mostrarListado(List.of()));
        assertTrue(out.contains("(sin productos)"));
    }

    @Test
    @DisplayName("mostrarListado: imprime encabezado, fila con truncados y precio formateado")
    void mostrarListado_formato_truncado_precio() throws Exception {
        String idLargo = "ABCDEF12345"; // W_ID=8 -> "ABCDEF1…"
        String nombreLargo = "NombreMuyMuyMuyLargoDeProducto"; // W_NOMBRE=22 -> termina en '…'
        String categLarga = "CategoriaSuperLarga";              // W_CATEG=14 -> '…'
        String descLarga = "Descripcion extremadamente larga para truncar correctamente"; // W_DESC=36

        Producto pr = p(idLargo, nombreLargo, categLarga, descLarga, 1234.5, 7);

        String out = runWithIO("", v -> v.mostrarListado(List.of(pr)));

        // Encabezado
        assertTrue(out.contains("ID"));
        assertTrue(out.contains("Nombre"));
        assertTrue(out.contains("Categoría"));
        assertTrue(out.contains("Descripción"));
        assertTrue(out.contains("Precio"));
        assertTrue(out.contains("Stock"));

        // Truncados con elipsis
        assertTrue(out.contains("ABCDEF1…"));        // ID (8 ancho -> 7 + '…')
        assertTrue(out.contains("…"));               // debe aparecer alguna elipsis en campos largos

        // Precio con Locale.US
        assertTrue(out.contains("$1,234.50"));

        // Totales al final
        assertTrue(out.contains("Productos registrados: 1"));
    }

    @Test
    @DisplayName("mostrarListadoConIndices: imprime #, filas 1..N y total")
    void mostrarListadoConIndices_basico() throws Exception {
        Producto a = p("A", "Alfa", "Cat", "Desc", 10, 5);
        Producto b = p("B", "Beta", "Cat", "Desc", 99.99, 0);

        String out = runWithIO("", v -> v.mostrarListadoConIndices(List.of(a, b)));

        assertTrue(out.contains("#"));

        // Los índices se imprimen con padding de ancho 4: "1   |", "2   |"
        // Acepta cualquier cantidad de espacios antes del '|'
        assertTrue(java.util.regex.Pattern.compile("\\b1\\s+\\|").matcher(out).find(),
                "No se encontró la fila del índice 1 con padding (ej: '1   |')");
        assertTrue(java.util.regex.Pattern.compile("\\b2\\s+\\|").matcher(out).find(),
                "No se encontró la fila del índice 2 con padding (ej: '2   |')");

        assertTrue(out.contains("Total: 2"));
    }


    @Test
    @DisplayName("leerIndiceSeleccion: reintenta por no-número y fuera de rango, luego acepta válido")
    void leerIndiceSeleccion_reintentos() throws Exception {
        // Inputs: texto -> 0 (fuera de rango) -> 2 (válido con maxExclusive=3) => retorna 1
        String input = String.join("\n", "abc", "0", "2") + "\n";
        String out = runWithIO(input, v -> {
            int idx0 = v.leerIndiceSeleccion(3);
            assertEquals(1, idx0);
        });

        assertTrue(out.contains("Ingresa un número válido"));
        assertTrue(out.contains("Fuera de rango"));
    }

    @Test
    @DisplayName("leerEntero/leerDouble/leerTexto/leerCategoria: validan y leen correctamente")
    void leer_tipos_basicos() throws Exception {
        // enteros: texto -> 42 ; double: texto -> 12.75 ; texto/categoria directos
        String input = String.join("\n",
                "hola", "42",     // leerEntero
                "nada", "12.75",  // leerDouble
                "NombreX",        // leerTexto
                "CategoriaY"      // leerCategoria
        ) + "\n";

        String out = runWithIO(input, v -> {
            int e = v.leerEntero("Stock");
            assertEquals(42, e);

            double d = v.leerDouble("Precio");
            assertEquals(12.75, d, 0.0001);

            String t = v.leerTexto("Nombre");
            assertEquals("NombreX", t);

            String c = v.leerCategoria("Categoría");
            assertEquals("CategoriaY", c);
        });

        assertTrue(out.contains("Número inválido")); // por el "hola" y el "nada"
    }

    @Test
    @DisplayName("leerDatosProducto: construye DatosProductoInput con 5 entradas")
    void leerDatosProducto_ok() throws Exception {
        // nombre, desc, precio, stock, categoria
        String input = String.join("\n", "Lapiz", "HB", "500.5", "3", "Útiles") + "\n";

        runWithIO(input, v -> {
            DatosProductoInput in = v.leerDatosProducto();
            assertEquals("Lapiz", in.getNombre());
            assertEquals("HB", in.getDescripcion());
            assertEquals(500.5, in.getPrecio(), 0.0001);
            assertEquals(3, in.getStock());
            assertEquals("Útiles", in.getCategoria());
        });
    }

    @Test
    @DisplayName("mostrarDetalleProducto: imprime todas las líneas con precio formateado")
    void mostrarDetalleProducto_ok() throws Exception {
        Producto pr = p("Z9", "Zapato", "Calzado", "Cuero", 19999.9, 12);

        String out = runWithIO("", v -> v.mostrarDetalleProducto(pr));

        assertTrue(out.contains("Detalle del producto"));
        assertTrue(out.contains("ID: Z9"));
        assertTrue(out.contains("Nombre: Zapato"));
        assertTrue(out.contains("Descripción: Cuero"));
        assertTrue(out.contains("Categoría: Calzado"));
        assertTrue(out.contains(String.format(Locale.US, "Precio: $%,.2f", 19999.9)));
        assertTrue(out.contains("Stock: 12"));
    }

    @Test
    @DisplayName("mostrarMenuYLeerOpcion: reintenta si no es número y devuelve opción válida")
    void mostrarMenuYLeerOpcion_reintento() throws Exception {
        String input = String.join("\n", "hey", "3") + "\n";
        String out = runWithIO(input, v -> {
            int op = v.mostrarMenuYLeerOpcion();
            assertEquals(3, op);
        });

        assertTrue(out.contains("Ingresa un número."));
        assertTrue(out.contains("Elige una opción:"));
        assertTrue(out.contains("GESTIÓN DE INVENTARIO"));
    }
}
