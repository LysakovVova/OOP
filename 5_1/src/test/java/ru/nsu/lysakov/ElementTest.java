package ru.nsu.lysakov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Проверяет сериализацию и равенство элементов Markdown. */
class ElementTest {
    // Проверяет все форматы текста и экранирование символов Markdown.
    @Test
    void rendersText() {
        assertEquals("текст \\*важно\\*", new Text("текст *важно*").toMarkdown());
        assertEquals("1\\. строка\n\\# ещё строка", new Text("1. строка\n# ещё строка").toString());
        assertEquals("**текст**", new Text.Bold("текст").toString());
        assertEquals("*текст*", new Text.Italic("текст").toString());
        assertEquals("~~текст~~", new Text.Strikethrough("текст").toString());
        assertEquals("`x * y`", new Text.Code("x * y").toString());
        assertEquals("`` `x` ``", new Text.Code("`x`").toString());
    }

    // Проверяет заголовок, многострочную цитату, ссылку и изображение.
    @Test
    void rendersHeadingQuoteLinkAndImage() {
        assertEquals("## **Тема**", new Heading(2, new Text.Bold("Тема")).toString());
        assertEquals("> первая\n>\n> вторая", new Quote(new Text("первая\n\nвторая")).toString());
        assertEquals("[Открыть](docs/a%20b%281%29.md)",
                new Link(new Text("Открыть"), "docs/a b(1).md").toString());
        assertEquals("![Фото](photo.png)", new Image("Фото", "photo.png").toString());
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, new Text("Тема")));
    }

    // Проверяет нумерацию, обычные списки, многострочные пункты и отметки задач.
    @Test
    void rendersListsAndTasks() {
        Task unchecked = new Task(false, new Text("вторая"));
        Task checked = new Task(true, new Text("первая"));
        assertEquals("- [x] первая", checked.toString());
        assertEquals("- [x] первая\n- [ ] вторая",
                new MarkdownList(false, List.of(checked, unchecked)).toString());
        assertEquals("1. первая\n   строка\n2. [ ] вторая",
                new MarkdownList(true, List.of(new Text("первая\nстрока"), unchecked)).toString());
    }

    // Проверяет блок кода с языком и увеличенный разделитель при наличии обратных кавычек.
    @Test
    void rendersCodeBlocks() {
        assertEquals("```java\nint x = 1;\n```", new CodeBlock("java", "int x = 1;").toString());
        assertEquals("````\n```\n````", new CodeBlock("", "```\r\n").toString());
        assertEquals("```\n```", new CodeBlock("", "").toString());
    }

    // Проверяет равенство по типу и содержимому для всех видов элементов.
    @Test
    void comparesElementsByTypeAndContent() {
        List<Element> first = createElements();
        List<Element> second = createElements();
        for (int i = 0; i < first.size(); i++) {
            assertEquals(first.get(i), second.get(i));
            assertEquals(first.get(i).hashCode(), second.get(i).hashCode());
        }
        assertNotEquals(new Text("одинаково"), new Text.Bold("одинаково"));
        assertNotEquals(new Heading(1, new Text("текст")), new Heading(2, new Text("текст")));
        assertNotEquals(new Task(true, new Text("дело")), new Task(false, new Text("дело")));
        assertNotEquals(new Link(new Text("ссылка"), "a"), new Link(new Text("ссылка"), "b"));
        assertNotEquals(new Image("текст", "a"), new Image("текст", "b"));

        List<Element> items = new ArrayList<>();
        items.add(new Text("исходный пункт"));
        MarkdownList list = new MarkdownList(false, items);
        items.clear();
        assertEquals("- исходный пункт", list.toString());
    }

    private static List<Element> createElements() {
        return List.of(
                new Text("текст"), new Text.Bold("текст"), new Text.Italic("текст"),
                new Text.Strikethrough("текст"), new Text.Code("текст"),
                new Heading(1, new Text("текст")), new Quote(new Text("текст")),
                new Link(new Text("ссылка"), "docs"), new Image("фото", "photo.png"),
                new Task(true, new Text("дело")),
                new MarkdownList(false, List.of(new Text("список"))),
                new Table.Builder().addRow("столбец").addRow(1).build(),
                new CodeBlock("java", "int x = 1;"));
    }
}
