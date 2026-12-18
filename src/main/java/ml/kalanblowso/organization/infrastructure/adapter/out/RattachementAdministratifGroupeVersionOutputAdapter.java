package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RattachementAdministratifGroupeVersionOutputPort;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RattachementAdministratifGroupeVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RattachementAdministratifGroupeVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RattachementAdministratifGroupeVersionOutputAdapter implements RattachementAdministratifGroupeVersionOutputPort {

    private final RattachementAdministratifGroupeVersionJpaRepository jpaRepository;
    private final RattachementAdministratifGroupeVersionMapper mapper;

    public RattachementAdministratifGroupeVersionOutputAdapter(RattachementAdministratifGroupeVersionJpaRepository jpaRepository,
                                                                RattachementAdministratifGroupeVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RattachementAdministratifGroupeVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RattachementAdministratifGroupeVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RattachementAdministratifGroupeVersion rattachementAdministratifGroupeVersion) {
        jpaRepository.save(mapper.toEntity(rattachementAdministratifGroupeVersion));
    }
}
