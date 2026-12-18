package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.RattachementAdministratifOutputPort;
import ml.kalanblowso.organization.domain.model.RattachementAdministratif;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.RattachementAdministratifJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.RattachementAdministratifMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RattachementAdministratifOutputAdapter implements RattachementAdministratifOutputPort {

    private final RattachementAdministratifJpaRepository jpaRepository;
    private final RattachementAdministratifMapper mapper;

    public RattachementAdministratifOutputAdapter(RattachementAdministratifJpaRepository jpaRepository,
                                                  RattachementAdministratifMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<RattachementAdministratif> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<RattachementAdministratif> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementAdministratif> findByEtablissementId(Id etablissementId) {
        return jpaRepository.findByEtablissementId(etablissementId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementAdministratif> findByStructureAdministrativeId(Id structureAdministrativeId) {
        return jpaRepository.findByStructureAdministrativeId(structureAdministrativeId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(RattachementAdministratif rattachementAdministratif) {
        jpaRepository.save(mapper.toEntity(rattachementAdministratif));
    }

    @Override
    public void delete(RattachementAdministratif rattachementAdministratif) {
        jpaRepository.delete(mapper.toEntity(rattachementAdministratif));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
