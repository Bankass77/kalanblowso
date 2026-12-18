package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.UniteGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.model.UniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.UniteGeographiqueVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.UniteGeographiqueVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class UniteGeographiqueVersionOutputAdapter implements UniteGeographiqueVersionOutputPort {

    private final UniteGeographiqueVersionJpaRepository jpaRepository;
    private final UniteGeographiqueVersionMapper mapper;

    public UniteGeographiqueVersionOutputAdapter(UniteGeographiqueVersionJpaRepository jpaRepository,
                                                 UniteGeographiqueVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<UniteGeographiqueVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<UniteGeographiqueVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(UniteGeographiqueVersion uniteGeographiqueVersion) {
        jpaRepository.save(mapper.toEntity(uniteGeographiqueVersion));
    }
}
