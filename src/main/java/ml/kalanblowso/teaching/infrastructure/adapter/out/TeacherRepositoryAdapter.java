package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.teaching.application.port.output.TeacherAssignmentRepository;
import ml.kalanblowso.teaching.application.port.output.TeacherRepository;
import ml.kalanblowso.teaching.domain.model.Teacher;
import ml.kalanblowso.teaching.domain.model.TeacherAssignment;
import ml.kalanblowso.teaching.domain.vo.TeacherId;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TeacherAssignmentJpaEntity;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TeacherJpaEntity;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository.TeacherAssignmentJpaRepository;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository.TeacherJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class TeacherRepositoryAdapter implements TeacherRepository, TeacherAssignmentRepository {

    private final TeacherJpaRepository teacherJpaRepository;
    private final TeacherAssignmentJpaRepository teacherAssignmentJpaRepository;

    public TeacherRepositoryAdapter(TeacherJpaRepository teacherJpaRepository,
                                    TeacherAssignmentJpaRepository teacherAssignmentJpaRepository) {
        this.teacherJpaRepository = teacherJpaRepository;
        this.teacherAssignmentJpaRepository = teacherAssignmentJpaRepository;
    }

    @Override
    public Optional<Teacher> findById(TeacherId id) {
        return teacherJpaRepository.findById(id.getId()).map(TeacherJpaEntity::toDomaine);
    }

    @Override
    public boolean existsById(TeacherId id) {
        return teacherJpaRepository.existsById(id.getId());
    }

    @Override
    public void save(Teacher teacher) {
        teacherJpaRepository.save(new TeacherJpaEntity(
                teacher.id().getId(),
                teacher.nom(),
                teacher.prenoms(),
                teacher.email()
        ));
    }

    @Override
    public Optional<TeacherAssignment> findById(UUID id) {
        return teacherAssignmentJpaRepository.findById(id).map(TeacherAssignmentJpaEntity::toDomaine);
    }

    @Override
    public void save(TeacherAssignment assignment) {
        teacherAssignmentJpaRepository.save(new TeacherAssignmentJpaEntity(
                UUID.randomUUID(),
                assignment.teacherId().getId(),
                assignment.classId(),
                assignment.period(),
                assignment.subjectId()
        ));
    }
}
