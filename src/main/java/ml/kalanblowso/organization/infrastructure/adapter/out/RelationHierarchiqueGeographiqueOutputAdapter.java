package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RelationHierarchiqueGeographiqueOutputPort;
import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RelationHierarchiqueGeographiqueJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RelationHierarchiqueGeographiqueMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RelationHierarchiqueGeographiqueOutputAdapter implements RelationHierarchiqueGeographiqueOutputPort {

    private final RelationHierarchiqueGeographiqueJpaRepository jpaRepository;
    private final RelationHierarchiqueGeographiqueMapper mapper;

    public RelationHierarchiqueGeographiqueOutputAdapter(RelationHierarchiqueGeographiqueJpaRepository jpaRepository,
                                                         RelationHierarchiqueGeographiqueMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RelationHierarchiqueGeographique> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RelationHierarchiqueGeographique> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RelationHierarchiqueGeographique> findByUniteParentId(Id uniteParentId) {
        return jpaRepository.findByUniteParentId(uniteParentId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RelationHierarchiqueGeographique> findByUniteEnfantId(Id uniteEnfantId) {
        return jpaRepository.findByUniteEnfantId(uniteEnfantId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RelationHierarchiqueGeographique relationHierarchiqueGeographique) {
        jpaRepository.save(mapper.toEntity(relationHierarchiqueGeographique));
    }

    @Override
    public void delete(RelationHierarchiqueGeographique relationHierarchiqueGeographique) {
        jpaRepository.delete(mapper.toEntity(relationHierarchiqueGeographique));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
