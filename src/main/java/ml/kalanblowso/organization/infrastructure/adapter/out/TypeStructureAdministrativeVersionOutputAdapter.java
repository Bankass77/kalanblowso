package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.domain.model.TypeStructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeStructureAdministrativeVersionEntity;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeStructureAdministrativeVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TypeStructureAdministrativeVersionOutputAdapter implements TypeStructureAdministrativeVersionOutputPort {

    private final TypeStructureAdministrativeVersionJpaRepository jpaRepository;

    public TypeStructureAdministrativeVersionOutputAdapter(TypeStructureAdministrativeVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<TypeStructureAdministrativeVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public List<TypeStructureAdministrativeVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(TypeStructureAdministrativeVersion typeStructureAdministrativeVersion) {
        jpaRepository.save(toEntity(typeStructureAdministrativeVersion));
    }

    private TypeStructureAdministrativeVersion toDomaine(TypeStructureAdministrativeVersionEntity entity) {
        return new TypeStructureAdministrativeVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                null,
                null
        );
    }

    private TypeStructureAdministrativeVersionEntity toEntity(TypeStructureAdministrativeVersion domaine) {
        TypeStructureAdministrativeVersionEntity entity = new TypeStructureAdministrativeVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        return entity;
    }
}
