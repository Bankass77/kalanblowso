package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.EtablissementVersionOutputPort;
import ml.kalanblowso.organization.domain.model.EtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.EtablissementVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.EtablissementVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class EtablissementVersionOutputAdapter implements EtablissementVersionOutputPort {

    private final EtablissementVersionJpaRepository jpaRepository;
    private final EtablissementVersionMapper mapper;

    public EtablissementVersionOutputAdapter(EtablissementVersionJpaRepository jpaRepository,
                                             EtablissementVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<EtablissementVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<EtablissementVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(EtablissementVersion etablissementVersion) {
        jpaRepository.save(mapper.toEntity(etablissementVersion));
    }
}
