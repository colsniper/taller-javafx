package co.edu.javeriana.fastbite.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gestiona la colección de pedidos y el catálogo de productos.
 *
 * GRASP Creator      — crea instancias de Pedido porque las contiene y tiene
 *                      la información necesaria (precio del catálogo).
 * GRASP Information Expert — conoce el total global de todos los pedidos.
 * SOLID SRP          — responsabilidad única: gestionar la lista de pedidos.
 *
 * [Ejercicio 2] Método limpiarTodo() para eliminar todos los pedidos.
 * [Ejercicio 3] Se reemplazó ArrayList por ObservableList<Pedido> para permitir
 *               que la vista se actualice automáticamente mediante el patrón
 *               Observer de JavaFX (Properties & Bindings).
 */
public class GestorPedidos {

    /**
     * [Ejercicio 3] ObservableList permite que cualquier componente JavaFX
     * (como ListView) escuche cambios en la lista sin necesidad de actualizaciones
     * manuales. Esto reduce el acoplamiento entre vista y modelo.
     */
    private final ObservableList<Pedido> pedidos;
    private final Map<String, Double>    catalogo;

    public GestorPedidos() {
        this.pedidos  = FXCollections.observableArrayList();
        this.catalogo = new LinkedHashMap<>();
        inicializarCatalogo();
    }

    private void inicializarCatalogo() {
        catalogo.put("Hamburguesa Clásica",  9000.0);
        catalogo.put("Hamburguesa Doble",   13500.0);
        catalogo.put("Papas Fritas",         5500.0);
        catalogo.put("Combo Familiar",      35000.0);
        catalogo.put("Bebida Grande",        4000.0);
        catalogo.put("Helado",               3500.0);
    }

    // ── Operaciones CRUD ─────────────────────────────────────────────────────

    /**
     * GRASP Creator: GestorPedidos crea Pedidos porque:
     * (1) los contiene/agrega, y
     * (2) posee los datos de inicialización (precio del catálogo).
     *
     * [Ejercicio 1] Se agregó el parámetro 'mesa'.
     */
    public void agregarPedido(String cliente, String producto,
                              int cantidad, int mesa) {
        double precio     = catalogo.getOrDefault(producto, 0.0);
        Pedido nuevoPedido = new Pedido(cliente, producto, cantidad, precio, mesa);
        pedidos.add(nuevoPedido);
    }

    public void eliminarPedido(Pedido pedido) {
        pedidos.remove(pedido);
    }

    /**
     * [Ejercicio 2] Elimina todos los pedidos de la lista.
     * La lógica de "limpiar" pertenece al MODELO porque:
     * - Es GestorPedidos quien posee y administra la colección (Information Expert).
     * - El controlador sólo debe delegar la acción, no conocer la estructura interna.
     * Esto respeta SRP: el controlador coordina, el modelo almacena.
     */
    public void limpiarTodo() {
        pedidos.clear();
    }

    // ── Consultas ────────────────────────────────────────────────────────────

    /**
     * [Ejercicio 3] Retorna la ObservableList directamente para permitir binding.
     * Nota: a diferencia del código base (que retornaba una copia defensiva con
     * new ArrayList<>), aquí exponemos la lista observable real para que el
     * ListView pueda escuchar sus cambios automáticamente.
     * El control de escritura está garantizado: solo GestorPedidos puede
     * agregar/eliminar elementos.
     */
    public ObservableList<Pedido> getPedidos() {
        return pedidos;
    }

    public List<String> getNombresProductos() {
        return new ArrayList<>(catalogo.keySet());
    }

    /**
     * GRASP Information Expert: GestorPedidos conoce todos los pedidos,
     * por lo tanto es el experto para calcular el total global.
     */
    public double calcularTotal() {
        double total = 0;
        for (Pedido p : pedidos) {
            total += p.getSubtotal();
        }
        return total;
    }
}
