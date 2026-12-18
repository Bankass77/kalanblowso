package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.StatutJuridiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.model.StatutJuridiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StatutJuridiqueVersionEntity;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.StatutJuridiqueVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class StatutJuridiqueVersionOutputAdapter implements StatutJuridiqueVersionOutputPort {

    private final StatutJuridiqueVersionJpaRepository jpaRepository;

    public StatutJuridiqueVersionOutputAdapter(StatutJuridiqueVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<StatutJuridiqueVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public List<StatutJuridiqueVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(StatutJuridiqueVersion statutJuridiqueVersion) {
        jpaRepository.save(toEntity(statutJuridiqueVersion));
    }

    private StatutJuridiqueVersion toDomaine(StatutJuridiqueVersionEntity entity) {
        return new StatutJuridiqueVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                null,
                null
        );
    }

    private StatutJuridiqueVersionEntity toEntity(StatutJuridiqueVersion domaine) {
        StatutJuridiqueVersionEntity entity = new StatutJuridiqueVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        return entity;
    }
}
