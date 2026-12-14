package ru.nsu.lysakov;

/** Пример генерации таблицы Markdown. */
public final class Main {
    private Main() {
    }

    /**
     * Собирает и выводит таблицу из примера задания.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Table.Builder table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random");

        int[] values = {8, 2, 3, 6, 3};
        for (int i = 0; i < values.length; i++) {
            int value = values[i];
            Object cell = value > 5 ? new Text.Bold(String.valueOf(value)) : value;
            table.addRow(i + 1, cell);
        }
        System.out.println(table.build());
    }
}
