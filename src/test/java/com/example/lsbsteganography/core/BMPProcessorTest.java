// src/test/java/com/example/lsbsteganography/core/BMPProcessorTest.java
package com.example.lsbsteganography.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

class BMPProcessorTest {

    private BMPProcessor processor;
    private BufferedImage testImage;

    @BeforeEach
    void setUp() {
        processor = new BMPProcessor();
        testImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
    }

    @Test
    void testReadBMP() throws IOException {
        // Проверяем, что метод не падает (если файл есть)
        assertDoesNotThrow(() -> {
            processor.readBMP("src/test/resources/test.bmp");
        });
    }

    @Test
    void testWriteBMP() throws IOException {
        // Создаём папку, если её нет
        String outputPath = "build/test-output/test-write.bmp";
        File outputDir = new File(outputPath).getParentFile();
        if (!outputDir.exists()) {
            outputDir.mkdirs(); // ← ВАЖНО!
        }

        processor.writeBMP(testImage, outputPath);

        // Проверяем, что файл создан
        assertTrue(new File(outputPath).exists());
    }

    @Test
    void testGetLSBImage() {
        BufferedImage lsbImage = processor.getLSBImage(testImage);
        assertNotNull(lsbImage);
        assertEquals(testImage.getWidth(), lsbImage.getWidth());
        assertEquals(testImage.getHeight(), lsbImage.getHeight());
    }

    @Test
    void testBufferedImageToFXImage() {
        javafx.scene.image.Image fxImage = processor.bufferedImageToFXImage(testImage);
        assertNotNull(fxImage);
    }

    // 👇 Вот ваш метод — добавлен как отдельный тест
    @Test
    void testReadRealBMP() throws IOException {
        BufferedImage image = processor.readBMP("src/test/resources/test.bmp");
        assertNotNull(image);
        assertTrue(image.getWidth() > 0);
        assertTrue(image.getHeight() > 0);
    }
}