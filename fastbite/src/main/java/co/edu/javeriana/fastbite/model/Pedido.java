package co.edu.javeriana.fastbite.model;

/**
 * Entidad que representa un pedido en FastBite.
 *
 * GRASP: Information Expert — conoce sus propios datos y sabe calcular su subtotal.
 * SOLID SRP — responsabilidad única: almacenar y exponer los datos de un pedido.
 *
 * [Ejercicio 1] Se agregó el atributo 'mesa' (número de mesa entre 1 y 10).
 */
public class Pedido {

    private String cliente;
    private String producto;
    private int cantidad;
    private double precioUnitario;
    private int mesa; // Ejercicio 1: número de mesa

    // Constructor
    public Pedido(String cliente, String producto, int cantidad,
                  double precioUnitario, int mesa) {
        this.cliente       = cliente;
        this.producto      = producto;
        this.cantidad      = cantidad;
        this.precioUnitario = precioUnitario;
        this.mesa          = mesa;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getCliente()          { return cliente; }
    public String getProducto()         { return producto; }
    public int    getCantidad()         { return cantidad; }
    public double getPrecioUnitario()   { return precioUnitario; }
    public int    getMesa()             { return mesa; } // Ejercicio 1

    /**
     * GRASP Information Expert:
     * Pedido conoce su cantidad y su precioUnitario, por lo tanto ES el experto
     * para calcular el subtotal. No tendría sentido delegarlo a GestorPedidos,
     * ya que eso aumentaría el acoplamiento innecesariamente.
     */
    public double getSubtotal() {
        return cantidad * precioUnitario;
    }

    @Override
    public String toString() {
        return String.format("Mesa %d | %s — %s x%d   $%.0f",
                mesa, cliente, producto, cantidad, getSubtotal());
    }
}
