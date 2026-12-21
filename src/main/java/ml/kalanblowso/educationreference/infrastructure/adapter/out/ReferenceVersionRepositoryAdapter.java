package ml.kalanblowso.educationreference.infrastructure.adapter.out;

import ml.kalanblowso.educationreference.application.port.output.ReferenceVersionRepository;
import ml.kalanblowso.educationreference.domain.model.ReferenceVersion;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity.ReferenceVersionEntity;
import ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.repository.ReferenceVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ReferenceVersionRepositoryAdapter implements ReferenceVersionRepository {

    private final ReferenceVersionJpaRepository jpaRepository;

    public ReferenceVersionRepositoryAdapter(ReferenceVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<ReferenceVersion> findById(ReferenceId id) {
        return jpaRepository.findById(id.getId()).map(ReferenceVersionEntity::toDomaine);
    }

    @Override
    public void save(ReferenceVersion version) {
        jpaRepository.save(new ReferenceVersionEntity(
                version.id().getId(), version.version(), version.publiee(), version.datePublication()
        ));
    }
}
