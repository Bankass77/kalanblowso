package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.StatutJuridiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.model.StatutJuridiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.StatutJuridiqueVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.StatutJuridiqueVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class StatutJuridiqueVersionOutputAdapter implements StatutJuridiqueVersionOutputPort {

    private final StatutJuridiqueVersionJpaRepository jpaRepository;
    private final StatutJuridiqueVersionMapper mapper;

    public StatutJuridiqueVersionOutputAdapter(StatutJuridiqueVersionJpaRepository jpaRepository,
                                               StatutJuridiqueVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<StatutJuridiqueVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<StatutJuridiqueVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(StatutJuridiqueVersion statutJuridiqueVersion) {
        jpaRepository.save(mapper.toEntity(statutJuridiqueVersion));
    }
}
