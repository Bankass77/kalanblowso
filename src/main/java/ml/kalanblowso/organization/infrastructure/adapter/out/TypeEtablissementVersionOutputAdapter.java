package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeEtablissementVersionOutputPort;
import ml.kalanblowso.organization.domain.model.TypeEtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.TypeEtablissementVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeEtablissementVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TypeEtablissementVersionOutputAdapter implements TypeEtablissementVersionOutputPort {

    private final TypeEtablissementVersionJpaRepository jpaRepository;
    private final TypeEtablissementVersionMapper mapper;

    public TypeEtablissementVersionOutputAdapter(TypeEtablissementVersionJpaRepository jpaRepository,
                                                 TypeEtablissementVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<TypeEtablissementVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<TypeEtablissementVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(TypeEtablissementVersion typeEtablissementVersion) {
        jpaRepository.save(mapper.toEntity(typeEtablissementVersion));
    }
}
