package ru.nsu.lysakov;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Цитата, которая может содержать многострочный элемент. */
public final class Quote extends Element {
    private final Element content;

    /**
     * Создаёт цитату.
     *
     * @param content содержимое цитаты
     */
    public Quote(Element content) {
        this.content = Objects.requireNonNull(content);
    }

    @Override
    public String toMarkdown() {
        return Arrays.stream(content.toMarkdown().split("\n", -1))
                .map(line -> line.isEmpty() ? ">" : "> " + line)
                .collect(Collectors.joining("\n"));
    }

    @Override
    protected List<?> components() {
        return List.of(content);
    }
}
