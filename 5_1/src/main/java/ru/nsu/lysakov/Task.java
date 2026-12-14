package ru.nsu.lysakov;

import java.util.List;
import java.util.Objects;

/** Задача с отметкой о выполнении. */
public final class Task extends Element {
    private final boolean checked;
    private final Element content;

    /**
     * Создаёт задачу.
     *
     * @param checked выполнена ли задача
     * @param content описание задачи
     */
    public Task(boolean checked, Element content) {
        this.checked = checked;
        this.content = Objects.requireNonNull(content);
    }

    @Override
    public String toMarkdown() {
        return "- " + checkboxContent().replace("\n", "\n  ");
    }

    @Override
    protected List<?> components() {
        return List.of(checked, content);
    }

    String checkboxContent() {
        return (checked ? "[x] " : "[ ] ") + content.toMarkdown();
    }
}
