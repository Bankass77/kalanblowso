package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RattachementGroupeOutputPort;
import ml.kalanblowso.organization.domain.model.RattachementGroupe;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RattachementGroupeJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RattachementGroupeMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RattachementGroupeOutputAdapter implements RattachementGroupeOutputPort {

    private final RattachementGroupeJpaRepository jpaRepository;
    private final RattachementGroupeMapper mapper;

    public RattachementGroupeOutputAdapter(RattachementGroupeJpaRepository jpaRepository,
                                           RattachementGroupeMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RattachementGroupe> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RattachementGroupe> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementGroupe> findByEtablissementId(Id etablissementId) {
        return jpaRepository.findByEtablissementId(etablissementId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementGroupe> findByGroupeScolaireId(Id groupeScolaireId) {
        return jpaRepository.findByGroupeScolaireId(groupeScolaireId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RattachementGroupe rattachementGroupe) {
        jpaRepository.save(mapper.toEntity(rattachementGroupe));
    }

    @Override
    public void delete(RattachementGroupe rattachementGroupe) {
        jpaRepository.delete(mapper.toEntity(rattachementGroupe));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
