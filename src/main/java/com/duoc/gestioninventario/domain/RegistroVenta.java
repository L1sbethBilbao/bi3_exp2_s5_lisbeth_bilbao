package com.duoc.gestioninventario.domain;

//lisbethBilbaoSemana4

import java.time.LocalDateTime;

/**
 * Registro simple de una venta de un producto específico.
 */
public class RegistroVenta {
    private final String productoId;
    private final int cantidad;
    private final double precioUnitario;
    private final LocalDateTime fechaHora;

    public RegistroVenta(String productoId, int cantidad, double precioUnitario, LocalDateTime fechaHora) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.fechaHora = fechaHora;
    }

    public String getProductoId() { return productoId; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public LocalDateTime getFechaHora() { return fechaHora; }
}