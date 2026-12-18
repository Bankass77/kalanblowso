package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.StructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.domain.model.StructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.StructureAdministrativeVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.StructureAdministrativeVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class StructureAdministrativeVersionOutputAdapter implements StructureAdministrativeVersionOutputPort {

    private final StructureAdministrativeVersionJpaRepository jpaRepository;
    private final StructureAdministrativeVersionMapper mapper;

    public StructureAdministrativeVersionOutputAdapter(StructureAdministrativeVersionJpaRepository jpaRepository,
                                                       StructureAdministrativeVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<StructureAdministrativeVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<StructureAdministrativeVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(StructureAdministrativeVersion structureAdministrativeVersion) {
        jpaRepository.save(mapper.toEntity(structureAdministrativeVersion));
    }
}
