package ru.nsu.lysakov;

import java.util.List;
import java.util.StringJoiner;

/** Маркированный или нумерованный список элементов. */
public final class MarkdownList extends Element {
    private final boolean ordered;
    private final List<Element> items;

    /**
     * Создаёт список.
     *
     * @param ordered требуется ли нумерация
     * @param items элементы списка
     */
    public MarkdownList(boolean ordered, List<? extends Element> items) {
        this.ordered = ordered;
        this.items = List.copyOf(items);
    }

    @Override
    public String toMarkdown() {
        StringJoiner result = new StringJoiner("\n");
        for (int i = 0; i < items.size(); i++) {
            Element item = items.get(i);
            String marker = ordered ? (i + 1) + ". " : "- ";
            String content = item instanceof Task task ? task.checkboxContent() : item.toMarkdown();
            if (item instanceof MarkdownList) {
                content = "\n" + content;
            }
            String indent = " ".repeat(marker.length());
            result.add(marker + content.replace("\n", "\n" + indent));
        }
        return result.toString();
    }

    @Override
    protected List<?> components() {
        return List.of(ordered, items);
    }
}
