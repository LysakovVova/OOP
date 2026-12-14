package ru.nsu.lysakov;

import java.util.List;
import java.util.Objects;

/** Обычный текст и его встроенные форматы. */
public class Text extends Element {
    private final String value;

    /**
     * Создаёт текстовый элемент.
     *
     * @param value текст
     */
    public Text(String value) {
        this.value = normalizeLineEndings(Objects.requireNonNull(value));
    }

    @Override
    public String toMarkdown() {
        return value.replaceAll("([\\\\`*_\\[\\]<>~])", "\\\\$1")
                .replaceAll("(?m)^( {0,3})(#{1,6}|[-+])(?=\\s|$)", "$1\\\\$2")
                .replaceAll("(?m)^( {0,3}\\d{1,9})([.)])(?=\\s|$)", "$1\\\\$2");
    }

    @Override
    protected final List<?> components() {
        return List.of(value);
    }

    /**
     * Предоставляет исходный текст для форматов, которым нужно своё экранирование.
     *
     * @return значение текста
     */
    protected final String value() {
        return value;
    }

    static String normalizeLineEndings(String value) {
        return value.replace("\r\n", "\n").replace('\r', '\n');
    }

    static int longestBacktickRun(String value) {
        int longest = 0;
        int current = 0;
        for (int i = 0; i < value.length(); i++) {
            current = value.charAt(i) == '`' ? current + 1 : 0;
            longest = Math.max(longest, current);
        }
        return longest;
    }

    /** Полужирный текст. */
    public static final class Bold extends Text {
        /**
         * Создаёт полужирный текст.
         *
         * @param value текст
         */
        public Bold(String value) {
            super(value);
        }

        @Override
        public String toMarkdown() {
            return "**" + super.toMarkdown() + "**";
        }
    }

    /** Курсивный текст. */
    public static final class Italic extends Text {
        /**
         * Создаёт курсивный текст.
         *
         * @param value текст
         */
        public Italic(String value) {
            super(value);
        }

        @Override
        public String toMarkdown() {
            return "*" + super.toMarkdown() + "*";
        }
    }

    /** Зачёркнутый текст. */
    public static final class Strikethrough extends Text {
        /**
         * Создаёт зачёркнутый текст.
         *
         * @param value текст
         */
        public Strikethrough(String value) {
            super(value);
        }

        @Override
        public String toMarkdown() {
            return "~~" + super.toMarkdown() + "~~";
        }
    }

    /** Однострочный код. */
    public static final class Code extends Text {
        /**
         * Создаёт однострочный код.
         *
         * @param value фрагмент кода
         */
        public Code(String value) {
            super(normalizeLineEndings(value).replace('\n', ' '));
        }

        @Override
        public String toMarkdown() {
            String code = value();
            if (code.isEmpty()) {
                return "";
            }
            String fence = "`".repeat(longestBacktickRun(code) + 1);
            if (code.startsWith("`") || code.endsWith("`")
                    || (code.startsWith(" ") && code.endsWith(" ") && !code.isBlank())) {
                code = " " + code + " ";
            }
            return fence + code + fence;
        }
    }
}
