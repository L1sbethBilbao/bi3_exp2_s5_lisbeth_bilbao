package com.duoc.gestioninventario.ui.view;

//lisbethBilbaoSemana4

/**
 * Estructura simple para capturar datos de un producto
 * sin incluir el ID (el ID lo genera el sistema).
 */
public class DatosProductoInput {
    private final String nombre;
    private final String descripcion;
    private final double precio;
    private final int stock;
    private final String categoria;

    public DatosProductoInput(String nombre, String descripcion, double precio, int stock, String categoria) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.categoria = categoria;
    }

    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getCategoria() { return categoria; }
}