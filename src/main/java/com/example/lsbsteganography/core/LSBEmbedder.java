// src/main/java/com/example/lsbsteganography/core/LSBEmbedder.java
package com.example.lsbsteganography.core;

import com.example.lsbsteganography.utils.AppLogger;

import java.awt.image.BufferedImage;

/**
 * Класс для встраивания текста в изображение по алгоритму НЗБ.
 * Работает с BufferedImage — для совместимости с BMPProcessor и GUIController.
 */
public class LSBEmbedder {

    /**
     * Встраивает текст в изображение по алгоритму НЗБ.
     * @param originalImage Исходное изображение (BufferedImage)
     * @param text Текст для встраивания
     * @return Новое изображение (BufferedImage) с встроенным текстом
     */
    public BufferedImage embedText(BufferedImage originalImage, String text) {
        AppLogger.info("Embedding text into image. Text length in chars: " + text.length() + ", in bytes: " + text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);

        if (!canEmbedText(originalImage, text)) {
            throw new IllegalArgumentException("Text is too long for this image");
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Создаём копию изображения
        BufferedImage resultImage = new BufferedImage(width, height, originalImage.getType());
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                resultImage.setRGB(x, y, originalImage.getRGB(x, y));
            }
        }

        // Подготавливаем биты текста
        boolean[] textBits = stringToBooleanArray(text);
        int textLengthInBytes = text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length; // ← ВАЖНО!
        boolean[] lengthBits = intToBooleanArray(textLengthInBytes, 32); // 32 бита для длины

        int bitIndex = 0;

        // Встраиваем длину текста (32 бита)
        for (int i = 0; i < 32 && bitIndex < width * height * 3; i++) {
            int pixelX = bitIndex / (width * 3);
            int pixelY = (bitIndex % (width * 3)) / 3;
            int colorIndex = bitIndex % 3; // 0-red, 1-green, 2-blue

            int rgb = resultImage.getRGB(pixelX, pixelY);
            int red = (rgb >> 16) & 0xFF;
            int green = (rgb >> 8) & 0xFF;
            int blue = rgb & 0xFF;

            int newRed = red;
            int newGreen = green;
            int newBlue = blue;

            if (colorIndex == 0) {
                newRed = (red & 0xFE) | (lengthBits[i] ? 1 : 0);
            } else if (colorIndex == 1) {
                newGreen = (green & 0xFE) | (lengthBits[i] ? 1 : 0);
            } else if (colorIndex == 2) {
                newBlue = (blue & 0xFE) | (lengthBits[i] ? 1 : 0);
            }

            int newRGB = (newRed << 16) | (newGreen << 8) | newBlue;
            resultImage.setRGB(pixelX, pixelY, newRGB);

            bitIndex++;
        }

        // Встраиваем сам текст
        for (int i = 0; i < textBits.length && bitIndex < width * height * 3; i++) {
            int pixelX = bitIndex / (width * 3);
            int pixelY = (bitIndex % (width * 3)) / 3;
            int colorIndex = bitIndex % 3;

            int rgb = resultImage.getRGB(pixelX, pixelY);
            int red = (rgb >> 16) & 0xFF;
            int green = (rgb >> 8) & 0xFF;
            int blue = rgb & 0xFF;

            int newRed = red;
            int newGreen = green;
            int newBlue = blue;

            if (colorIndex == 0) {
                newRed = (red & 0xFE) | (textBits[i] ? 1 : 0);
            } else if (colorIndex == 1) {
                newGreen = (green & 0xFE) | (textBits[i] ? 1 : 0);
            } else if (colorIndex == 2) {
                newBlue = (blue & 0xFE) | (textBits[i] ? 1 : 0);
            }

            int newRGB = (newRed << 16) | (newGreen << 8) | newBlue;
            resultImage.setRGB(pixelX, pixelY, newRGB);

            bitIndex++;
        }

        AppLogger.info("Text successfully embedded into image");
        return resultImage;
    }

    /**
     * Извлекает текст из изображения.
     * @param image Изображение с встроенным текстом (BufferedImage)
     * @return Извлеченный текст
     */
    public String extractText(BufferedImage image) {
        AppLogger.info("Extracting text from image");

        int width = image.getWidth();
        int height = image.getHeight();

        // Извлекаем длину текста (32 бита)
        boolean[] lengthBits = new boolean[32];
        int bitIndex = 0;

        for (int i = 0; i < 32; i++) {
            int pixelX = bitIndex / (width * 3);
            int pixelY = (bitIndex % (width * 3)) / 3;
            int colorIndex = bitIndex % 3;

            int rgb = image.getRGB(pixelX, pixelY);
            int value = getColorValueFromPixel(rgb, colorIndex);

            lengthBits[i] = (value & 1) == 1;
            bitIndex++;
        }

        int textLengthInBytes = booleanArrayToInt(lengthBits); // ← Это количество байтов!
        AppLogger.info("Extracted text length in bytes: " + textLengthInBytes);

        // Извлекаем сам текст (textLengthInBytes * 8 битов)
        boolean[] textBits = new boolean[textLengthInBytes * 8];
        for (int i = 0; i < textLengthInBytes * 8; i++) {
            int pixelX = bitIndex / (width * 3);
            int pixelY = (bitIndex % (width * 3)) / 3;
            int colorIndex = bitIndex % 3;

            int rgb = image.getRGB(pixelX, pixelY);
            int value = getColorValueFromPixel(rgb, colorIndex);

            textBits[i] = (value & 1) == 1;
            bitIndex++;
        }

        String extractedText = booleanArrayToString(textBits, textLengthInBytes); // ← Передаём байты
        AppLogger.info("Successfully extracted text: " + extractedText);
        return extractedText;
    }

    /**
     * Проверяет, можно ли встроить текст в изображение.
     * @param image Изображение для проверки (BufferedImage)
     * @param text Текст для встраивания
     * @return true, если текст можно встроить, иначе false
     */
    public boolean canEmbedText(BufferedImage image, String text) {
        byte[] bytes = text.getBytes(java.nio.charset.StandardCharsets.UTF_8); // ← ВАЖНО!
        int textLengthInBytes = bytes.length;
        int maxTextLengthInBytes = ((image.getWidth() * image.getHeight() * 3) - 32) / 8;
        if (maxTextLengthInBytes <= 0) {
            return false;
        }
        boolean result = textLengthInBytes <= maxTextLengthInBytes;
        AppLogger.info("Can embed text: " + result + " (max bytes: " + maxTextLengthInBytes + ", actual bytes: " + textLengthInBytes + ")");
        return result;
    }

    /**
     * Получает значение цвета (0-255) из компонента RGB.
     * @param rgb Цвет в формате int (ARGB)
     * @param colorIndex Индекс цвета (0-red, 1-green, 2-blue)
     * @return Значение цвета (0-255)
     */
    private int getColorValueFromPixel(int rgb, int colorIndex) {
        switch (colorIndex) {
            case 0: return (rgb >> 16) & 0xFF; // Red
            case 1: return (rgb >> 8) & 0xFF;  // Green
            case 2: return rgb & 0xFF;         // Blue
            default: throw new IllegalArgumentException("Invalid color index: " + colorIndex);
        }
    }

    // --- Вспомогательные методы ---

    private boolean[] stringToBooleanArray(String text) {
        byte[] bytes = text.getBytes(java.nio.charset.StandardCharsets.UTF_8); // ← ВАЖНО!
        boolean[] bits = new boolean[bytes.length * 8];

        for (int i = 0; i < bytes.length; i++) {
            for (int j = 0; j < 8; j++) {
                // Извлекаем биты от старшего к младшему
                bits[i * 8 + j] = (bytes[i] & (1 << (7 - j))) != 0;
            }
        }

        return bits;
    }

    private boolean[] intToBooleanArray(int value, int length) {
        boolean[] bits = new boolean[length];
        for (int i = 0; i < length; i++) {
            // Извлекаем биты от старшего к младшему
            bits[i] = (value & (1 << (length - 1 - i))) != 0;
        }
        return bits;
    }

    private String booleanArrayToString(boolean[] bits, int lengthInBytes) {
        byte[] bytes = new byte[lengthInBytes]; // ← Теперь это количество байтов

        for (int i = 0; i < lengthInBytes; i++) {
            byte b = 0;
            for (int j = 0; j < 8; j++) {
                // Собираем биты от старшего к младшему
                if (bits[i * 8 + j]) {
                    b = (byte) (b | (1 << (7 - j)));
                }
            }
            bytes[i] = b;
        }

        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8); // ← ВАЖНО!
    }

    private int booleanArrayToInt(boolean[] bits) {
        int value = 0;
        for (int i = 0; i < Math.min(32, bits.length); i++) {
            // Собираем биты от старшего к младшему
            if (bits[i]) {
                value |= (1 << (31 - i));
            }
        }
        return value;
    }
}