package com.duoc.gestioninventario.domain;

//lisbethBilbaoSemana4

import java.util.Objects;

/**
 * Representa un producto en el inventario.
 * Cada producto tiene un identificador único, datos básicos y reglas de validación.
 */
public class Producto {
    /** Identificador único del producto (autogenerado por el sistema). */
    private final String id;
    /** Nombre del producto. */
    private String nombre;
    /** Descripción breve del producto. */
    private String descripcion;
    /** Precio unitario del producto (no negativo). */
    private double precio;
    /** Cantidad disponible en inventario (no negativa). */
    private int stock;
    /** Categoría del producto (ej: Electrónica, Ropa, etc.). */
    private String categoria;

    /**
     * Crea un producto con todos sus datos.
     * @param id Identificador único
     * @param nombre Nombre del producto
     * @param descripcion Breve descripción
     * @param precio Precio unitario (no negativo)
     * @param stock Cantidad en inventario (no negativa)
     * @param categoria Categoría a la que pertenece
     */
    public Producto(String id, String nombre, String descripcion, double precio, int stock, String categoria) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID no puede ser vacío");
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Nombre no puede ser vacío");
        if (descripcion == null) throw new IllegalArgumentException("Descripción no puede ser nula");
        if (precio < 0) throw new IllegalArgumentException("Precio no puede ser negativo");
        if (stock < 0) throw new IllegalArgumentException("Stock no puede ser negativo");
        if (categoria == null || categoria.isBlank()) throw new IllegalArgumentException("Categoría no puede ser vacía");
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.descripcion = descripcion.trim();
        this.precio = precio;
        this.stock = stock;
        this.categoria = categoria.trim();
    }

    /** @return ID único del producto */
    public String getId() { return id; }
    /** @return Nombre del producto */
    public String getNombre() { return nombre; }
    /** @return Descripción del producto */
    public String getDescripcion() { return descripcion; }
    /** @return Precio unitario */
    public double getPrecio() { return precio; }
    /** @return Cantidad disponible */
    public int getStock() { return stock; }
    /** @return Categoría del producto */
    public String getCategoria() { return categoria; }

    /** Cambia el nombre del producto. */
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Nombre no puede ser vacío");
        this.nombre = nombre.trim();
    }

    /** Cambia la descripción del producto. */
    public void setDescripcion(String descripcion) {
        if (descripcion == null) throw new IllegalArgumentException("Descripción no puede ser nula");
        this.descripcion = descripcion.trim();
    }

    /**
     * Cambia el precio del producto.
     * @param nuevoPrecio Nuevo precio (debe ser ≥ 0)
     */
    public void actualizarPrecio(double nuevoPrecio) {
        if (nuevoPrecio < 0) throw new IllegalArgumentException("Precio no puede ser negativo");
        this.precio = nuevoPrecio;
    }

    /**
     * Ajusta el stock sumando o restando.
     * @param delta Valor a sumar/restar al stock
     */
    public void ajustarStock(int delta) {
        int nuevo = this.stock + delta;
        if (nuevo < 0) throw new IllegalArgumentException("El stock no puede quedar negativo");
        this.stock = nuevo;
    }

    /**
     * Establece un nuevo stock absoluto.
     * @param nuevoStock Cantidad (≥ 0)
     */
    public void setStock(int nuevoStock) {
        if (nuevoStock < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
        this.stock = nuevoStock;
    }

    /** Cambia la categoría del producto. */
    public void setCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) throw new IllegalArgumentException("Categoría no puede ser vacía");
        this.categoria = categoria.trim();
    }

    /** @return Representación legible del producto para mostrar en consola. */
    @Override
    public String toString() {
        return String.format("[%s] %s - %s | %s | $%.2f | stock=%d",
                id, nombre, descripcion, categoria, precio, stock);
    }

    /** Dos productos son iguales si tienen el mismo ID. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        Producto producto = (Producto) o;
        return id.equals(producto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}