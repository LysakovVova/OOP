package ru.nsu.lysakov;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;

/** Учебный семестр с запланированными контролями и выставленными оценками. */
final class Semester {
    static final int LAST_NUMBER = 8;

    private final int number;
    private final Curriculum curriculum;
    private final Map<Assessment, Grade> grades = new HashMap<>();

    public Semester(int number, Curriculum curriculum) {
        this.number = number;
        this.curriculum = curriculum;
    }

    public void recordGrade(Assessment assessment, Grade grade) {
        Objects.requireNonNull(grade);
        if (assessment.semester() != number || !curriculum.contains(assessment)) {
            throw new IllegalArgumentException("Контроля нет в плане семестра");
        }
        boolean expectsNumericGrade = assessment.type() != AssessmentType.CREDIT;
        if (grade.isNumeric() != expectsNumericGrade) {
            throw new IllegalArgumentException("Оценка не соответствует виду контроля");
        }
        grades.put(assessment, grade);
    }

    public List<Assessment> assessments() {
        return curriculum.assessmentsIn(number);
    }

    public Grade gradeFor(Assessment assessment) {
        return grades.get(assessment);
    }

    public IntStream numericGrades() {
        return grades.values().stream()
                .filter(Grade::isNumeric)
                .mapToInt(Grade::points);
    }

    public List<Grade> examGrades() {
        return assessments().stream()
                .filter(assessment -> assessment.type() == AssessmentType.EXAM)
                .map(this::gradeFor)
                .toList();
    }
}
