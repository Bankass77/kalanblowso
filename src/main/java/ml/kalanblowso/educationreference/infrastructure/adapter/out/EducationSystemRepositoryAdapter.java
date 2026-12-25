package ml.kalanblowso.educationreference.infrastructure.adapter.out;

import ml.kalanblowso.educationreference.application.port.output.EducationSystemRepository;
import ml.kalanblowso.educationreference.domain.model.EducationSystem;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity.EducationSystemEntity;
import ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.repository.EducationSystemJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class EducationSystemRepositoryAdapter implements EducationSystemRepository {

    private final EducationSystemJpaRepository jpaRepository;

    public EducationSystemRepositoryAdapter(EducationSystemJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<EducationSystem> findById(ReferenceId id) {
        return jpaRepository.findById(id.getId()).map(EducationSystemEntity::toDomaine);
    }

    @Override
    public Optional<EducationSystem> findByCode(String code) {
        return jpaRepository.findByCode(code).map(EducationSystemEntity::toDomaine);
    }

    @Override
    public void save(EducationSystem system) {
        jpaRepository.save(new EducationSystemEntity(
                system.id().getId(), system.code(), system.nom(), system.pays(), system.actif()
        ));
    }
}
