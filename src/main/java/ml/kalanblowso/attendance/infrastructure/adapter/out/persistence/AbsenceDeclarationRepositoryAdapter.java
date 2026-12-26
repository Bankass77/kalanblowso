package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence;

import ml.kalanblowso.attendance.application.port.in.AbsenceUseCase;
import ml.kalanblowso.attendance.application.port.output.AbsenceDeclarationOutputPort;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity.AbsenceDeclarationJpaEntity;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository.AbsenceDeclarationJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class AbsenceDeclarationRepositoryAdapter implements AbsenceDeclarationOutputPort {

    private final AbsenceDeclarationJpaRepository repository;

    public AbsenceDeclarationRepositoryAdapter(AbsenceDeclarationJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AbsenceUseCase.AbsenceView> findAll() {
        return repository.findAll().stream().map(this::toView).toList();
    }

    @Override
    public List<AbsenceUseCase.AbsenceView> findByLearnerId(UUID learnerId) {
        return repository.findByLearnerId(learnerId).stream().map(this::toView).toList();
    }

    @Override
    public void save(UUID id, UUID learnerId, UUID enrollmentId, String status, String date) {
        repository.save(new AbsenceDeclarationJpaEntity(id, learnerId, enrollmentId, status, LocalDate.parse(date)));
    }

    private AbsenceUseCase.AbsenceView toView(AbsenceDeclarationJpaEntity e) {
        return new AbsenceUseCase.AbsenceView(
                e.getId().toString(),
                e.getEnrollmentId().toString(),
                e.getLearnerId().toString(),
                e.getStatus(),
                e.getAbsenceDate().toString()
        );
    }
}
