package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RattachementAdministratifVersionOutputPort;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RattachementAdministratifVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RattachementAdministratifVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RattachementAdministratifVersionOutputAdapter implements RattachementAdministratifVersionOutputPort {

    private final RattachementAdministratifVersionJpaRepository jpaRepository;
    private final RattachementAdministratifVersionMapper mapper;

    public RattachementAdministratifVersionOutputAdapter(RattachementAdministratifVersionJpaRepository jpaRepository,
                                                          RattachementAdministratifVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RattachementAdministratifVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RattachementAdministratifVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RattachementAdministratifVersion rattachementAdministratifVersion) {
        jpaRepository.save(mapper.toEntity(rattachementAdministratifVersion));
    }
}
