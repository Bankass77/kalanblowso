package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.UniteGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.model.UniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.UniteGeographiqueVersionEntity;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.UniteGeographiqueVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class UniteGeographiqueVersionOutputAdapter implements UniteGeographiqueVersionOutputPort {

    private final UniteGeographiqueVersionJpaRepository jpaRepository;

    public UniteGeographiqueVersionOutputAdapter(UniteGeographiqueVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<UniteGeographiqueVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public List<UniteGeographiqueVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(UniteGeographiqueVersion uniteGeographiqueVersion) {
        jpaRepository.save(toEntity(uniteGeographiqueVersion));
    }

    private UniteGeographiqueVersion toDomaine(UniteGeographiqueVersionEntity entity) {
        return new UniteGeographiqueVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                null,
                null
        );
    }

    private UniteGeographiqueVersionEntity toEntity(UniteGeographiqueVersion domaine) {
        UniteGeographiqueVersionEntity entity = new UniteGeographiqueVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        return entity;
    }
}
