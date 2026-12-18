package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RattachementGroupeVersionOutputPort;
import ml.kalanblowso.organization.domain.model.RattachementGroupeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RattachementGroupeVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RattachementGroupeVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RattachementGroupeVersionOutputAdapter implements RattachementGroupeVersionOutputPort {

    private final RattachementGroupeVersionJpaRepository jpaRepository;
    private final RattachementGroupeVersionMapper mapper;

    public RattachementGroupeVersionOutputAdapter(RattachementGroupeVersionJpaRepository jpaRepository,
                                                  RattachementGroupeVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RattachementGroupeVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RattachementGroupeVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RattachementGroupeVersion rattachementGroupeVersion) {
        jpaRepository.save(mapper.toEntity(rattachementGroupeVersion));
    }
}
