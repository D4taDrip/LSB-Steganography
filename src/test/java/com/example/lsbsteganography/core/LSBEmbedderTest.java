// src/test/java/com/example/lsbsteganography/core/LSBEmbedderTest.java
package com.example.lsbsteganography.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class LSBEmbedderTest {

    private LSBEmbedder embedder;
    private BufferedImage testImage;

    @BeforeEach
    void setUp() {
        embedder = new LSBEmbedder();
        // Создаём тестовое изображение 100x100, RGB
        testImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
    }

    @Test
    void testCanEmbedText() {
        String shortText = "Hello";
        // Создаём текст, который точно не поместится в 100x100 изображение
        int maxTextLength = ((100 * 100 * 3) - 32) / 8; // = 3746
        String longText = "A".repeat(maxTextLength + 1); // ← На 1 символ больше

        assertTrue(embedder.canEmbedText(testImage, shortText));
        assertFalse(embedder.canEmbedText(testImage, longText));
    }

    @Test
    void testEmbedAndExtractText() {
        String textToEmbed = "Secret Message";

        BufferedImage embeddedImage = embedder.embedText(testImage, textToEmbed);
        String extractedText = embedder.extractText(embeddedImage);

        assertEquals(textToEmbed, extractedText);
    }

    @Test
    void testEmbedEmptyString() {
        String textToEmbed = "";

        BufferedImage embeddedImage = embedder.embedText(testImage, textToEmbed);
        String extractedText = embedder.extractText(embeddedImage);

        assertEquals("", extractedText);
    }

    @Test
    void testEmbedSpecialCharacters() {
        String textToEmbed = "Привет! 🌍 123 @#$%^&*()";

        BufferedImage embeddedImage = embedder.embedText(testImage, textToEmbed);
        String extractedText = embedder.extractText(embeddedImage);

        assertEquals(textToEmbed, extractedText);
    }

    @Test
    void testCanEmbedEmptyString() {
        assertTrue(embedder.canEmbedText(testImage, ""));
    }
}