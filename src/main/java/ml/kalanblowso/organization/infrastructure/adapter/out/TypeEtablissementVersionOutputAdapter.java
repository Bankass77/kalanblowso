package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeEtablissementVersionOutputPort;
import ml.kalanblowso.organization.domain.model.TypeEtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeEtablissementVersionEntity;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeEtablissementVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TypeEtablissementVersionOutputAdapter implements TypeEtablissementVersionOutputPort {

    private final TypeEtablissementVersionJpaRepository jpaRepository;

    public TypeEtablissementVersionOutputAdapter(TypeEtablissementVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<TypeEtablissementVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public List<TypeEtablissementVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(TypeEtablissementVersion typeEtablissementVersion) {
        jpaRepository.save(toEntity(typeEtablissementVersion));
    }

    private TypeEtablissementVersion toDomaine(TypeEtablissementVersionEntity entity) {
        return new TypeEtablissementVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                null,
                null
        );
    }

    private TypeEtablissementVersionEntity toEntity(TypeEtablissementVersion domaine) {
        TypeEtablissementVersionEntity entity = new TypeEtablissementVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        return entity;
    }
}
