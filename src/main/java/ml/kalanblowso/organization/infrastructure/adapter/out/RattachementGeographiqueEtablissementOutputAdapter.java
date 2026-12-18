package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RattachementGeographiqueEtablissementOutputPort;
import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RattachementGeographiqueEtablissementJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RattachementGeographiqueEtablissementMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RattachementGeographiqueEtablissementOutputAdapter implements RattachementGeographiqueEtablissementOutputPort {

    private final RattachementGeographiqueEtablissementJpaRepository jpaRepository;
    private final RattachementGeographiqueEtablissementMapper mapper;

    public RattachementGeographiqueEtablissementOutputAdapter(RattachementGeographiqueEtablissementJpaRepository jpaRepository,
                                                              RattachementGeographiqueEtablissementMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RattachementGeographiqueEtablissement> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RattachementGeographiqueEtablissement> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementGeographiqueEtablissement> findByEtablissementId(Id etablissementId) {
        return jpaRepository.findByEtablissementId(etablissementId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementGeographiqueEtablissement> findByCommuneId(Id communeId) {
        return jpaRepository.findByCommuneId(communeId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RattachementGeographiqueEtablissement rattachementGeographiqueEtablissement) {
        jpaRepository.save(mapper.toEntity(rattachementGeographiqueEtablissement));
    }

    @Override
    public void delete(RattachementGeographiqueEtablissement rattachementGeographiqueEtablissement) {
        jpaRepository.delete(mapper.toEntity(rattachementGeographiqueEtablissement));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
