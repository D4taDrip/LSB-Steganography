// src/main/java/com/example/lsbsteganography/gui/GUIController.java
package com.example.lsbsteganography.gui;

import com.example.lsbsteganography.core.BMPProcessor;
import com.example.lsbsteganography.core.LSBEmbedder;
import com.example.lsbsteganography.utils.AppLogger;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.Pos;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

/**
 * Контроллер графического интерфейса приложения.
 * Обрабатывает события и управляет компонентами интерфейса.
 */
public class GUIController {
    private final BMPProcessor bmpProcessor = new BMPProcessor();
    private final LSBEmbedder lsbEmbedder = new LSBEmbedder();

    // Уберите @FXML, если вы не используете FXML
    private TextField sourcePathField = new TextField();
    private TextField outputPathField = new TextField();
    private TextArea textArea = new TextArea();
    private ImageView originalImageView = new ImageView();
    private ImageView resultImageView = new ImageView();
    private ImageView lsbImageView = new ImageView();
    private Button embedButton = new Button("Встроить текст");

    /**
     * Обрабатывает событие нажатия на кнопку "Встроить текст".
     */
    public void handleEmbedAction() {
        AppLogger.info("Кнопка 'Встроить текст' нажата");
        processEmbedding();
    }

    /**
     * Обрабатывает событие нажатия на кнопку "Обзор" для исходного изображения.
     */
    public void handleBrowseSourceAction() {
        browseSourceImage();
    }

    /**
     * Обрабатывает событие нажатия на кнопку "Обзор" для сохранения результата.
     */
    public void handleBrowseOutputAction() {
        browseOutputImage();
    }

    /**
     * Открывает диалог выбора исходного изображения.
     */
    private void browseSourceImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите исходное BMP изображение");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("BMP файлы", "*.bmp"));

        Stage stage = (Stage) sourcePathField.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            sourcePathField.setText(selectedFile.getAbsolutePath());
            loadAndDisplayImage(selectedFile.getAbsolutePath(), originalImageView);
        }
    }

    /**
     * Открывает диалог выбора пути для сохранения результата.
     */
    private void browseOutputImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить результат как BMP");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("BMP файлы", "*.bmp"));

        Stage stage = (Stage) outputPathField.getScene().getWindow();
        File selectedFile = fileChooser.showSaveDialog(stage);

        if (selectedFile != null) {
            String filePath = selectedFile.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".bmp")) {
                filePath += ".bmp";
            }
            outputPathField.setText(filePath);
        }
    }

    /**
     * Обрабатывает процесс встраивания текста в изображение.
     */
    private void processEmbedding() {
        String sourcePath = sourcePathField.getText().trim();
        String outputPath = outputPathField.getText().trim();
        String textToEmbed = textArea.getText();

        if (!validateInputFields(sourcePath, outputPath, textToEmbed)) {
            return;
        }

        try {
            // Читаем исходное изображение как BufferedImage
            BufferedImage originalBufferedImage = bmpProcessor.readBMP(sourcePath);

            if (!validateTextLength(originalBufferedImage, textToEmbed)) {
                return;
            }

            // Встраиваем текст
            BufferedImage resultBufferedImage = lsbEmbedder.embedText(originalBufferedImage, textToEmbed);

            // Сохраняем результат как BMP
            bmpProcessor.writeBMP(resultBufferedImage, outputPath);

            // Преобразуем BufferedImage в JavaFX Image для отображения
            javafx.scene.image.Image originalFXImage = SwingFXUtils.toFXImage(originalBufferedImage, null);
            javafx.scene.image.Image resultFXImage = SwingFXUtils.toFXImage(resultBufferedImage, null);
            BufferedImage lsbBufferedImage = bmpProcessor.getLSBImage(resultBufferedImage); // Возвращает BufferedImage
            javafx.scene.image.Image lsbFXImage = SwingFXUtils.toFXImage(lsbBufferedImage, null); // Преобразуем в Image

            // Отображаем изображения
            originalImageView.setImage(originalFXImage);
            resultImageView.setImage(resultFXImage);
            lsbImageView.setImage(lsbFXImage);

            showInfoDialog("Текст успешно встроен в изображение и сохранен!");
            AppLogger.info("Текст успешно встроен в изображение и сохранен!");

        } catch (Exception ex) {
            showErrorDialog("Ошибка при обработке изображения: " + ex.getMessage());
            AppLogger.error("Error during embedding process", ex);
        }
    }

    /**
     * Загружает и отображает изображение.
     * @param imagePath Путь к изображению
     * @param imageView ImageView для отображения
     */
    private void loadAndDisplayImage(String imagePath, ImageView imageView) {
        try {
            BufferedImage bufferedImage = ImageIO.read(new File(imagePath));
            if (bufferedImage == null) {
                throw new IOException("Cannot read image: " + imagePath);
            }

            javafx.scene.image.Image fxImage = SwingFXUtils.toFXImage(bufferedImage, null);
            imageView.setImage(fxImage);
            AppLogger.info("Source image loaded successfully");
        } catch (Exception ex) {
            showErrorDialog("Ошибка при загрузке изображения: " + ex.getMessage());
            AppLogger.error("Error loading source image", ex);
        }
    }

    /**
     * Проверяет заполнение полей ввода.
     * @param sourcePath Путь к исходному изображению
     * @param outputPath Путь для сохранения
     * @param textToEmbed Текст для встраивания
     * @return true, если все поля заполнены, иначе false
     */
    private boolean validateInputFields(String sourcePath, String outputPath, String textToEmbed) {
        if (sourcePath.isEmpty() || outputPath.isEmpty() || textToEmbed.isEmpty()) {
            showErrorDialog("Пожалуйста, заполните все поля: путь к изображению, путь для сохранения и текст.");
            return false;
        }
        return true;
    }

    /**
     * Проверяет длину текста для встраивания.
     * @param originalImage Исходное изображение (BufferedImage)
     * @param textToEmbed Текст для встраивания
     * @return true, если текст можно встроить, иначе false
     */
    private boolean validateTextLength(BufferedImage originalImage, String textToEmbed) {
        if (!lsbEmbedder.canEmbedText(originalImage, textToEmbed)) {
            int maxLength = (originalImage.getWidth() * originalImage.getHeight() * 3 - 32) / 8;
            showErrorDialog(
                    "Текст слишком длинный для этого изображения.\n" +
                            "Максимальная длина: " + maxLength + " символов.\n" +
                            "Текущая длина: " + textToEmbed.length() + " символов."
            );
            return false;
        }
        return true;
    }

    /**
     * Показывает диалог с информационным сообщением.
     * @param message Сообщение для отображения
     */
    private void showInfoDialog(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Показывает диалог с сообщением об ошибке.
     * @param message Сообщение об ошибке
     */
    private void showErrorDialog(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // --- НОВЫЙ МЕТОД: Создание основной панели интерфейса ---
    /**
     * Создает основную панель интерфейса.
     * @return BorderPane с компоновкой интерфейса
     */
    public BorderPane createMainPane() {
        BorderPane mainPane = new BorderPane();
        Label loadingLabel = new Label("Loading interface...");
        mainPane.setCenter(loadingLabel);

        // Выполняем тяжёлые операции в фоне, чтобы UI не "завис"
        Platform.runLater(() -> {
            VBox controlPanel = createControlPanel();
            HBox imagePanel = createImagePanel();

            // Убираем ScrollPane — просто добавляем HBox в центр
            mainPane.setLeft(controlPanel);
            mainPane.setCenter(imagePanel);

            // Убираем заглушку
            mainPane.setCenter(imagePanel);
        });

        return mainPane;
    }

    // --- ВСПОМОГАТЕЛЬНЫЙ МЕТОД: Создание панели управления ---
    private VBox createControlPanel() {
        Label sourceLabel = createLabelWithBoldFont("Путь к исходному изображению:");
        HBox sourcePanel = new HBox(10.0, sourcePathField, browseSourceButton());
        sourcePanel.setAlignment(Pos.CENTER_LEFT);

        Label outputLabel = createLabelWithBoldFont("Путь для сохранения:");
        HBox outputPanel = new HBox(10.0, outputPathField, browseOutputButton());
        outputPanel.setAlignment(Pos.CENTER_LEFT);

        Label textLabel = createLabelWithBoldFont("Текст для встраивания:");
        ScrollPane textScrollPane = new ScrollPane(textArea);
        textScrollPane.setPrefHeight(100.0);
        textScrollPane.setFitToWidth(true);

        VBox controlPanel = new VBox(10.0);
        controlPanel.setPadding(new Insets(10.0));
        controlPanel.getChildren().addAll(
                sourceLabel,
                sourcePanel,
                outputLabel,
                outputPanel,
                textLabel,
                textScrollPane,
                embedButton
        );

        return controlPanel;
    }

    // --- ВСПОМОГАТЕЛЬНЫЙ МЕТОД: Создание панели изображений ---
    private HBox createImagePanel() {
        VBox originalBox = createImageDisplayBox("Оригинальное изображение", originalImageView);
        VBox resultBox = createImageDisplayBox("Изображение с вложением", resultImageView);
        VBox lsbBox = createImageDisplayBox("Младшие биты", lsbImageView);

        HBox imagePanel = new HBox(20.0);
        imagePanel.setAlignment(Pos.CENTER);
        imagePanel.setPadding(new Insets(10.0));

        //  Фиксируем размер HBox
        double totalWidth = 3 * 300 + 2 * 20 + 2 * 10; // 3 колонки + отступы между ними + padding
        double totalHeight = 400 + 2 * 10;             // высота колонки + padding сверху и снизу

        imagePanel.setMinSize(totalWidth, totalHeight);
        imagePanel.setPrefSize(totalWidth, totalHeight);
        imagePanel.setMaxSize(totalWidth, totalHeight);

        imagePanel.getChildren().addAll(originalBox, resultBox, lsbBox);

        return imagePanel;
    }

    // --- ВСПОМОГАТЕЛЬНЫЙ МЕТОД: Создание контейнера для одного изображения ---
    private VBox createImageDisplayBox(String title, ImageView imageView) {
        Label label = new Label(title);
        label.setAlignment(Pos.CENTER);

        VBox box = new VBox(5.0);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-border-color: gray; -fx-border-width: 1px;");
        box.setPadding(new Insets(5.0));

        //  Фиксируем размер VBox
        double width = 300;
        double height = 400;

        box.setMinSize(width, height);
        box.setPrefSize(width, height);
        box.setMaxSize(width, height);

        //  Настройка ImageView — фиксируем масштаб и соотношение сторон
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(width - 20);     // отступы
        imageView.setFitHeight(height - 80);   // минус заголовок и отступы
        imageView.setSmooth(false);

        box.getChildren().addAll(label, imageView);

        return box;
    }

    // --- ВСПОМОГАТЕЛЬНЫЙ МЕТОД: Создание метки с жирным шрифтом ---
    private Label createLabelWithBoldFont(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 12.0));
        return label;
    }

    // --- ВСПОМОГАТЕЛЬНЫЙ МЕТОД: Создание кнопки "Обзор" для исходного изображения ---
    private Button browseSourceButton() {
        Button button = new Button("Обзор");
        button.setOnAction(event -> handleBrowseSourceAction());
        return button;
    }

    // --- ВСПОМОГАТЕЛЬНЫЙ МЕТОД: Создание кнопки "Обзор" для сохранения ---
    private Button browseOutputButton() {
        Button button = new Button("Обзор");
        button.setOnAction(event -> handleBrowseOutputAction());
        return button;
    }

    // --- МЕТОД: Получить кнопку "Встроить текст" ---
    public Button getEmbedButton() {
        return embedButton;
    }
}
