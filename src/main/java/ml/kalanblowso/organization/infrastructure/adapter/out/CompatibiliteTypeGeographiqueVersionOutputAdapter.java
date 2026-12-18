package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.CompatibiliteTypeGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.CompatibiliteTypeGeographiqueVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.CompatibiliteTypeGeographiqueVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CompatibiliteTypeGeographiqueVersionOutputAdapter implements CompatibiliteTypeGeographiqueVersionOutputPort {

    private final CompatibiliteTypeGeographiqueVersionJpaRepository jpaRepository;
    private final CompatibiliteTypeGeographiqueVersionMapper mapper;

    public CompatibiliteTypeGeographiqueVersionOutputAdapter(CompatibiliteTypeGeographiqueVersionJpaRepository jpaRepository,
                                                             CompatibiliteTypeGeographiqueVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<CompatibiliteTypeGeographiqueVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<CompatibiliteTypeGeographiqueVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(CompatibiliteTypeGeographiqueVersion compatibiliteTypeGeographiqueVersion) {
        jpaRepository.save(mapper.toEntity(compatibiliteTypeGeographiqueVersion));
    }
}
