package ru.nsu.lysakov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Проверяет сборку и сериализацию таблиц. */
class TableTest {
    // Проверяет выравнивание и ячейки с числами, форматированием и специальными символами.
    @Test
    void rendersAlignedTable() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT, Table.ALIGN_CENTER)
                .addRow("Номер", "Значение", "Примечание")
                .addRow(1, new Text.Bold("8"), "a|b\nc")
                .build();
        assertEquals("""
                | Номер | Значение | Примечание |
                | ---: | :--- | :---: |
                | 1 | **8** | a\\|b<br>c |""", table.toString());
    }

    // Проверяет ограничение строк и независимость таблицы от дальнейших изменений сборщика.
    @Test
    void limitsRowsAndKeepsBuiltTablesIndependent() {
        Table.Builder builder = new Table.Builder()
                .addRow("Имя")
                .withRowLimit(1)
                .addRow("Первая");
        Table first = builder.build();
        builder.addRow("Вторая");
        assertEquals(first, builder.build());
        assertEquals("| Имя |\n| --- |\n| Первая |", first.toString());
        assertEquals("| Имя |\n| --- |", builder.withRowLimit(0).build().toString());

        Table both = builder.withRowLimit(2).build();
        assertEquals(first.toString() + "\n| Вторая |", both.toString());
        assertNotEquals(first, both);
        assertNotEquals(first, builder.withAlignments(Table.ALIGN_RIGHT).withRowLimit(1).build());
    }

    // Проверяет ошибки при сборке таблицы с некорректными настройками.
    @Test
    void rejectsInvalidTables() {
        assertThrows(IllegalStateException.class, () -> new Table.Builder().build());
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().addRow());
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().withRowLimit(-1));
        Table.Builder builder = new Table.Builder().addRow("Первый", "Второй");
        assertThrows(IllegalArgumentException.class, () -> builder.addRow("Только один"));
        assertThrows(IllegalStateException.class, () -> builder.withAlignments(Table.ALIGN_LEFT)
                .build());
    }
}
