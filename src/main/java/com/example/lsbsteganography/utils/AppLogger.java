// AppLogger.java
package com.example.lsbsteganography.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Утилита для логирования событий приложения.
 * Использует log4j2 для логирования в консоль и файл.
 */
public class AppLogger { // <-- Имя класса изменено с 'Logger' на 'AppLogger'
    private static final Logger logger = LogManager.getLogger(AppLogger.class); // <-- Используем интерфейс Logger

    /**
     * Логирует информационное сообщение.
     * @param message Сообщение для логирования
     */
    public static void info(String message) {
        logger.info(message);
    }

    /**
     * Логирует сообщение об ошибке.
     * @param message Сообщение об ошибке
     */
    public static void error(String message) {
        logger.error(message);
    }

    /**
     * Логирует сообщение об ошибке с исключением.
     * @param message Сообщение об ошибке
     * @param throwable Исключение
     */
    public static void error(String message, Throwable throwable) {
        logger.error(message, throwable);
    }

    /**
     * Логирует предупреждение.
     * @param message Сообщение предупреждения
     */
    public static void warn(String message) {
        logger.warn(message);
    }

    /**
     * Логирует отладочное сообщение.
     * @param message Сообщение для отладки
     */
    public static void debug(String message) {
        logger.debug(message);
    }
}