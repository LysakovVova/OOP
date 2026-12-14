package ru.nsu.lysakov;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

/** Таблица с заголовком и настраиваемым выравниванием столбцов. */
public final class Table extends Element {
    /** Выравнивание по левому краю. */
    public static final Alignment ALIGN_LEFT = Alignment.LEFT;
    /** Выравнивание по центру. */
    public static final Alignment ALIGN_CENTER = Alignment.CENTER;
    /** Выравнивание по правому краю. */
    public static final Alignment ALIGN_RIGHT = Alignment.RIGHT;

    /** Варианты выравнивания столбца. */
    public enum Alignment {
        /** Выравнивание по умолчанию. */
        DEFAULT("---"),
        /** Выравнивание по левому краю. */
        LEFT(":---"),
        /** Выравнивание по центру. */
        CENTER(":---:"),
        /** Выравнивание по правому краю. */
        RIGHT("---:");

        private final String delimiter;

        private Alignment(String delimiter) {
            this.delimiter = delimiter;
        }
    }

    private final List<List<Element>> rows;
    private final List<Alignment> alignments;

    private Table(List<List<Element>> rows, List<Alignment> alignments) {
        this.rows = List.copyOf(rows);
        this.alignments = List.copyOf(alignments);
    }

    @Override
    public String toMarkdown() {
        StringJoiner result = new StringJoiner("\n");
        result.add(renderRow(rows.get(0)));

        StringJoiner separators = new StringJoiner(" | ", "| ", " |");
        for (Alignment alignment : alignments) {
            separators.add(alignment.delimiter);
        }
        result.add(separators.toString());

        for (int i = 1; i < rows.size(); i++) {
            result.add(renderRow(rows.get(i)));
        }
        return result.toString();
    }

    @Override
    protected List<?> components() {
        return List.of(rows, alignments);
    }

    private static String renderRow(List<Element> row) {
        StringJoiner cells = new StringJoiner(" | ", "| ", " |");
        for (Element cell : row) {
            cells.add(cell.toMarkdown().replace("|", "\\|").replace("\n", "<br>"));
        }
        return cells.toString();
    }

    /** Собирает таблицу по строкам. Первая строка становится заголовком. */
    public static final class Builder {
        private final List<List<Element>> rows = new ArrayList<>();
        private List<Alignment> alignments = List.of();
        private int rowLimit = Integer.MAX_VALUE;

        /** Создаёт пустой сборщик таблицы. */
        public Builder() {
        }

        /**
         * Задаёт выравнивание для каждого столбца.
         *
         * @param alignments выравнивания в порядке столбцов
         * @return этот сборщик
         */
        public Builder withAlignments(Alignment... alignments) {
            this.alignments = List.of(alignments);
            return this;
        }

        /**
         * Ограничивает число строк данных.
         *
         * @param rowLimit максимальное число строк без учёта заголовка
         * @return этот сборщик
         */
        public Builder withRowLimit(int rowLimit) {
            if (rowLimit < 0) {
                throw new IllegalArgumentException("Ограничение строк должно быть неотрицательным");
            }
            this.rowLimit = rowLimit;
            return this;
        }

        /**
         * Добавляет строку. Элементы Markdown сохраняют своё форматирование.
         *
         * @param values значения ячеек
         * @return этот сборщик
         */
        public Builder addRow(Object... values) {
            if (values.length == 0 || (!rows.isEmpty() && values.length != rows.get(0).size())) {
                throw new IllegalArgumentException("Строки должны иметь одинаковое число ячеек");
            }
            List<Element> cells = new ArrayList<>();
            for (Object value : values) {
                Objects.requireNonNull(value, "Ячейка таблицы не может быть null");
                cells.add(value instanceof Element element ? element : new Text(value.toString()));
            }
            rows.add(List.copyOf(cells));
            return this;
        }

        /**
         * Создаёт таблицу из текущих настроек и строк.
         *
         * @return готовая таблица
         */
        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException("У таблицы должна быть строка заголовка");
            }
            int columns = rows.get(0).size();
            if (!alignments.isEmpty() && alignments.size() != columns) {
                throw new IllegalStateException("Нужно указать выравнивание для каждого столбца");
            }
            List<Alignment> columnAlignments = alignments.isEmpty()
                    ? Collections.nCopies(columns, Alignment.DEFAULT) : alignments;
            int totalRows = Math.min(rowLimit, rows.size() - 1) + 1;
            return new Table(rows.subList(0, totalRows), columnAlignments);
        }
    }
}
