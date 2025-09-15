package com.duoc.gestioninventario.ui.controller;

import com.duoc.gestioninventario.application.InventarioService;
import com.duoc.gestioninventario.domain.Producto;
import com.duoc.gestioninventario.ui.view.ConsoleView;
import com.duoc.gestioninventario.ui.view.DatosProductoInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests de flujo para InventarioController usando mocks de view y service.
 * Se conducen a través de run() con secuencias de opciones y verificaciones.
 */
@ExtendWith(MockitoExtension.class)
class InventarioControllerTest {

    @Mock ConsoleView view;
    @Mock InventarioService service;

    InventarioController controller;

    @BeforeEach
    void setUp() {
        controller = new InventarioController(service, view);
    }

    // Helper producto válido según tu modelo
    private Producto p(String id, String nombre) {
        return new Producto(id, nombre, "desc " + nombre, 1000.0, 10, "General");
    }

    @Test
    @DisplayName("Opción 1: agregar() OK → mensaje de éxito y llamada a service.agregarProductoAuto")
    void agregar_ok() {
        // Menú: 1 (agregar) → 0 (salir)
        when(view.mostrarMenuYLeerOpcion()).thenReturn(1, 0);

        // Mock del input de producto
        DatosProductoInput in = mock(DatosProductoInput.class);
        when(view.leerDatosProducto()).thenReturn(in);
        when(in.getNombre()).thenReturn("Lapiz");
        when(in.getDescripcion()).thenReturn("HB");
        when(in.getPrecio()).thenReturn(500.0);
        when(in.getStock()).thenReturn(5);
        when(in.getCategoria()).thenReturn("Utiles");

        controller.run();

        verify(service).agregarProductoAuto("Lapiz", "HB", 500.0, 5, "Utiles");
        verify(view).mostrarLinea("Producto agregado (ID generado automáticamente).");
    }

    @Test
    @DisplayName("Opción 1: agregar() con excepción → muestra Error: <mensaje>")
    void agregar_error() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(1, 0);

        DatosProductoInput in = mock(DatosProductoInput.class);
        when(view.leerDatosProducto()).thenReturn(in);
        when(in.getNombre()).thenReturn("Lapiz");
        when(in.getDescripcion()).thenReturn("HB");
        when(in.getPrecio()).thenReturn(500.0);
        when(in.getStock()).thenReturn(5);
        when(in.getCategoria()).thenReturn("Utiles");

        doThrow(new IllegalArgumentException("precio inválido"))
                .when(service).agregarProductoAuto(any(), any(), anyDouble(), anyInt(), any());

        controller.run();

        verify(view).mostrarLinea("Error: precio inválido");
    }

    @Test
    @DisplayName("Opción 2: listar() → muestra listado con productos retornados")
    void listar_ok() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(2, 0);
        var productos = List.of(p("A","Alfa"), p("B","Beta"));
        when(service.listarTodos()).thenReturn(productos);

        controller.run();

        verify(view).mostrarListado(productos);
    }

    @Test
    @DisplayName("Opción 3: seleccionarMostrar() → sin productos imprime '(sin productos)'")
    void seleccionarMostrar_empty() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(3, 0);
        when(service.listarTodos()).thenReturn(List.of());

        controller.run();

        verify(view).mostrarLinea("(sin productos)");
        verify(view, never()).mostrarListadoConIndices(anyList());
    }

    @Test
    @DisplayName("Opción 3: seleccionarMostrar() → con productos muestra detalle del índice elegido")
    void seleccionarMostrar_show_detail() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(3, 0);
        var productos = List.of(p("A","Alfa"), p("B","Beta"));
        when(service.listarTodos()).thenReturn(productos);
        when(view.leerIndiceSeleccion(2)).thenReturn(1); // selecciona "B"

        controller.run();

        verify(view).mostrarDetalleProducto(productos.get(1));
    }

    @Test
    @DisplayName("Opción 4: modificar() → case Precio (3) actualiza y muestra 'Producto actualizado.'")
    void modificar_precio_ok() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(4, 0);
        var productos = List.of(p("A","Alfa"));
        when(service.listarTodos()).thenReturn(productos);
        when(view.leerIndiceSeleccion(1)).thenReturn(0);
        when(view.leerEntero("Opción")).thenReturn(3);            // elige “Precio”
        when(view.leerDouble("Nuevo precio")).thenReturn(1999.0); // nuevo precio

        controller.run();

        verify(service).actualizarPrecio("A", 1999.0);
        verify(view).mostrarLinea("Producto actualizado.");
    }

    @Test
    @DisplayName("Opción 5: ajustarStock() → establece nuevo stock con éxito")
    void ajustarStock_ok() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(5, 0);
        var productos = List.of(p("A","Alfa"));
        when(service.listarTodos()).thenReturn(productos);
        when(view.leerIndiceSeleccion(1)).thenReturn(0);
        when(view.leerEntero("Nuevo stock")).thenReturn(42);

        controller.run();

        verify(service).actualizarStock("A", 42);
        verify(view).mostrarLinea("Stock actualizado.");
    }

    @Test
    @DisplayName("Opción 6: eliminar() → confirmo 'Sí' y service devuelve true → '✅ Producto eliminado.'")
    void eliminar_confirm_yes_found() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(6, 0);
        var productos = List.of(p("A","Alfa"));
        when(service.listarTodos()).thenReturn(productos);
        when(view.leerIndiceSeleccion(1)).thenReturn(0);
        when(view.leerEntero("Elige una opción")).thenReturn(1); // Sí
        when(service.eliminarPorId("A")).thenReturn(true);

        controller.run();

        // Capturamos todas las líneas impresas y validamos que contiene el texto
        ArgumentCaptor<String> cap = ArgumentCaptor.forClass(String.class);
        verify(view, atLeastOnce()).mostrarLinea(cap.capture());
        String out = String.join("\n", cap.getAllValues());
        assertTrue(out.contains("Producto eliminado"));
    }

    @Test
    @DisplayName("Opción 7: registrarVenta() → muestra stock actual y alerta (si existe)")
    void registrarVenta_con_alerta() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(7, 0);
        var prod = p("A","Alfa");
        when(service.listarTodos()).thenReturn(List.of(prod));
        when(view.leerIndiceSeleccion(1)).thenReturn(0);
        when(view.leerEntero("Cantidad a vender")).thenReturn(8);

        // Venta devuelve producto con nuevo stock (por simplicidad, reusamos objeto y cambiamos stock)
        Producto actualizado = p("A","Alfa");
        actualizado.setStock(2);
        when(service.registrarVenta("A", 8)).thenReturn(actualizado);
        when(service.obtenerAlertaStock("A", 3)).thenReturn(Optional.of("Alerta: stock bajo"));

        controller.run();

        InOrder inOrder = inOrder(view);
        inOrder.verify(view).mostrarLinea("Venta registrada. Stock actual: 2");
        // alerta
        verify(view).mostrarLinea("Alerta: stock bajo");
    }

    @Test
    @DisplayName("Opción 8.1: informes → bajo stock vacío imprime '(no hay productos en bajo stock)'")
    void informes_bajo_stock_vacio() {
        // Secuencia: 8 (informes) → subop 1 → umbral 5 → 0 (salir)
        when(view.mostrarMenuYLeerOpcion()).thenReturn(8, 0);
        when(view.leerEntero("Elige una opción")).thenReturn(1);
        when(view.leerEntero("Umbral")).thenReturn(5);
        when(service.getProductosBajoStock(5)).thenReturn(List.of());

        controller.run();

        verify(view).mostrarLinea("(no hay productos en bajo stock)");
    }

    @Test
    @DisplayName("Opción 8.3: informes → valor inventario muestra monto con Locale.US")
    void informes_valor_inventario() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(8, 0);
        when(view.leerEntero("Elige una opción")).thenReturn(3);
        when(service.calcularValorInventario()).thenReturn(1234.5);

        controller.run();

        // Debe imprimir "Valor total del inventario: $1,234.50"
        ArgumentCaptor<String> cap = ArgumentCaptor.forClass(String.class);
        verify(view, atLeastOnce()).mostrarLinea(cap.capture());
        String joined = String.join("\n", cap.getAllValues());
        assertTrue(joined.contains("Valor total del inventario: $1,234.50"));
    }

    @Test
    @DisplayName("Opción 8.4: informes → ranking de ventas imprime encabezado y al menos una fila")
    void informes_ranking() {
        when(view.mostrarMenuYLeerOpcion()).thenReturn(8, 0);
        when(view.leerEntero("Elige una opción")).thenReturn(4);

        var a = p("A", "Alfa");
        var b = p("B", "Beta");
        var ranking = List.of(Map.entry(a, 5), Map.entry(b, 2));
        when(service.getRankingVentas()).thenReturn(ranking);

        controller.run();

        // Verifica encabezado y alguna línea de detalle (usamos contains de Mockito)
        verify(view).mostrarLinea("Producto | Cantidad vendida");
        verify(view, atLeastOnce()).mostrarLinea(contains("A - Alfa | 5"));
        verify(view, atLeastOnce()).mostrarLinea(contains("B - Beta | 2"));
    }
}
