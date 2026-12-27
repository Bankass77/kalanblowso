package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence;

import ml.kalanblowso.attendance.application.port.in.TeacherAbsenceUseCase;
import ml.kalanblowso.attendance.application.port.output.TeacherAbsenceOutputPort;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity.TeacherAbsenceJpaEntity;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository.TeacherAbsenceJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class TeacherAbsenceRepositoryAdapter implements TeacherAbsenceOutputPort {

    private final TeacherAbsenceJpaRepository repository;

    public TeacherAbsenceRepositoryAdapter(TeacherAbsenceJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<TeacherAbsenceUseCase.TeacherAbsenceView> findAll() {
        return repository.findAll().stream().map(this::toView).toList();
    }

    @Override
    public List<TeacherAbsenceUseCase.TeacherAbsenceView> findByTeacherId(UUID teacherId) {
        return repository.findByTeacherId(teacherId).stream().map(this::toView).toList();
    }

    @Override
    public List<TeacherAbsenceUseCase.TeacherAbsenceView> findByAccountId(String accountId) {
        return repository.findByAccountId(accountId).stream().map(this::toView).toList();
    }

    @Override
    public void save(UUID id, UUID teacherId, String accountId, String startDate, String endDate, String reason, String status) {
        repository.save(new TeacherAbsenceJpaEntity(id, teacherId, accountId, LocalDate.parse(startDate), LocalDate.parse(endDate), reason, status));
    }

    @Override
    public void updateStatus(UUID id, String status) {
        TeacherAbsenceJpaEntity entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Absence enseignant introuvable"));
        entity.setStatus(status);
        repository.save(entity);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    private TeacherAbsenceUseCase.TeacherAbsenceView toView(TeacherAbsenceJpaEntity e) {
        return new TeacherAbsenceUseCase.TeacherAbsenceView(
                e.getId().toString(),
                e.getTeacherId().toString(),
                e.getStartDate().toString(),
                e.getEndDate().toString(),
                e.getReason(),
                e.getStatus()
        );
    }
}
