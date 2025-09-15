package com.duoc.gestioninventario.ui.view;

//lisbethBilbaoSemana4

import com.duoc.gestioninventario.domain.Producto;
import java.util.List;

/**
 * Define la interacción por consola.
 * Incluye métodos para selección por índice y detalle.
 */
public interface ConsoleView {
    int mostrarMenuYLeerOpcion();

    /** Lee datos para crear un producto (sin ID). */
    DatosProductoInput leerDatosProducto();

    String leerTexto(String label);

    double leerDouble(String label);

    int leerEntero(String label);

    String leerCategoria(String label);

    void mostrarListado(List<Producto> productos);

    void mostrarListadoConIndices(List<Producto> productos);

    int leerIndiceSeleccion(int maxExclusive);

    void mostrarDetalleProducto(Producto p);

    void mostrarLinea(String msg);
}