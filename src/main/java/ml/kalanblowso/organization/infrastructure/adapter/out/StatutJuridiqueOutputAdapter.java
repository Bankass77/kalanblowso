package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.StatutJuridiqueOutputPort;
import ml.kalanblowso.organization.domain.model.StatutJuridique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.StatutJuridiqueJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.StatutJuridiqueMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StatutJuridiqueOutputAdapter implements StatutJuridiqueOutputPort {

    private final StatutJuridiqueJpaRepository jpaRepository;
    private final StatutJuridiqueMapper mapper;

    public StatutJuridiqueOutputAdapter(StatutJuridiqueJpaRepository jpaRepository, StatutJuridiqueMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<StatutJuridique> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<StatutJuridique> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomaine);
    }

    @Override
    public Page<StatutJuridique> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toDomaine);
    }

    @Override
    public Page<StatutJuridique> findByStatut(StatutReference statut, Pageable pageable) {
        return jpaRepository.findAll(pageable)
                .filter(e -> e.getStatut() == statut)
                .map(mapper::toDomaine);
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(StatutJuridique statutJuridique) {
        jpaRepository.save(mapper.toEntity(statutJuridique));
    }

    @Override
    public void delete(StatutJuridique statutJuridique) {
        jpaRepository.delete(mapper.toEntity(statutJuridique));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
