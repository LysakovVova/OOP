package ru.nsu.lysakov;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.Set;

/** Электронная зачётная книжка одного студента. */
public class GradeBook {
    private final Funding funding;
    // Контроли идут от поздних к ранним. Пока оценки нет, значение равно null.
    private final Map<Assessment, Grade> grades = new LinkedHashMap<>();
    private int currentSemester = 1;

    /**
     * Создаёт зачётную книжку на начало первого семестра.
     *
     * @param funding основа обучения
     * @param curriculum полный учебный план с одной защитой ВКР. Контроли одной дисциплины
     *     в одном семестре перечисляются в порядке проведения
     */
    public GradeBook(Funding funding, List<Assessment> curriculum) {
        this.funding = Objects.requireNonNull(funding);
        List<Assessment> ordered = curriculum.stream().sorted(Comparator.comparingInt(Assessment::semester)).toList();
        int defenses = 0;
        for (int i = ordered.size() - 1; i >= 0; i--) {
            Assessment assessment = ordered.get(i);
            if (grades.containsKey(assessment)) {
                throw new IllegalArgumentException("В учебном плане есть одинаковые контроли");
            }
            grades.put(assessment, null);
            if (assessment.type() == AssessmentType.THESIS_DEFENSE) {
                defenses++;
            }
        }
        if (defenses != 1) {
            throw new IllegalArgumentException("В учебном плане должна быть одна защита ВКР");
        }
    }

    /** Завершает текущий семестр. После восьмого все семестры считаются завершёнными. */
    public void advanceSemester() {
        if (currentSemester > Assessment.LAST_SEMESTER) {
            throw new IllegalStateException("Все семестры уже завершены");
        }
        currentSemester++;
    }

    /**
     * Записывает оценку текущего или прошедшего семестра, в том числе после пересдачи.
     *
     * @param assessment контроль из учебного плана
     * @param grade результат контроля
     */
    public void recordGrade(Assessment assessment, Grade grade) {
        Objects.requireNonNull(assessment);
        Objects.requireNonNull(grade);
        if (!grades.containsKey(assessment) || assessment.semester() > currentSemester) {
            throw new IllegalArgumentException("Контроль должен быть в плане текущего "
                    + "или прошедшего семестра");
        }
        boolean expectsNumericGrade = assessment.type() != AssessmentType.CREDIT;
        if (grade.isNumeric() != expectsNumericGrade) {
            throw new IllegalArgumentException("Оценка не соответствует виду контроля");
        }
        grades.put(assessment, grade);
    }

    /**
     * Вычисляет средний балл по всем внесённым числовым оценкам.
     *
     * @return средний балл либо пустое значение, если числовых оценок ещё нет
     */
    public OptionalDouble averageGrade() {
        return grades.values().stream()
                .filter(Objects::nonNull)
                .filter(Grade::isNumeric)
                .mapToInt(Grade::points)
                .average();
    }

    /**
     * Проверяет, что все экзамены двух последних завершённых экзаменационных сессий
     * сданы на «хорошо» или «отлично».
     *
     * @return может ли студент перейти с платного обучения на бюджетное
     */
    public boolean canTransferToStateFunding() {
        if (funding != Funding.FEE_PAYING) {
            return false;
        }
        int sessions = 0;
        int lastSemester = 0;
        for (var entry : grades.entrySet()) {
            Assessment assessment = entry.getKey();
            int semester = assessment.semester();
            if (assessment.type() != AssessmentType.EXAM || semester >= currentSemester) {
                continue;
            }
            if (semester != lastSemester) {
                if (sessions == 2) {
                    break;
                }
                sessions++;
                lastSemester = semester;
            }
            Grade grade = entry.getValue();
            if (grade != Grade.GOOD && grade != Grade.EXCELLENT) {
                return false;
            }
        }
        return sessions == 2;
    }

    /**
     * Проверяет, достижим ли диплом с отличием при пятёрках за оставшиеся итоговые контроли.
     *
     * @return можно ли выполнить требования к диплому с отличием
     */
    public boolean canGetHonorsDiploma() {
        Set<String> subjects = new HashSet<>();
        int goodGrades = 0;
        for (var entry : grades.entrySet()) {
            Assessment assessment = entry.getKey();
            Grade grade = entry.getValue();
            if (assessment.type() == AssessmentType.THESIS_DEFENSE
                    && grade != null && grade != Grade.EXCELLENT) {
                return false;
            }
            if (!assessment.type().countsForDiploma() || !subjects.add(assessment.subject())) {
                continue;
            }
            if (grade == Grade.UNSATISFACTORY || grade == Grade.SATISFACTORY) {
                return false;
            }
            if (grade == Grade.GOOD) {
                goodGrades++;
            }
        }
        return goodGrades <= subjects.size() / 4;
    }

    /**
     * Проверяет результаты предыдущего семестра для повышенной стипендии в текущем.
     *
     * @return учится ли студент на бюджете и закрыл ли он предыдущую сессию на «отлично»
     */
    public boolean canGetIncreasedScholarship() {
        if (funding != Funding.STATE_FUNDED || currentSemester > Assessment.LAST_SEMESTER) {
            return false;
        }
        boolean hasGradedAssessment = false;
        for (var entry : grades.entrySet()) {
            Assessment assessment = entry.getKey();
            AssessmentType type = assessment.type();
            if (assessment.semester() != currentSemester - 1 || !type.countsForScholarship()) {
                continue;
            }
            Grade expected = type == AssessmentType.CREDIT ? Grade.PASSED : Grade.EXCELLENT;
            if (entry.getValue() != expected) {
                return false;
            }
            if (type.countsForDiploma()) {
                hasGradedAssessment = true;
            }
        }
        return hasGradedAssessment;
    }
}
