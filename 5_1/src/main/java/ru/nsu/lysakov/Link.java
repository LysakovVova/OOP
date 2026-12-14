package ru.nsu.lysakov;

import java.util.List;
import java.util.Objects;

/** Ссылка с форматируемой подписью. */
public final class Link extends Element {
    private final Element label;
    private final String destination;

    /**
     * Создаёт ссылку.
     *
     * @param label подпись ссылки
     * @param destination адрес ссылки
     */
    public Link(Element label, String destination) {
        this.label = Objects.requireNonNull(label);
        this.destination = Objects.requireNonNull(destination);
    }

    @Override
    public String toMarkdown() {
        String address = destination.replace("\\", "%5C")
                .replace(" ", "%20").replace("\t", "%09")
                .replace("\n", "%0A").replace("\r", "%0D")
                .replace("(", "%28").replace(")", "%29")
                .replace("<", "%3C").replace(">", "%3E");
        return "[" + label.toMarkdown().replace('\n', ' ') + "](" + address + ")";
    }

    @Override
    protected List<?> components() {
        return List.of(label, destination);
    }
}
