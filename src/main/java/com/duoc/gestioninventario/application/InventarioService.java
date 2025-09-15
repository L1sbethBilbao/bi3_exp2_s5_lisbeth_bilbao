package com.duoc.gestioninventario.application;

//lisbethBilbaoSemana4

import com.duoc.gestioninventario.domain.Producto;
import com.duoc.gestioninventario.domain.RegistroVenta;
import com.duoc.gestioninventario.domain.port.ProductoRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Casos de uso del Inventario:
 * - Altas, bajas, modificaciones
 * - Ventas (descuenta stock)
 * - Informes (bajo stock, sin stock, valor, ranking de ventas)
 */
public class InventarioService {

    private final ProductoRepository repo;

    // Secuencia para IDs autogenerados (P001, P002, ...)
    private int secuencia = 1;

    // Colecciones para ventas
    private final List<RegistroVenta> ventas = new ArrayList<>();
    private final Map<String, Integer> ventasPorProducto = new HashMap<>(); // productoId -> cantidad vendida

    public InventarioService(ProductoRepository repo) {
        this.repo = Objects.requireNonNull(repo);
    }

    /** Genera un nuevo ID único con prefijo P y 3 dígitos. */
    private String generarNuevoId() {
        return String.format(Locale.US, "P%03d", secuencia++);
    }

    /** Agrega un producto generando el ID automáticamente. */
    public void agregarProductoAuto(String nombre, String descripcion, double precio, int stock, String categoria) {
        String id = generarNuevoId();
        Producto p = new Producto(id, nombre, descripcion, precio, stock, categoria);
        repo.save(p);
    }

    /** (Compatibilidad) Agregar con ID entregado: valida que no exista. */
    public void agregarProducto(Producto pConId) {
        if (repo.existsById(pConId.getId())) {
            throw new IllegalArgumentException("Ya existe un producto con ID " + pConId.getId());
        }
        repo.save(pConId);
    }

    /** Elimina un producto por su ID. */
    public boolean eliminarPorId(String id) {
        return repo.deleteById(id);
    }

    /** Devuelve todos los productos. */
    public List<Producto> listarTodos() {
        return repo.findAll();
    }

    /** Búsqueda por texto en nombre (compatibilidad). */
    public List<Producto> buscarPorNombre(String texto) {
        return repo.findByNombreContains(texto);
    }

    /** Búsqueda exacta por ID. */
    public Optional<Producto> buscarPorId(String id) {
        return repo.findById(id);
    }

    // ---- Modificaciones por ID ----

    public void actualizarNombre(String id, String nuevo) {
        Producto p = getOrThrow(id);
        p.setNombre(nuevo);
        repo.save(p);
    }

    public void actualizarDescripcion(String id, String nuevo) {
        Producto p = getOrThrow(id);
        p.setDescripcion(nuevo);
        repo.save(p);
    }

    public void actualizarPrecio(String id, double nuevo) {
        Producto p = getOrThrow(id);
        p.actualizarPrecio(nuevo);
        repo.save(p);
    }

    public void actualizarStock(String id, int nuevo) {
        Producto p = getOrThrow(id);
        p.setStock(nuevo);
        repo.save(p);
    }

    public void actualizarCategoria(String id, String nueva) {
        Producto p = getOrThrow(id);
        p.setCategoria(nueva);
        repo.save(p);
    }

    private Producto getOrThrow(String id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("No existe ID " + id));
    }

    // ============================ VENTAS ============================

    /**
     * Registra una venta de "cantidad" unidades para el producto "id".
     * - Valida stock suficiente.
     * - Descuenta stock.
     * - Guarda registro y acumula ventas por producto.
     * Devuelve el producto actualizado.
     */
    public Producto registrarVenta(String id, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser > 0");
        Producto p = getOrThrow(id);
        if (p.getStock() < cantidad) {
            throw new IllegalArgumentException("Stock insuficiente. Disponible: " + p.getStock());
        }
        p.ajustarStock(-cantidad);
        repo.save(p);

        ventas.add(new RegistroVenta(id, cantidad, p.getPrecio(), LocalDateTime.now()));
        ventasPorProducto.merge(id, cantidad, Integer::sum);

        return p;
    }

    /** Devuelve la cantidad total vendida de un producto por ID. */
    public int getCantidadVendida(String id) {
        return ventasPorProducto.getOrDefault(id, 0);
    }

    /** Devuelve una copia inmutable de los registros de venta. */
    public List<RegistroVenta> getVentas() {
        return List.copyOf(ventas);
    }

    // ============================ INFORMES ============================

    /** Productos con stock <= umbral (ej: 3). */
    public List<Producto> getProductosBajoStock(int umbral) {
        return repo.findAll().stream()
                .filter(p -> p.getStock() <= umbral && p.getStock() > 0)
                .sorted(Comparator.comparingInt(Producto::getStock))
                .collect(Collectors.toList());
    }

    /** Productos con stock == 0. */
    public List<Producto> getProductosSinStock() {
        return repo.findAll().stream()
                .filter(p -> p.getStock() == 0)
                .sorted(Comparator.comparing(Producto::getNombre))
                .collect(Collectors.toList());
    }

    /** Valor total del inventario (sumatoria precio * stock). */
    public double calcularValorInventario() {
        return repo.findAll().stream()
                .mapToDouble(p -> p.getPrecio() * p.getStock())
                .sum();
    }

    /**
     * Ranking de ventas (producto, cantidad vendida) descendente.
     * Retorna pares (Producto, cantidadVendida).
     */
    public List<Map.Entry<Producto, Integer>> getRankingVentas() {
        Map<Producto, Integer> mapeo = new HashMap<>();
        ventasPorProducto.forEach((id, cant) -> repo.findById(id).ifPresent(p -> mapeo.put(p, cant)));

        return mapeo.entrySet().stream()
                .sorted(Map.Entry.<Producto, Integer>comparingByValue().reversed())
                .collect(Collectors.toList());
    }

    /** Mensaje simple de alerta para mostrar al usuario tras una venta. */
    public Optional<String> obtenerAlertaStock(String id, int umbral) {
        Producto p = getOrThrow(id);
        if (p.getStock() == 0) {
            return Optional.of("⚠ El producto quedó SIN STOCK.");
        }
        if (p.getStock() <= umbral) {
            return Optional.of("⚠ Stock bajo (≤ " + umbral + "). Stock actual: " + p.getStock());
        }
        return Optional.empty();
    }
}