package co.edu.javeriana.fastbite;

import co.edu.javeriana.fastbite.controller.PedidoController;
import co.edu.javeriana.fastbite.model.GestorPedidos;
import co.edu.javeriana.fastbite.view.PedidoView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Modelo
        GestorPedidos gestor = new GestorPedidos();

        // 2. Controlador (recibe el modelo — inyección de dependencias)
        PedidoController controller = new PedidoController(gestor);

        // 3. Vista (recibe el controlador — Low Coupling: la vista no conoce GestorPedidos)
        PedidoView view = new PedidoView(controller);

        // 4. Configurar ventana
        Scene scene = new Scene(view.getRoot(), 540, 540);
        primaryStage.setTitle("FastBite Order Manager");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
