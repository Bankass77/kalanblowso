package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.domain.model.TypeStructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.TypeStructureAdministrativeVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeStructureAdministrativeVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TypeStructureAdministrativeVersionOutputAdapter implements TypeStructureAdministrativeVersionOutputPort {

    private final TypeStructureAdministrativeVersionJpaRepository jpaRepository;
    private final TypeStructureAdministrativeVersionMapper mapper;

    public TypeStructureAdministrativeVersionOutputAdapter(TypeStructureAdministrativeVersionJpaRepository jpaRepository,
                                                           TypeStructureAdministrativeVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<TypeStructureAdministrativeVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<TypeStructureAdministrativeVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(TypeStructureAdministrativeVersion typeStructureAdministrativeVersion) {
        jpaRepository.save(mapper.toEntity(typeStructureAdministrativeVersion));
    }
}
