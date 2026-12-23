package ml.kalanblowso.teaching.application.command;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

public record CreateTeacherAssignmentCmd(
        TeacherId teacherId,
        String classId,
        String period,
        String subjectId
) {
}
