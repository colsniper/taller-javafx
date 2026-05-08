package co.edu.javeriana.fastbite.controller;

import co.edu.javeriana.fastbite.model.GestorPedidos;
import co.edu.javeriana.fastbite.model.Pedido;
import javafx.collections.ObservableList;

import java.util.List;

/**
 * Controlador MVC: recibe eventos de la vista y coordina el modelo.
 *
 * GRASP Controller — maneja los eventos del sistema relacionados con pedidos.
 *                    Es un "Use Case Controller": no contiene lógica de negocio,
 *                    solo coordina las llamadas al modelo.
 * SOLID SRP        — responsabilidad única: ser el intermediario entre vista y modelo.
 * SOLID DIP        — depende de GestorPedidos recibido por inyección, no lo crea.
 *
 * [Ejercicio 1] agregarPedido() valida y acepta el número de mesa.
 * [Ejercicio 2] limpiarTodo() delega al modelo la limpieza de la lista.
 * [Ejercicio 3] getPedidos() retorna ObservableList para binding directo en la vista.
 */
public class PedidoController {

    private final GestorPedidos gestor;

    /** SOLID DIP: la dependencia es inyectada desde MainApp, no instanciada aquí. */
    public PedidoController(GestorPedidos gestor) {
        this.gestor = gestor;
    }

    // ── Manejo de eventos ────────────────────────────────────────────────────

    /**
     * Maneja el evento 'Agregar Pedido'.
     * Valida los datos de entrada antes de delegar al modelo.
     *
     * [Ejercicio 1] Se agregó validación del número de mesa (rango 1–10).
     *
     * @return true si el pedido se agregó exitosamente, false si hay errores.
     */
    public boolean agregarPedido(String cliente, String producto,
                                 String cantidadStr, String mesaStr) {
        if (cliente  == null || cliente.trim().isEmpty())  return false;
        if (producto == null || producto.isEmpty())        return false;

        try {
            int cantidad = Integer.parseInt(cantidadStr.trim());
            if (cantidad <= 0) return false;

            // [Ejercicio 1] Validación del número de mesa
            int mesa = Integer.parseInt(mesaStr.trim());
            if (mesa < 1 || mesa > 10) return false;

            gestor.agregarPedido(cliente.trim(), producto, cantidad, mesa);
            return true;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Maneja el evento 'Eliminar Pedido'. */
    public void eliminarPedido(Pedido pedido) {
        if (pedido != null) {
            gestor.eliminarPedido(pedido);
        }
    }

    /**
     * [Ejercicio 2] Maneja el evento 'Limpiar Todo'.
     * El controlador delega al modelo: no tiene lógica propia de limpieza.
     */
    public void limpiarTodo() {
        gestor.limpiarTodo();
    }

    // ── Consultas para la vista ──────────────────────────────────────────────

    /**
     * [Ejercicio 3] Retorna la ObservableList real para que la vista pueda
     * realizar binding directo con el ListView.
     */
    public ObservableList<Pedido> getPedidos() {
        return gestor.getPedidos();
    }

    public List<String> getProductosDisponibles() {
        return gestor.getNombresProductos();
    }

    public double getTotal() {
        return gestor.calcularTotal();
    }
}
