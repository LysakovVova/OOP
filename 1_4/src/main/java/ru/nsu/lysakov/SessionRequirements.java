package ru.nsu.lysakov;

import java.util.List;

/** Условия перевода на бюджет и получения стипендии по результатам сессий. */
final class SessionRequirements {
    private SessionRequirements() {
    }

    public static boolean canTransferToStateFunding(
            Funding funding, List<Semester> completedSemesters) {
        if (funding != Funding.FEE_PAYING) {
            return false;
        }
        int sessions = 0;
        for (int i = completedSemesters.size() - 1; i >= 0; i--) {
            List<Grade> exams = completedSemesters.get(i).examGrades();
            if (exams.isEmpty()) {
                continue;
            }
            for (Grade grade : exams) {
                if (grade != Grade.GOOD && grade != Grade.EXCELLENT) {
                    return false;
                }
            }
            sessions++;
            if (sessions == 2) {
                return true;
            }
        }
        return false;
    }

    public static boolean canGetIncreasedScholarship(Funding funding, Semester previousSemester) {
        if (funding != Funding.STATE_FUNDED) {
            return false;
        }
        boolean hasGradedAssessment = false;
        for (Assessment assessment : previousSemester.assessments()) {
            AssessmentType type = assessment.type();
            if (!type.isSessionControl()) {
                continue;
            }
            Grade expected = type == AssessmentType.CREDIT ? Grade.PASSED : Grade.EXCELLENT;
            if (previousSemester.gradeFor(assessment) != expected) {
                return false;
            }
            if (type != AssessmentType.CREDIT) {
                hasGradedAssessment = true;
            }
        }
        return hasGradedAssessment;
    }
}
