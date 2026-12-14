package ru.nsu.lysakov;

import java.util.List;

/** Изображение с альтернативным текстом. */
public final class Image extends Element {
    private final Link source;

    /**
     * Создаёт изображение.
     *
     * @param alternative альтернативный текст
     * @param destination адрес изображения
     */
    public Image(String alternative, String destination) {
        source = new Link(new Text(alternative), destination);
    }

    @Override
    public String toMarkdown() {
        return "!" + source.toMarkdown();
    }

    @Override
    protected List<?> components() {
        return List.of(source);
    }
}
