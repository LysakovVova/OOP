package ru.nsu.lysakov;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Условия получения диплома с отличием по действующему учебному плану. */
final class DiplomaRequirements {
    private DiplomaRequirements() {
    }

    public static boolean canStillEarn(Curriculum curriculum, List<Semester> semesters) {
        if (!curriculum.hasThesisDefense()) {
            return false;
        }

        Set<String> subjects = new HashSet<>();
        int goodGrades = 0;
        // Идём от поздних работ к ранним, чтобы взять последнюю оценку по предмету.
        for (int i = semesters.size() - 1; i >= 0; i--) {
            Semester semester = semesters.get(i);
            List<Assessment> assessments = semester.assessments();
            var ordered = assessments.listIterator(assessments.size());
            while (ordered.hasPrevious()) {
                Assessment assessment = ordered.previous();
                Grade grade = semester.gradeFor(assessment);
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
        }
        // Если за оставшиеся работы будут пятёрки, четвёрки могут составить до 25%.
        return goodGrades <= subjects.size() / 4;
    }

    public static boolean isEligible(Curriculum curriculum, List<Semester> semesters) {
        return semesters.stream().allMatch(DiplomaRequirements::allRequiredAssessmentsPassed)
                && canStillEarn(curriculum, semesters);
    }

    private static boolean allRequiredAssessmentsPassed(Semester semester) {
        for (Assessment assessment : semester.assessments()) {
            if (!assessment.type().isRequiredForGraduation()) {
                continue;
            }
            Grade grade = semester.gradeFor(assessment);
            if (grade == null || !grade.isPassing()) {
                return false;
            }
        }
        return true;
    }
}
