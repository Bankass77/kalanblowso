package ml.kalanblowso.enrollment.infrastructure.adapter.out;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.SchoolClassEntity;
import ml.kalanblowso.enrollment.application.port.output.AcademicStructurePort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AcademicStructurePortStub implements AcademicStructurePort {

    private final EntityManager entityManager;

    public AcademicStructurePortStub(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public boolean schoolClassExiste(UUID schoolClassId) {
        return entityManager.find(SchoolClassEntity.class, schoolClassId) != null;
    }

    @Override
    public Optional<ClassCapacityInfo> findClassCapacityForUpdate(UUID schoolClassId) {
        SchoolClassEntity entity = entityManager.find(SchoolClassEntity.class, schoolClassId, LockModeType.PESSIMISTIC_WRITE);
        if (entity == null) return Optional.empty();
        return Optional.of(new ClassCapacityInfo(entity.getId(), entity.getCapacity()));
    }
}
