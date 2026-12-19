package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.EtablissementOutputPort;
import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.EtablissementJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.EtablissementMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class EtablissementOutputAdapter implements EtablissementOutputPort {

    private final EtablissementJpaRepository jpaRepository;
    private final EtablissementMapper mapper;

    public EtablissementOutputAdapter(EtablissementJpaRepository jpaRepository, EtablissementMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Etablissement> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<Etablissement> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomaine);
    }

    @Override
    public List<Etablissement> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<Etablissement> findByStatut(StatutEtablissement statut) {
        return jpaRepository.findAll().stream()
                .filter(e -> e.getStatut() == statut)
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(Etablissement etablissement) {
        jpaRepository.save(mapper.toEntity(etablissement));
    }

    @Override
    public void delete(Etablissement etablissement) {
        jpaRepository.delete(mapper.toEntity(etablissement));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
