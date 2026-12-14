package ru.nsu.lysakov;

import java.util.List;
import java.util.Objects;

/** Заголовок одного из шести уровней. */
public final class Heading extends Element {
    private final int level;
    private final Element content;

    /**
     * Создаёт заголовок.
     *
     * @param level уровень от 1 до 6
     * @param content содержимое заголовка
     */
    public Heading(int level, Element content) {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("Уровень заголовка должен быть от 1 до 6");
        }
        this.level = level;
        this.content = Objects.requireNonNull(content);
    }

    @Override
    public String toMarkdown() {
        return "#".repeat(level) + " " + content.toMarkdown().replace('\n', ' ');
    }

    @Override
    protected List<?> components() {
        return List.of(level, content);
    }
}
