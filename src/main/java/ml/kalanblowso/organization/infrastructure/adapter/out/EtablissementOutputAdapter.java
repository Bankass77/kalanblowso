package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.EtablissementOutputPort;
import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.EtablissementMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.EtablissementJpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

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
    public PageResult<Etablissement> findAll(PageRequest pageRequest) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        var page = jpaRepository.findAll(pageable).map(mapper::toDomaine);
        return PageResult.of(page.getContent(), page.getTotalElements(), page.getNumber(), page.getSize());
    }

    @Override
    public List<Etablissement> findByStatut(StatutEtablissement statut) {
        return jpaRepository.findAll().stream()
                .filter(e -> e.getStatut() == statut)
                .map(mapper::toDomaine)
                .toList();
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
