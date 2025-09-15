package com.duoc.gestioninventario.ui.view;

import com.duoc.gestioninventario.domain.Producto;

import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * Doble de prueba para ConsoleView.
 * - Permite pre-cargar entradas (opciones, textos, números, índices, etc.)
 * - Captura todo lo que "imprime" la vista.
 *
 * Úsalo en tests para simular interacción por consola sin depender de IO real.
 */
public class FakeConsoleView implements ConsoleView {

    // Entradas simuladas
    private final Queue<Integer> menuOptions = new ArrayBlockingQueue<>(1024);
    private final Queue<DatosProductoInput> datosProductos = new ArrayDeque<>();
    private final Queue<String> textos = new ArrayDeque<>();
    private final Queue<Double> doubles = new ArrayDeque<>();
    private final Queue<Integer> enteros = new ArrayDeque<>();
    private final Queue<String> categorias = new ArrayDeque<>();
    private final Queue<Integer> indices = new ArrayDeque<>();

    // Salida capturada
    private final List<String> lineas = new ArrayList<>();
    private final List<List<Producto>> listados = new ArrayList<>();
    private final List<List<Producto>> listadosConIndices = new ArrayList<>();
    private final List<Producto> detalles = new ArrayList<>();

    // ===== API para precargar entradas =====
    public FakeConsoleView enqueueMenuOptions(Integer... ops) { menuOptions.addAll(Arrays.asList(ops)); return this; }
    public FakeConsoleView enqueueDatosProducto(DatosProductoInput... ins) { datosProductos.addAll(Arrays.asList(ins)); return this; }
    public FakeConsoleView enqueueTextos(String... vals) { textos.addAll(Arrays.asList(vals)); return this; }
    public FakeConsoleView enqueueDoubles(Double... vals) { doubles.addAll(Arrays.asList(vals)); return this; }
    public FakeConsoleView enqueueEnteros(Integer... vals) { enteros.addAll(Arrays.asList(vals)); return this; }
    public FakeConsoleView enqueueCategorias(String... vals) { categorias.addAll(Arrays.asList(vals)); return this; }
    public FakeConsoleView enqueueIndices(Integer... vals) { indices.addAll(Arrays.asList(vals)); return this; }

    // ===== Getters para verificar salidas =====
    public List<String> getLineas() { return Collections.unmodifiableList(lineas); }
    public List<List<Producto>> getListados() { return Collections.unmodifiableList(listados); }
    public List<List<Producto>> getListadosConIndices() { return Collections.unmodifiableList(listadosConIndices); }
    public List<Producto> getDetalles() { return Collections.unmodifiableList(detalles); }

    // ===== Implementación de ConsoleView =====
    @Override public int mostrarMenuYLeerOpcion() { return pollOrFail(menuOptions, "menuOptions"); }
    @Override public DatosProductoInput leerDatosProducto() { return pollOrFail(datosProductos, "datosProductos"); }
    @Override public String leerTexto(String label) { return pollOrFail(textos, "textos"); }
    @Override public double leerDouble(String label) { return pollOrFail(doubles, "doubles"); }
    @Override public int leerEntero(String label) { return pollOrFail(enteros, "enteros"); }
    @Override public String leerCategoria(String label) { return pollOrFail(categorias, "categorias"); }

    @Override public void mostrarListado(List<Producto> productos) {
        // Guardamos una "foto" inmutable del listado para que no afecte si el caller lo modifica
        listados.add(List.copyOf(productos));
    }

    @Override public void mostrarListadoConIndices(List<Producto> productos) {
        listadosConIndices.add(List.copyOf(productos));
    }

    @Override public int leerIndiceSeleccion(int maxExclusive) {
        int idx = pollOrFail(indices, "indices");
        if (idx < 0 || idx >= maxExclusive)
            throw new IllegalArgumentException("Índice fuera de rango: " + idx + " (maxExclusive=" + maxExclusive + ")");
        return idx;
    }

    @Override public void mostrarDetalleProducto(Producto p) {
        detalles.add(p);
    }

    @Override public void mostrarLinea(String msg) {
        lineas.add(msg);
    }

    // ===== Utilidad =====
    private static <T> T pollOrFail(Queue<T> q, String nombre) {
        T v = q.poll();
        if (v == null) throw new IllegalStateException("No hay más entradas cargadas para: " + nombre);
        return v;
    }
}
