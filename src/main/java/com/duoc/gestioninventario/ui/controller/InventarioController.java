package com.duoc.gestioninventario.ui.controller;

//lisbethBilbaoSemana4

import com.duoc.gestioninventario.application.InventarioService;
import com.duoc.gestioninventario.domain.Producto;
import com.duoc.gestioninventario.ui.view.ConsoleView;
import com.duoc.gestioninventario.ui.view.DatosProductoInput;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Orquesta la interacción: lista, selección por número,
 * modificar campos, ajustar stock, eliminar, ventas e informes.
 */
public class InventarioController {

    private final InventarioService service;
    private final ConsoleView view;

    public InventarioController(InventarioService service, ConsoleView view) {
        this.service = service;
        this.view = view;
    }

    public void run() {
        int op;
        do {
            op = view.mostrarMenuYLeerOpcion();
            switch (op) {
                case 1 -> agregar();
                case 2 -> listar();
                case 3 -> seleccionarMostrar();
                case 4 -> modificar();
                case 5 -> ajustarStock();
                case 6 -> eliminar();
                case 7 -> registrarVenta();   // NUEVO
                case 8 -> informes();         // NUEVO
                case 0 -> view.mostrarLinea("Saliendo...");
                default -> view.mostrarLinea("Opción inválida.");
            }
        } while (op != 0);
    }

    private void agregar() {
        try {
            DatosProductoInput in = view.leerDatosProducto();
            service.agregarProductoAuto(
                    in.getNombre(),
                    in.getDescripcion(),
                    in.getPrecio(),
                    in.getStock(),
                    in.getCategoria()
            );
            view.mostrarLinea("Producto agregado (ID generado automáticamente).");
        } catch (Exception e) {
            view.mostrarLinea("Error: " + e.getMessage());
        }
    }

    private void listar() {
        List<Producto> productos = service.listarTodos();
        view.mostrarListado(productos);
    }

    /** Opción 3: muestra lista con índices y permite elegir uno para ver detalle. */
    private void seleccionarMostrar() {
        List<Producto> productos = service.listarTodos();
        if (productos.isEmpty()) {
            view.mostrarLinea("(sin productos)");
            return;
        }
        view.mostrarListadoConIndices(productos);
        int idx = view.leerIndiceSeleccion(productos.size());
        if (idx < 0) return;
        view.mostrarDetalleProducto(productos.get(idx));
    }

    /** Opción 4: modificar campos del producto elegido por índice. */
    private void modificar() {
        List<Producto> productos = service.listarTodos();
        if (productos.isEmpty()) {
            view.mostrarLinea("(sin productos)");
            return;
        }
        view.mostrarListadoConIndices(productos);
        int idx = view.leerIndiceSeleccion(productos.size());
        if (idx < 0) return;
        Producto p = productos.get(idx);

        view.mostrarLinea("\n¿Qué deseas modificar?");
        view.mostrarLinea("1. Nombre");
        view.mostrarLinea("2. Descripción");
        view.mostrarLinea("3. Precio");
        view.mostrarLinea("4. Stock");
        view.mostrarLinea("5. Categoría");
        int campo = view.leerEntero("Opción");

        try {
            switch (campo) {
                case 1 -> service.actualizarNombre(p.getId(), view.leerTexto("Nuevo nombre"));
                case 2 -> service.actualizarDescripcion(p.getId(), view.leerTexto("Nueva descripción"));
                case 3 -> service.actualizarPrecio(p.getId(), view.leerDouble("Nuevo precio"));
                case 4 -> service.actualizarStock(p.getId(), view.leerEntero("Nuevo stock"));
                case 5 -> service.actualizarCategoria(p.getId(), view.leerCategoria("Nueva categoría"));
                default -> {
                    view.mostrarLinea("Opción inválida.");
                    return;
                }
            }
            view.mostrarLinea("Producto actualizado.");
        } catch (Exception e) {
            view.mostrarLinea("Error: " + e.getMessage());
        }
    }

    /** Opción 5: establecer un nuevo stock (numérico). */
    private void ajustarStock() {
        List<Producto> productos = service.listarTodos();
        if (productos.isEmpty()) {
            view.mostrarLinea("(sin productos)");
            return;
        }
        view.mostrarListadoConIndices(productos);
        int idx = view.leerIndiceSeleccion(productos.size());
        if (idx < 0) return;
        Producto p = productos.get(idx);
        try {
            int nuevo = view.leerEntero("Nuevo stock");
            service.actualizarStock(p.getId(), nuevo);
            view.mostrarLinea("Stock actualizado.");
        } catch (Exception e) {
            view.mostrarLinea("Error: " + e.getMessage());
        }
    }

    /** Opción 6: eliminar con confirmación numérica. */
    private void eliminar() {
        List<Producto> productos = service.listarTodos();
        if (productos.isEmpty()) {
            view.mostrarLinea("(sin productos)");
            return;
        }
        view.mostrarListadoConIndices(productos);
        int idx = view.leerIndiceSeleccion(productos.size());
        if (idx < 0) return;

        Producto p = productos.get(idx);
        view.mostrarLinea("\n¿Seguro que deseas eliminar este producto?");
        view.mostrarDetalleProducto(p);
        view.mostrarLinea("1. Sí");
        view.mostrarLinea("2. No");
        int opcion = view.leerEntero("Elige una opción");

        if (opcion == 1) {
            if (service.eliminarPorId(p.getId())) {
                view.mostrarLinea("✅ Producto eliminado.");
            } else {
                view.mostrarLinea("⚠ No se encontró el producto.");
            }
        } else {
            view.mostrarLinea("Operación cancelada.");
        }
    }

    /** Opción 7: registra una venta y muestra alertas de stock. */
    private void registrarVenta() {
        List<Producto> productos = service.listarTodos();
        if (productos.isEmpty()) {
            view.mostrarLinea("(sin productos)");
            return;
        }
        view.mostrarListadoConIndices(productos);
        int idx = view.leerIndiceSeleccion(productos.size());
        if (idx < 0) return;

        Producto p = productos.get(idx);
        int cant = view.leerEntero("Cantidad a vender");
        try {
            Producto actualizado = service.registrarVenta(p.getId(), cant);
            view.mostrarLinea("Venta registrada. Stock actual: " + actualizado.getStock());
            service.obtenerAlertaStock(p.getId(), 3).ifPresent(view::mostrarLinea); // umbral=3
        } catch (Exception e) {
            view.mostrarLinea("Error: " + e.getMessage());
        }
    }

    /** Opción 8: submenú de informes. */
    private void informes() {
        view.mostrarLinea("\n--- Informes ---");
        view.mostrarLinea("1. Productos con bajo stock (≤ umbral)");
        view.mostrarLinea("2. Productos sin stock");
        view.mostrarLinea("3. Valor total del inventario");
        view.mostrarLinea("4. Ranking de ventas");
        int op = view.leerEntero("Elige una opción");
        switch (op) {
            case 1 -> {
                int umbral = view.leerEntero("Umbral");
                List<Producto> bajo = service.getProductosBajoStock(umbral);
                if (bajo.isEmpty()) view.mostrarLinea("(no hay productos en bajo stock)");
                else view.mostrarListado(bajo);
            }
            case 2 -> {
                List<Producto> sin = service.getProductosSinStock();
                if (sin.isEmpty()) view.mostrarLinea("(no hay productos sin stock)");
                else view.mostrarListado(sin);
            }
            case 3 -> {
                double valor = service.calcularValorInventario();
                view.mostrarLinea(String.format(Locale.US, "Valor total del inventario: $%,.2f", valor));
            }
            case 4 -> {
                List<Map.Entry<Producto, Integer>> ranking = service.getRankingVentas();
                if (ranking.isEmpty()) {
                    view.mostrarLinea("(sin ventas registradas)");
                } else {
                    view.mostrarLinea("Producto | Cantidad vendida");
                    for (var e : ranking) {
                        view.mostrarLinea(e.getKey().getId() + " - " + e.getKey().getNombre()
                                + " | " + e.getValue());
                    }
                }
            }
            default -> view.mostrarLinea("Opción inválida.");
        }
    }
}