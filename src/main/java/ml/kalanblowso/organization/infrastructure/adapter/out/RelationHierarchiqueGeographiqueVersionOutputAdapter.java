package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RelationHierarchiqueGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RelationHierarchiqueGeographiqueVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RelationHierarchiqueGeographiqueVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RelationHierarchiqueGeographiqueVersionOutputAdapter implements RelationHierarchiqueGeographiqueVersionOutputPort {

    private final RelationHierarchiqueGeographiqueVersionJpaRepository jpaRepository;
    private final RelationHierarchiqueGeographiqueVersionMapper mapper;

    public RelationHierarchiqueGeographiqueVersionOutputAdapter(RelationHierarchiqueGeographiqueVersionJpaRepository jpaRepository,
                                                                RelationHierarchiqueGeographiqueVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RelationHierarchiqueGeographiqueVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RelationHierarchiqueGeographiqueVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RelationHierarchiqueGeographiqueVersion relationHierarchiqueGeographiqueVersion) {
        jpaRepository.save(mapper.toEntity(relationHierarchiqueGeographiqueVersion));
    }
}
