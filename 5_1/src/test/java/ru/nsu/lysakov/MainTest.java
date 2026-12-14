package ru.nsu.lysakov;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Проверяет пример из задания. */
class MainTest {
    // Проверяет вывод таблицы и выделение значений больше пяти.
    @Test
    void printsExampleTable() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            Main.main(new String[0]);
        } finally {
            System.setOut(original);
        }

        assertEquals("""
                | Index | Random |
                | ---: | :--- |
                | 1 | **8** |
                | 2 | 2 |
                | 3 | 3 |
                | 4 | **6** |
                | 5 | 3 |""", output.toString(StandardCharsets.UTF_8).stripTrailing());
    }
}
