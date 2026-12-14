package ru.nsu.lysakov;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Учебный план, который можно менять в течение обучения. */
public final class Curriculum {
    private final Set<Assessment> assessments = new LinkedHashSet<>();

    /**
     * Создаёт учебный план с одной защитой ВКР.
     *
     * @param assessments контроли в порядке проведения внутри каждого семестра
     */
    public Curriculum(List<Assessment> assessments) {
        for (Assessment assessment : assessments) {
            addAssessment(assessment);
        }
        if (!hasThesisDefense()) {
            throw new IllegalArgumentException("В учебном плане должна быть защита ВКР");
        }
    }

    /**
     * Добавляет контроль в конец списка работ его семестра.
     *
     * @param assessment новый контроль
     */
    public void addAssessment(Assessment assessment) {
        Objects.requireNonNull(assessment);
        if (assessment.type() == AssessmentType.THESIS_DEFENSE && hasThesisDefense()) {
            throw new IllegalArgumentException("В учебном плане уже есть защита ВКР");
        }
        if (!assessments.add(assessment)) {
            throw new IllegalArgumentException("Контроль уже есть в учебном плане");
        }
    }

    /**
     * Убирает контроль из учебного плана.
     *
     * @param assessment отменённый контроль
     * @return был ли контроль в плане
     */
    public boolean removeAssessment(Assessment assessment) {
        return assessments.remove(assessment);
    }

    /**
     * Возвращает текущий список контролей указанного семестра.
     *
     * @param semester номер семестра
     * @return контроли в порядке проведения
     */
    public List<Assessment> assessmentsIn(int semester) {
        return assessments.stream()
                .filter(assessment -> assessment.semester() == semester)
                .toList();
    }

    /**
     * Проверяет наличие контроля в действующем плане.
     *
     * @param assessment искомый контроль
     * @return есть ли контроль в плане
     */
    public boolean contains(Assessment assessment) {
        return assessments.contains(assessment);
    }

    /**
     * Проверяет действующий план на наличие защиты ВКР.
     *
     * @return true, если защита ВКР запланирована
     */
    public boolean hasThesisDefense() {
        return assessments.stream()
                .anyMatch(assessment -> assessment.type() == AssessmentType.THESIS_DEFENSE);
    }
}
