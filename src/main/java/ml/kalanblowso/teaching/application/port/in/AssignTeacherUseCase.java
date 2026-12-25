package ml.kalanblowso.teaching.application.port.in;

import ml.kalanblowso.teaching.application.command.CreateTeacherAssignmentCmd;

public interface AssignTeacherUseCase {
    void assign(CreateTeacherAssignmentCmd cmd);
}
