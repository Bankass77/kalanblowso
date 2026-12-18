package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.EtablissementVersionOutputPort;
import ml.kalanblowso.organization.domain.model.EtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.EtablissementVersionEntity;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.EtablissementVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class EtablissementVersionOutputAdapter implements EtablissementVersionOutputPort {

    private final EtablissementVersionJpaRepository jpaRepository;

    public EtablissementVersionOutputAdapter(EtablissementVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<EtablissementVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public List<EtablissementVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(EtablissementVersion etablissementVersion) {
        jpaRepository.save(toEntity(etablissementVersion));
    }

    private EtablissementVersion toDomaine(EtablissementVersionEntity entity) {
        return new EtablissementVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                null,
                null
        );
    }

    private EtablissementVersionEntity toEntity(EtablissementVersion domaine) {
        EtablissementVersionEntity entity = new EtablissementVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        return entity;
    }
}
