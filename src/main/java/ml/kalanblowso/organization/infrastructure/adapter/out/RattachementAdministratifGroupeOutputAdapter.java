package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RattachementAdministratifGroupeOutputPort;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupe;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RattachementAdministratifGroupeJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RattachementAdministratifGroupeMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RattachementAdministratifGroupeOutputAdapter implements RattachementAdministratifGroupeOutputPort {

    private final RattachementAdministratifGroupeJpaRepository jpaRepository;
    private final RattachementAdministratifGroupeMapper mapper;

    public RattachementAdministratifGroupeOutputAdapter(RattachementAdministratifGroupeJpaRepository jpaRepository,
                                                        RattachementAdministratifGroupeMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RattachementAdministratifGroupe> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RattachementAdministratifGroupe> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementAdministratifGroupe> findByGroupeScolaireId(Id groupeScolaireId) {
        return jpaRepository.findByGroupeScolaireId(groupeScolaireId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementAdministratifGroupe> findByStructureAdministrativeId(Id structureAdministrativeId) {
        return jpaRepository.findByStructureAdministrativeId(structureAdministrativeId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RattachementAdministratifGroupe rattachementAdministratifGroupe) {
        jpaRepository.save(mapper.toEntity(rattachementAdministratifGroupe));
    }

    @Override
    public void delete(RattachementAdministratifGroupe rattachementAdministratifGroupe) {
        jpaRepository.delete(mapper.toEntity(rattachementAdministratifGroupe));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
