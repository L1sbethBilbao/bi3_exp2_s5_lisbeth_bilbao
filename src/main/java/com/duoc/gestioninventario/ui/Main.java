package com.duoc.gestioninventario.ui;

//lisbethBilbaoSemana4

import com.duoc.gestioninventario.application.InventarioService;
import com.duoc.gestioninventario.infrastructure.InMemoryProductoRepository;
import com.duoc.gestioninventario.ui.controller.InventarioController;
import com.duoc.gestioninventario.ui.view.ConsoleViewImpl;

/**
 * Punto de entrada de la aplicación de consola.
 * Crea las dependencias y ejecuta el controlador.
 */
public class Main {
    public static void main(String[] args) {
        InMemoryProductoRepository repo = new InMemoryProductoRepository();
        InventarioService service = new InventarioService(repo);
        ConsoleViewImpl view = new ConsoleViewImpl();
        InventarioController controller = new InventarioController(service, view);
        controller.run();
    }
}