package ru.nsu.lysakov;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Проверяет результат запуска примера. */
class MainTest {

    // Пример выводит все результаты и прогноз диплома с отличием.
    @Test
    void printsResultsAndDiplomaForecast() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            Main.main(new String[0]);
        } finally {
            System.setOut(original);
        }

        String result = output.toString(StandardCharsets.UTF_8);
        assertTrue(result.contains("Средний балл: 4,67"));
        assertTrue(result.contains("Перевод на бюджет: да"));
        assertTrue(result.contains("Диплом с отличием: нет"));
        assertTrue(result.contains("Прогноз диплома с отличием: да"));
        assertTrue(result.contains("Повышенная стипендия: нет"));
    }
}
