package co.edu.javeriana.fastbite.view;

import co.edu.javeriana.fastbite.controller.PedidoController;
import co.edu.javeriana.fastbite.model.Pedido;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Vista MVC: construye la UI con controles JavaFX y registra los handlers de eventos.
 *
 * SOLID SRP      — responsabilidad única: presentación e interacción con el usuario.
 * GRASP Low Coupling — solo conoce a PedidoController, nunca a GestorPedidos.
 *
 * [Ejercicio 1] Campo txtMesa para ingresar el número de mesa (1–10).
 * [Ejercicio 2] Botón 'Limpiar Todo' que invoca controller.limpiarTodo().
 * [Ejercicio 3] El ListView se vincula directamente a la ObservableList del modelo
 *               mediante setItems(). El total se actualiza con un ListChangeListener.
 *               Esto elimina la necesidad de llamar actualizarVista() manualmente.
 */
public class PedidoView {

    private final PedidoController controller;
    private VBox root;

    // Controles de entrada
    private TextField       txtCliente;
    private ComboBox<String> cmbProducto;
    private TextField       txtCantidad;
    private TextField       txtMesa;     // [Ejercicio 1]

    // Controles de salida
    private ListView<Pedido> listPedidos;
    private Label            lblTotal;
    private Label            lblMensaje;

    public PedidoView(PedidoController controller) {
        this.controller = controller;
        construirUI();
        vincularObservables(); // [Ejercicio 3]
    }

    // ── Construcción de la interfaz ──────────────────────────────────────────

    private void construirUI() {
        root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // --- Título ---
        Label titulo = new Label("FastBite Order Manager");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titulo.setTextFill(Color.web("#1F4E79"));

        // --- Formulario de entrada ---
        GridPane form = crearFormulario();

        Button btnAgregar = new Button("✔  Agregar Pedido");
        btnAgregar.setStyle("-fx-background-color:#2E75B6; -fx-text-fill:white; "
                + "-fx-font-weight:bold; -fx-padding:6 14;");
        btnAgregar.setOnAction(e -> manejarAgregarPedido());

        lblMensaje = new Label("");
        lblMensaje.setTextFill(Color.RED);

        // --- Lista de pedidos ---
        listPedidos = new ListView<>();
        listPedidos.setPrefHeight(180);

        // --- Botones de acción sobre la lista ---
        Button btnEliminar = new Button("✖  Eliminar Seleccionado");
        btnEliminar.setStyle("-fx-background-color:#C0392B; -fx-text-fill:white; "
                + "-fx-padding:6 14;");
        btnEliminar.setOnAction(e -> manejarEliminarPedido());

        // [Ejercicio 2] Botón Limpiar Todo
        Button btnLimpiar = new Button("🗑  Limpiar Todo");
        btnLimpiar.setStyle("-fx-background-color:#7F8C8D; -fx-text-fill:white; "
                + "-fx-padding:6 14;");
        btnLimpiar.setOnAction(e -> manejarLimpiarTodo());

        HBox botonesAccion = new HBox(10, btnEliminar, btnLimpiar);
        botonesAccion.setAlignment(Pos.CENTER_LEFT);

        // --- Total acumulado ---
        lblTotal = new Label("Total acumulado: $0");
        lblTotal.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        lblTotal.setTextFill(Color.web("#1E6B2E"));

        root.getChildren().addAll(
                titulo, form, btnAgregar, lblMensaje,
                new Separator(), listPedidos, botonesAccion, lblTotal
        );
    }

    private GridPane crearFormulario() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.setPadding(new Insets(12));
        form.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; "
                + "-fx-border-radius: 4;");

        txtCliente = new TextField();
        txtCliente.setPromptText("Nombre del cliente");

        cmbProducto = new ComboBox<>();
        cmbProducto.getItems().addAll(controller.getProductosDisponibles());
        cmbProducto.setPromptText("Seleccione un producto");
        cmbProducto.setPrefWidth(220);

        txtCantidad = new TextField("1");
        txtCantidad.setPrefWidth(60);

        // [Ejercicio 1]
        txtMesa = new TextField();
        txtMesa.setPromptText("1 – 10");
        txtMesa.setPrefWidth(60);

        form.add(new Label("Cliente:"),     0, 0);  form.add(txtCliente,  1, 0);
        form.add(new Label("Producto:"),    0, 1);  form.add(cmbProducto, 1, 1);
        form.add(new Label("Cantidad:"),    0, 2);  form.add(txtCantidad, 1, 2);
        form.add(new Label("Mesa (1–10):"), 0, 3);  form.add(txtMesa,     1, 3); // [Ejercicio 1]

        return form;
    }

    // ── Ejercicio 3: vincular ObservableList al ListView ─────────────────────

    /**
     * [Ejercicio 3]
     * setItems() vincula el ListView directamente a la ObservableList de pedidos.
     * Cada vez que el modelo agregue o elimine un Pedido, el ListView se actualiza
     * AUTOMÁTICAMENTE sin necesidad de llamar actualizarVista().
     *
     * Adicionalmente, un ListChangeListener actualiza el label del total.
     * Esto aplica el patrón Observer de JavaFX: la vista OBSERVA al modelo.
     *
     * Mejora en el acoplamiento:
     * - Antes: la vista debía "preguntar" al modelo tras cada acción (pull).
     * - Ahora: el modelo "notifica" a la vista automáticamente (push/reactive).
     */
    private void vincularObservables() {
        // Binding directo: cualquier cambio en la lista se refleja en el ListView
        listPedidos.setItems(controller.getPedidos());

        // Listener para recalcular el total cuando la lista cambie
        controller.getPedidos().addListener((ListChangeListener<Pedido>) change ->
                actualizarTotal()
        );
    }

    // ── Handlers de eventos ──────────────────────────────────────────────────

    private void manejarAgregarPedido() {
        boolean exito = controller.agregarPedido(
                txtCliente.getText(),
                cmbProducto.getValue(),
                txtCantidad.getText(),
                txtMesa.getText()       // [Ejercicio 1]
        );

        if (exito) {
            lblMensaje.setText("");
            txtCliente.clear();
            cmbProducto.setValue(null);
            txtCantidad.setText("1");
            txtMesa.clear();
            // No se necesita actualizarVista() — el Observer lo hace solo [Ejercicio 3]
        } else {
            lblMensaje.setText(
                    "⚠  Verifique los campos: Mesa debe ser un número entre 1 y 10.");
        }
    }

    private void manejarEliminarPedido() {
        Pedido seleccionado = listPedidos.getSelectionModel().getSelectedItem();
        controller.eliminarPedido(seleccionado);
        // ListView y total se actualizan automáticamente [Ejercicio 3]
    }

    /** [Ejercicio 2] */
    private void manejarLimpiarTodo() {
        controller.limpiarTodo();
        // ListView y total se actualizan automáticamente [Ejercicio 3]
    }

    /** Actualiza solo el label del total (invocado por el ListChangeListener). */
    private void actualizarTotal() {
        lblTotal.setText(String.format("Total acumulado: $%.0f",
                controller.getTotal()));
    }

    public VBox getRoot() {
        return root;
    }
}
