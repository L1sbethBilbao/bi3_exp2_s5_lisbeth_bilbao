package com.duoc.gestioninventario.ui.view;

//lisbethBilbaoSemana4

import com.duoc.gestioninventario.domain.Producto;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Implementa la interacción por consola:
 * menús, entrada de datos, listados y selección por índice.
 */
public class ConsoleViewImpl implements ConsoleView {

    private final Scanner sc = new Scanner(System.in);
    // ===== Config de tabla =====
    private static final int W_IDX = 4;
    private static final int W_ID = 8;
    private static final int W_NOMBRE = 22;
    private static final int W_CATEG = 14;
    private static final int W_DESC = 36;
    private static final int W_PRECIO = 14;
    private static final int W_STOCK = 5;

    private static final String HEADER_FMT =
            "%-" + W_ID + "s | %-" + W_NOMBRE + "s | %-" + W_CATEG + "s | %-" + W_DESC + "s | %-" + W_PRECIO + "s | %-" + W_STOCK + "s";
    private static final String HEADER_IDX_FMT =
            "%-" + W_IDX + "s | " + HEADER_FMT;

    private static final String ROW_FMT =
            "%-" + W_ID + "s | %-" + W_NOMBRE + "s | %-" + W_CATEG + "s | %-" + W_DESC + "s | %-" + W_PRECIO + "s | %"
                    + W_STOCK + "d";
    private static final String ROW_IDX_FMT =
            "%-" + W_IDX + "s | " + ROW_FMT;

    @Override
    public int mostrarMenuYLeerOpcion() {
        System.out.println("\n=== GESTIÓN DE INVENTARIO (Consola) ===");
        System.out.println("1. Agregar producto");
        System.out.println("2. Listar productos");
        System.out.println("3. Buscar / Seleccionar producto (numérico)");
        System.out.println("4. Modificar producto");
        System.out.println("5. Ajustar stock (establecer)");
        System.out.println("6. Eliminar producto");
        System.out.println("7. Registrar venta");
        System.out.println("8. Informes");
        System.out.println("0. Salir");
        System.out.print("Elige una opción: ");
        while (!sc.hasNextInt()) {
            System.out.println("Ingresa un número.");
            sc.next();
        }
        int op = sc.nextInt();
        sc.nextLine();
        return op;
    }

    @Override
    public DatosProductoInput leerDatosProducto() {
        String nombre = leerTexto("Nombre");
        String desc = leerTexto("Descripción");
        double precio = leerDouble("Precio");
        int stock = leerEntero("Stock");
        String categoria = leerCategoria("Categoría");
        return new DatosProductoInput(nombre, desc, precio, stock, categoria);
    }

    @Override
    public String leerTexto(String label) {
        System.out.print(label + ": ");
        return sc.nextLine();
    }

    @Override
    public double leerDouble(String label) {
        System.out.print(label + ": ");
        while (!sc.hasNextDouble()) {
            System.out.println("Número inválido.");
            sc.next();
        }
        double v = sc.nextDouble();
        sc.nextLine();
        return v;
    }

    @Override
    public int leerEntero(String label) {
        System.out.print(label + ": ");
        while (!sc.hasNextInt()) {
            System.out.println("Número inválido.");
            sc.next();
        }
        int v = sc.nextInt();
        sc.nextLine();
        return v;
    }

    @Override
    public String leerCategoria(String label) {
        return leerTexto(label);
    }

    @Override
    public void mostrarListado(List<Producto> productos) {
        if (productos == null || productos.isEmpty()) {
            System.out.println("(sin productos)");
            return;
        }
        String header = String.format(HEADER_FMT, "ID", "Nombre", "Categoría", "Descripción", "Precio", "Stock");
        System.out.println(header);
        System.out.println(repeat('-', header.length()));
        for (Producto p : productos) {
            String id = truncate(p.getId(), W_ID);
            String nombre = truncate(p.getNombre(), W_NOMBRE);
            String categ = truncate(p.getCategoria(), W_CATEG);
            String desc = truncate(p.getDescripcion(), W_DESC);
            String precioStr = String.format(Locale.US, "$%,.2f", p.getPrecio());
            precioStr = padOrTrim(precioStr, W_PRECIO);
            String row = String.format(ROW_FMT, id, nombre, categ, desc, precioStr, p.getStock());
            System.out.println(row);
        }
        System.out.println(repeat('-', header.length()));
        System.out.println("Productos registrados: " + productos.size());
    }

    @Override
    public void mostrarListadoConIndices(List<Producto> productos) {
        if (productos == null || productos.isEmpty()) {
            System.out.println("(sin productos)");
            return;
        }
        String header = String.format(HEADER_IDX_FMT, "#", "ID", "Nombre", "Categoría", "Descripción", "Precio", "Stock");
        System.out.println(header);
        System.out.println(repeat('-', header.length()));
        for (int i = 0; i < productos.size(); i++) {
            Producto p = productos.get(i);
            String idx = String.valueOf(i + 1);
            String id = truncate(p.getId(), W_ID);
            String nombre = truncate(p.getNombre(), W_NOMBRE);
            String categ = truncate(p.getCategoria(), W_CATEG);
            String desc = truncate(p.getDescripcion(), W_DESC);
            String precioStr = String.format(Locale.US, "$%,.2f", p.getPrecio());
            precioStr = padOrTrim(precioStr, W_PRECIO);
            String row = String.format(ROW_IDX_FMT, idx, id, nombre, categ, desc, precioStr, p.getStock());
            System.out.println(row);
        }
        System.out.println(repeat('-', header.length()));
        System.out.println("Total: " + productos.size());
    }

    @Override
    public int leerIndiceSeleccion(int maxExclusive) {
        if (maxExclusive <= 0) return -1;
        System.out.print("Elige un número (1-" + maxExclusive + "): ");
        int idx;
        while (true) {
            if (!sc.hasNextInt()) {
                System.out.print("Ingresa un número válido (1-" + maxExclusive + "): ");
                sc.next();
                continue;
            }
            idx = sc.nextInt();
            sc.nextLine();
            if (idx >= 1 && idx <= maxExclusive) break;
            System.out.print("Fuera de rango. Intenta (1-" + maxExclusive + "): ");
        }
        return idx - 1; // devolver índice 0-based
    }

    @Override
    public void mostrarDetalleProducto(Producto p) {
        System.out.println("\n--- Detalle del producto ---");
        System.out.println("ID: " + p.getId());
        System.out.println("Nombre: " + p.getNombre());
        System.out.println("Descripción: " + p.getDescripcion());
        System.out.println("Categoría: " + p.getCategoria());
        System.out.printf(Locale.US, "Precio: $%,.2f%n", p.getPrecio());
        System.out.println("Stock: " + p.getStock());
    }

    @Override
    public void mostrarLinea(String msg) {
        System.out.println(msg);
    }

    // ===== Helpers de formato =====
    private static String truncate(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        if (max <= 1) return s.substring(0, 1);
        return s.substring(0, max - 1) + "…";
    }

    private static String padOrTrim(String s, int width) {
        if (s == null) s = "";
        if (s.length() == width) return s;
        if (s.length() < width) {
            StringBuilder sb = new StringBuilder(width);
            sb.append(s);
            while (sb.length() < width) sb.append(' ');
            return sb.toString();
        }
        return truncate(s, width);
    }

    private static String repeat(char ch, int n) {
        return String.valueOf(ch).repeat(Math.max(0, n));
    }
}