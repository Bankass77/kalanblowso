package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.TypeUniteGeographiqueVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeUniteGeographiqueVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TypeUniteGeographiqueVersionOutputAdapter implements TypeUniteGeographiqueVersionOutputPort {

    private final TypeUniteGeographiqueVersionJpaRepository jpaRepository;
    private final TypeUniteGeographiqueVersionMapper mapper;

    public TypeUniteGeographiqueVersionOutputAdapter(TypeUniteGeographiqueVersionJpaRepository jpaRepository,
                                                     TypeUniteGeographiqueVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<TypeUniteGeographiqueVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<TypeUniteGeographiqueVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(TypeUniteGeographiqueVersion typeUniteGeographiqueVersion) {
        jpaRepository.save(mapper.toEntity(typeUniteGeographiqueVersion));
    }
}
