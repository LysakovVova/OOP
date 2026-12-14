package ru.nsu.lysakov;

import java.util.List;

/** Базовый класс элемента Markdown. */
public abstract class Element {
    /** Инициализирует базовый элемент. */
    protected Element() {
    }

    /**
     * Сериализует элемент.
     *
     * @return представление элемента в Markdown
     */
    public abstract String toMarkdown();

    /**
     * Возвращает данные, определяющие значение элемента.
     *
     * @return содержимое элемента в порядке сравнения
     */
    protected abstract List<?> components();

    @Override
    public final String toString() {
        return toMarkdown();
    }

    @Override
    public final boolean equals(Object other) {
        return other != null && getClass() == other.getClass()
                && components().equals(((Element) other).components());
    }

    @Override
    public final int hashCode() {
        return 31 * getClass().hashCode() + components().hashCode();
    }
}
