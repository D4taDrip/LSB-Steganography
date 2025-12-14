// src/main/java/com/example/lsbsteganography/core/BMPProcessor.java
package com.example.lsbsteganography.core;

import com.example.lsbsteganography.utils.AppLogger;
import javafx.scene.image.WritableImage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Обработчик BMP-изображений.
 * Работает с BufferedImage для обработки, конвертирует в Image только при необходимости.
 */
public class BMPProcessor {

    /**
     * Читает BMP-изображение как BufferedImage.
     * @param imagePath Путь к файлу
     * @return BufferedImage
     * @throws IOException Если файл не существует или не может быть прочитан
     */
    public BufferedImage readBMP(String imagePath) throws IOException {
        AppLogger.info("Reading BMP image from: " + imagePath);
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            throw new IOException("File does not exist: " + imagePath);
        }

        BufferedImage bufferedImage = ImageIO.read(imageFile);
        if (bufferedImage == null) {
            throw new IOException("Cannot read image: " + imagePath);
        }

        AppLogger.info("Successfully read BMP image. Size: " + bufferedImage.getWidth() + "x" + bufferedImage.getHeight());
        return bufferedImage;
    }

    /**
     * Сохраняет BufferedImage как BMP-файл.
     * @param bufferedImage Изображение для сохранения
     * @param outputPath Путь для сохранения
     * @throws IOException Если не удалось записать файл
     */
    public void writeBMP(BufferedImage bufferedImage, String outputPath) throws IOException {
        AppLogger.info("Writing BMP image to: " + outputPath);
        File outputFile = new File(outputPath);

        ImageIO.write(bufferedImage, "BMP", outputFile);
        AppLogger.info("Successfully wrote BMP image");
    }

    /**
     * Создаёт изображение, визуализирующее младшие биты (LSB) исходного изображения.
     * @param originalImage Исходное изображение (BufferedImage)
     * @return BufferedImage с визуализацией LSB
     */
    public BufferedImage getLSBImage(BufferedImage originalImage) {
        AppLogger.info("Creating LSB visualization image");

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Создаём новое изображение с тем же размером
        BufferedImage lsbImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;

                // Извлекаем младшие биты
                int lsbRed = red & 1;
                int lsbGreen = green & 1;
                int lsbBlue = blue & 1;

                // Преобразуем в 0 или 255 для визуализации
                int newRed = lsbRed == 1 ? 255 : 0;
                int newGreen = lsbGreen == 1 ? 255 : 0;
                int newBlue = lsbBlue == 1 ? 255 : 0;

                int newRGB = (newRed << 16) | (newGreen << 8) | newBlue;
                lsbImage.setRGB(x, y, newRGB);
            }
        }

        AppLogger.info("LSB visualization created successfully");
        return lsbImage;
    }

    /**
     * Преобразует BufferedImage в JavaFX Image для отображения.
     *
     * @param bufferedImage Исходное изображение
     * @return JavaFX Image
     */
    public WritableImage bufferedImageToFXImage(BufferedImage bufferedImage) {
        return javafx.embed.swing.SwingFXUtils.toFXImage(bufferedImage, null);
    }
}