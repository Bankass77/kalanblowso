package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeUniteGeographiqueVersionEntity;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeUniteGeographiqueVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TypeUniteGeographiqueVersionOutputAdapter implements TypeUniteGeographiqueVersionOutputPort {

    private final TypeUniteGeographiqueVersionJpaRepository jpaRepository;

    public TypeUniteGeographiqueVersionOutputAdapter(TypeUniteGeographiqueVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<TypeUniteGeographiqueVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public List<TypeUniteGeographiqueVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(TypeUniteGeographiqueVersion typeUniteGeographiqueVersion) {
        jpaRepository.save(toEntity(typeUniteGeographiqueVersion));
    }

    private TypeUniteGeographiqueVersion toDomaine(TypeUniteGeographiqueVersionEntity entity) {
        return new TypeUniteGeographiqueVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                null,
                null
        );
    }

    private TypeUniteGeographiqueVersionEntity toEntity(TypeUniteGeographiqueVersion domaine) {
        TypeUniteGeographiqueVersionEntity entity = new TypeUniteGeographiqueVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        return entity;
    }
}
