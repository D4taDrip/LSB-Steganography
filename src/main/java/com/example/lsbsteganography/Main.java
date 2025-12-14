// src/main/java/com/example/lsbsteganography/Main.java
package com.example.lsbsteganography;

import com.example.lsbsteganography.gui.GUIController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("LSB Steganography");

        // Создаём контроллер
        GUIController controller = new GUIController();

        // Привязываем обработчик к кнопке
        controller.getEmbedButton().setOnAction(event -> controller.handleEmbedAction());

        // Создаём интерфейс
        BorderPane root = controller.createMainPane();
        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}