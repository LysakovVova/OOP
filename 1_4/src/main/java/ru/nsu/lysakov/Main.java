package ru.nsu.lysakov;

import java.util.List;
import java.util.Locale;

/** Пример работы с зачётной книжкой. */
public class Main {
    private Main() {
    }

    /**
     * Создаёт зачётную книжку с демонстрационным учебным планом и выводит расчёты.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Assessment algebra = new Assessment("Линейная алгебра", 1, AssessmentType.EXAM, "Экзамен");
        Assessment programming = new Assessment(
                "Программирование", 1, AssessmentType.GRADED_CREDIT, "Дифференцированный зачёт");
        Assessment algorithms = new Assessment("Алгоритмы", 2, AssessmentType.EXAM, "Экзамен");
        Assessment databases = new Assessment("Базы данных", 3, AssessmentType.EXAM, "Экзамен");
        Assessment thesis = new Assessment("ВКР", 8, AssessmentType.THESIS_DEFENSE, "Защита");
        Curriculum curriculum = new Curriculum(
                List.of(algebra, programming, algorithms, databases, thesis));
        GradeBook book = new GradeBook(Funding.FEE_PAYING, curriculum);

        book.recordGrade(algebra, Grade.EXCELLENT);
        book.recordGrade(programming, Grade.EXCELLENT);
        book.advanceSemester();
        book.recordGrade(algorithms, Grade.GOOD);
        book.advanceSemester();

        System.out.printf(Locale.forLanguageTag("ru"), "Средний балл: %.2f%n",
                book.averageGrade().orElseThrow());
        System.out.println("Перевод на бюджет: " + answer(book.canTransferToStateFunding()));
        System.out.println("Диплом с отличием: " + answer(book.canGetRedDiploma()));
        System.out.println("Прогноз диплома с отличием: " + answer(book.canGetHonorsDiploma()));
        System.out.println("Повышенная стипендия: " + answer(book.canGetIncreasedScholarship()));
    }

    private static String answer(boolean possible) {
        return possible ? "да" : "нет";
    }
}
