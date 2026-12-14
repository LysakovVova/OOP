package ru.nsu.lysakov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Тесты расчётов электронной зачётной книжки. */
class GradeBookTest {
    private static final Assessment THESIS = assessment("ВКР", 8, AssessmentType.THESIS_DEFENSE);

    // Средний балл учитывает числовые оценки и результат пересдачи.
    @Test
    void averagesNumericGradesAndReplacesRetakenGrades() {
        Assessment exam = assessment("Алгебра", 1, AssessmentType.EXAM);
        Assessment assignment = assessment("Алгебра", 1, AssessmentType.ASSIGNMENT);
        Assessment credit = assessment("Физкультура", 1, AssessmentType.CREDIT);
        GradeBook book = book(Funding.STATE_FUNDED, exam, assignment, credit);
        book.recordGrade(credit, Grade.PASSED);
        assertTrue(book.averageGrade().isEmpty());

        book.recordGrade(exam, Grade.SATISFACTORY);
        book.recordGrade(assignment, Grade.EXCELLENT);
        assertEquals(4.0, book.averageGrade().orElseThrow());

        book.advanceSemester();
        book.recordGrade(exam, Grade.EXCELLENT);
        assertEquals(5.0, book.averageGrade().orElseThrow());
    }

    // Для перевода на бюджет проверяются экзамены двух последних завершённых сессий.
    @Test
    void checksExamsFromTwoCompletedSessionsForTransfer() {
        Assessment first = assessment("Алгебра", 1, AssessmentType.EXAM);
        Assessment second = assessment("Матанализ", 2, AssessmentType.EXAM);
        Assessment third = assessment("Алгоритмы", 3, AssessmentType.EXAM);
        Assessment extra = assessment("Базы данных", 3, AssessmentType.EXAM);
        Assessment credit = assessment("Матанализ", 2, AssessmentType.GRADED_CREDIT);
        GradeBook book = book(Funding.FEE_PAYING, third, second, extra, first, credit);

        book.recordGrade(first, Grade.SATISFACTORY);
        book.advanceSemester();
        book.recordGrade(second, Grade.GOOD);
        book.recordGrade(credit, Grade.SATISFACTORY);
        assertFalse(book.canTransferToStateFunding());
        book.advanceSemester();
        assertFalse(book.canTransferToStateFunding());

        book.advanceSemester();
        assertFalse(book.canTransferToStateFunding());
        book.recordGrade(extra, Grade.GOOD);
        book.recordGrade(third, Grade.UNSATISFACTORY);
        assertFalse(book.canTransferToStateFunding());
        book.recordGrade(third, Grade.EXCELLENT);
        assertTrue(book.canTransferToStateFunding());
        book.advanceSemester();
        assertTrue(book.canTransferToStateFunding());
    }

    // Прогноз диплома учитывает последнюю оценку по предмету и незавершённые работы.
    @Test
    void usesTheLastGradePerSubjectAndUnfinishedCoursesForHonors() {
        Assessment early = assessment("Алгебра", 1, AssessmentType.EXAM);
        Assessment last = assessment("Алгебра", 2, AssessmentType.GRADED_CREDIT);
        Assessment analysis = assessment("Матанализ", 1, AssessmentType.EXAM);
        Assessment algorithms = assessment("Алгоритмы", 2, AssessmentType.EXAM);
        Assessment practice = assessment("Практика", 2, AssessmentType.PRACTICE_REPORT);
        GradeBook book = book(Funding.FEE_PAYING, last, early, analysis, algorithms, practice);

        assertTrue(book.canGetHonorsDiploma());
        book.recordGrade(early, Grade.SATISFACTORY);
        book.recordGrade(analysis, Grade.GOOD);
        assertTrue(book.canGetHonorsDiploma());

        book.advanceSemester();
        book.recordGrade(last, Grade.EXCELLENT);
        book.recordGrade(algorithms, Grade.EXCELLENT);
        book.recordGrade(practice, Grade.GOOD);
        assertFalse(book.canGetHonorsDiploma());
        book.recordGrade(practice, Grade.EXCELLENT);
        assertTrue(book.canGetHonorsDiploma());

        book.recordGrade(last, Grade.SATISFACTORY);
        book.recordGrade(analysis, Grade.EXCELLENT);
        assertFalse(book.canGetHonorsDiploma());
        book.recordGrade(last, Grade.UNSATISFACTORY);
        assertFalse(book.canGetHonorsDiploma());
    }

    // Если ВКР уже защищена, для диплома с отличием нужна пятёрка.
    @Test
    void requiresAnExcellentThesisWhenItHasBeenGraded() {
        Assessment exam = assessment("Алгебра", 1, AssessmentType.EXAM);
        GradeBook book = book(Funding.STATE_FUNDED, exam);
        book.recordGrade(exam, Grade.EXCELLENT);
        for (int semester = 1; semester < 8; semester++) {
            book.advanceSemester();
        }
        assertTrue(book.canGetHonorsDiploma());
        book.recordGrade(THESIS, Grade.GOOD);
        assertFalse(book.canGetHonorsDiploma());
        book.recordGrade(THESIS, Grade.EXCELLENT);
        book.advanceSemester();
        assertTrue(book.canGetHonorsDiploma());
        assertFalse(book.canGetIncreasedScholarship());
        assertThrows(IllegalStateException.class, book::advanceSemester);
    }

    // Красный диплом требует сдачи всех обязательных работ по актуальному плану.
    @Test
    void redDiplomaRequiresEveryMandatoryAssessmentInTheCurrentCurriculum() {
        Assessment exam = assessment("Алгебра", 1, AssessmentType.EXAM);
        Assessment credit = assessment("Физкультура", 8, AssessmentType.CREDIT);
        Curriculum curriculum = new Curriculum(List.of(exam, THESIS));
        GradeBook book = new GradeBook(Funding.STATE_FUNDED, curriculum);

        assertTrue(book.canGetHonorsDiploma());
        assertFalse(book.canGetRedDiploma());
        book.recordGrade(exam, Grade.EXCELLENT);
        for (int semester = 1; semester < 8; semester++) {
            book.advanceSemester();
        }
        book.recordGrade(THESIS, Grade.EXCELLENT);
        assertTrue(book.canGetRedDiploma());

        curriculum.addAssessment(credit);
        assertEquals(List.of(THESIS, credit), curriculum.assessmentsIn(8));
        assertTrue(book.canGetHonorsDiploma());
        assertFalse(book.canGetRedDiploma());
        book.recordGrade(credit, Grade.FAILED);
        assertFalse(book.canGetRedDiploma());
        book.recordGrade(credit, Grade.PASSED);
        assertTrue(book.canGetRedDiploma());

        Assessment examToCancel = assessment("Алгоритмы", 8, AssessmentType.EXAM);
        curriculum.addAssessment(examToCancel);
        assertFalse(book.canGetRedDiploma());
        assertTrue(curriculum.removeAssessment(examToCancel));
        assertTrue(book.canGetRedDiploma());
        assertThrows(IllegalArgumentException.class,
                () -> book.recordGrade(examToCancel, Grade.EXCELLENT));

        assertTrue(curriculum.removeAssessment(THESIS));
        assertFalse(book.canGetRedDiploma());
    }

    // Стипендия зависит от результатов предыдущей сессии и обучения на бюджете.
    @Test
    void scholarshipsUseThePreviousSessionAndRequireStateFunding() {
        Assessment exam = assessment("Алгебра", 1, AssessmentType.EXAM);
        Assessment credit = assessment("Физкультура", 1, AssessmentType.CREDIT);
        Assessment assignment = assessment("Алгебра", 1, AssessmentType.ASSIGNMENT);
        Assessment nextExam = assessment("Матанализ", 2, AssessmentType.EXAM);
        GradeBook budget = book(Funding.STATE_FUNDED, exam, credit, assignment, nextExam);
        GradeBook paid = book(Funding.FEE_PAYING, exam, credit);

        assertFalse(budget.canGetIncreasedScholarship());
        assertFalse(budget.canTransferToStateFunding());
        budget.recordGrade(assignment, Grade.SATISFACTORY);
        budget.recordGrade(exam, Grade.GOOD);
        budget.advanceSemester();
        budget.recordGrade(credit, Grade.FAILED);
        assertFalse(budget.canGetIncreasedScholarship());
        budget.recordGrade(exam, Grade.EXCELLENT);
        assertFalse(budget.canGetIncreasedScholarship());
        budget.recordGrade(credit, Grade.PASSED);
        budget.recordGrade(nextExam, Grade.GOOD);
        assertTrue(budget.canGetIncreasedScholarship());
        budget.advanceSemester();
        assertFalse(budget.canGetIncreasedScholarship());

        paid.recordGrade(exam, Grade.EXCELLENT);
        paid.recordGrade(credit, Grade.PASSED);
        paid.advanceSemester();
        assertFalse(paid.canGetIncreasedScholarship());
    }

    // Некорректный учебный план и недопустимые оценки вызывают ошибку.
    @Test
    void rejectsInvalidCurriculumAndGrades() {
        Assessment exam = assessment("Алгебра", 1, AssessmentType.EXAM);
        Assessment credit = assessment("Физкультура", 1, AssessmentType.CREDIT);
        Assessment future = assessment("Алгоритмы", 2, AssessmentType.EXAM);
        GradeBook book = book(Funding.FEE_PAYING, exam, credit, future);

        assertThrows(IllegalArgumentException.class,
                () -> assessment("Алгебра", 0, AssessmentType.EXAM));
        assertThrows(IllegalArgumentException.class, () -> book(Funding.FEE_PAYING, exam, exam));
        assertThrows(IllegalArgumentException.class,
                () -> new Curriculum(List.of(exam)));
        assertThrows(IllegalArgumentException.class, () -> book.recordGrade(exam, Grade.PASSED));
        assertThrows(IllegalArgumentException.class, () -> book.recordGrade(credit, Grade.GOOD));
        assertThrows(IllegalArgumentException.class, () -> book.recordGrade(future, Grade.GOOD));
        assertThrows(IllegalArgumentException.class,
                () -> book.recordGrade(assessment("Другая", 1, AssessmentType.EXAM), Grade.GOOD));
    }

    private static Assessment assessment(String subject, int semester, AssessmentType type) {
        return new Assessment(subject, semester, type, subject);
    }

    private static GradeBook book(Funding funding, Assessment... assessments) {
        List<Assessment> curriculum = new ArrayList<>(List.of(assessments));
        curriculum.add(THESIS);
        return new GradeBook(funding, new Curriculum(curriculum));
    }
}
