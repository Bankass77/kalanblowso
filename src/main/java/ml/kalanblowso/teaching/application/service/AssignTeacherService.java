package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.CreateTeacherAssignmentCmd;
import ml.kalanblowso.teaching.application.port.in.AssignTeacherUseCase;
import ml.kalanblowso.teaching.application.port.output.TeacherAssignmentRepository;
import ml.kalanblowso.teaching.domain.model.TeacherAssignment;

public class AssignTeacherService implements AssignTeacherUseCase {

    private final TeacherAssignmentRepository repository;

    public AssignTeacherService(TeacherAssignmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void assign(CreateTeacherAssignmentCmd cmd) {
        repository.save(new TeacherAssignment(
                cmd.teacherId(),
                cmd.classId(),
                cmd.period(),
                cmd.subjectId()
        ));
    }
}
