package ru.nsu.lysakov;

import java.util.List;
import java.util.Objects;

/** Блок кода с необязательным указанием языка. */
public final class CodeBlock extends Element {
    private final String language;
    private final String code;

    /**
     * Создаёт блок кода.
     *
     * @param language язык для подсветки или пустая строка
     * @param code содержимое блока
     */
    public CodeBlock(String language, String code) {
        this.language = Objects.requireNonNull(language).strip();
        if (this.language.contains("`") || this.language.contains("\n")
                || this.language.contains("\r")) {
            throw new IllegalArgumentException("Некорректное имя языка блока кода");
        }
        this.code = Text.normalizeLineEndings(Objects.requireNonNull(code));
    }

    @Override
    public String toMarkdown() {
        String fence = "`".repeat(Math.max(3, Text.longestBacktickRun(code) + 1));
        String endOfCode = code.isEmpty() || code.endsWith("\n") ? "" : "\n";
        return fence + language + "\n" + code + endOfCode + fence;
    }

    @Override
    protected List<?> components() {
        return List.of(language, code);
    }
}
