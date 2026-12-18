package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RattachementGeographiqueEtablissementVersionOutputPort;
import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RattachementGeographiqueEtablissementVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RattachementGeographiqueEtablissementVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RattachementGeographiqueEtablissementVersionOutputAdapter implements RattachementGeographiqueEtablissementVersionOutputPort {

    private final RattachementGeographiqueEtablissementVersionJpaRepository jpaRepository;
    private final RattachementGeographiqueEtablissementVersionMapper mapper;

    public RattachementGeographiqueEtablissementVersionOutputAdapter(RattachementGeographiqueEtablissementVersionJpaRepository jpaRepository,
                                                                     RattachementGeographiqueEtablissementVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RattachementGeographiqueEtablissementVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RattachementGeographiqueEtablissementVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RattachementGeographiqueEtablissementVersion rattachementGeographiqueEtablissementVersion) {
        jpaRepository.save(mapper.toEntity(rattachementGeographiqueEtablissementVersion));
    }
}
