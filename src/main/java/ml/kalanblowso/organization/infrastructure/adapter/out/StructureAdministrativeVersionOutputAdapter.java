package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.StructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.domain.model.StructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StructureAdministrativeVersionEntity;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.StructureAdministrativeVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class StructureAdministrativeVersionOutputAdapter implements StructureAdministrativeVersionOutputPort {

    private final StructureAdministrativeVersionJpaRepository jpaRepository;

    public StructureAdministrativeVersionOutputAdapter(StructureAdministrativeVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<StructureAdministrativeVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public List<StructureAdministrativeVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(StructureAdministrativeVersion structureAdministrativeVersion) {
        jpaRepository.save(toEntity(structureAdministrativeVersion));
    }

    private StructureAdministrativeVersion toDomaine(StructureAdministrativeVersionEntity entity) {
        return new StructureAdministrativeVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                null,
                null
        );
    }

    private StructureAdministrativeVersionEntity toEntity(StructureAdministrativeVersion domaine) {
        StructureAdministrativeVersionEntity entity = new StructureAdministrativeVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        return entity;
    }
}
