package ru.nsu.lysakov;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

/** Электронная зачётная книжка одного студента. */
public class GradeBook {
    private final Funding funding;
    private final Curriculum curriculum;
    private final List<Semester> semesters = new ArrayList<>();
    private int currentSemester = 1;

    /**
     * Создаёт зачётную книжку, которая учитывает последующие изменения учебного плана.
     *
     * @param funding основа обучения
     * @param curriculum учебный план студента
     */
    public GradeBook(Funding funding, Curriculum curriculum) {
        this.funding = Objects.requireNonNull(funding);
        this.curriculum = Objects.requireNonNull(curriculum);
        for (int number = 1; number <= Semester.LAST_NUMBER; number++) {
            semesters.add(new Semester(number, curriculum));
        }
    }

    /** Завершает текущий семестр. После восьмого все семестры считаются завершёнными. */
    public void advanceSemester() {
        if (currentSemester > Semester.LAST_NUMBER) {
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
        if (assessment.semester() > currentSemester) {
            throw new IllegalArgumentException("Нельзя выставить оценку за будущий семестр");
        }
        semester(assessment.semester()).recordGrade(assessment, grade);
    }

    /**
     * Вычисляет средний балл по всем внесённым числовым оценкам.
     *
     * @return средний балл либо пустое значение, если числовых оценок ещё нет
     */
    public OptionalDouble averageGrade() {
        return semesters.stream()
                .flatMapToInt(Semester::numericGrades)
                .average();
    }

    /**
     * Проверяет, что все экзамены двух последних завершённых экзаменационных сессий
     * сданы на «хорошо» или «отлично».
     *
     * @return может ли студент перейти с платного обучения на бюджетное
     */
    public boolean canTransferToStateFunding() {
        return SessionRequirements.canTransferToStateFunding(
                funding, semesters.subList(0, currentSemester - 1));
    }

    /**
     * Проверяет, достижим ли диплом с отличием при пятёрках за оставшиеся итоговые контроли.
     *
     * @return можно ли выполнить требования к диплому с отличием
     */
    public boolean canGetHonorsDiploma() {
        return DiplomaRequirements.canStillEarn(curriculum, semesters);
    }

    /**
     * Проверяет, выполнены ли требования к диплому с отличием по действующему плану.
     *
     * @return сданы ли все обязательные контроли и выполнены ли требования к оценкам
     */
    public boolean canGetRedDiploma() {
        return DiplomaRequirements.isEligible(curriculum, semesters);
    }

    /**
     * Проверяет результаты предыдущего семестра для повышенной стипендии в текущем.
     *
     * @return учится ли студент на бюджете и закрыл ли он предыдущую сессию на «отлично»
     */
    public boolean canGetIncreasedScholarship() {
        return currentSemester > 1
                && currentSemester <= Semester.LAST_NUMBER
                && SessionRequirements.canGetIncreasedScholarship(
                        funding, semester(currentSemester - 1));
    }

    private Semester semester(int number) {
        return semesters.get(number - 1);
    }
}
