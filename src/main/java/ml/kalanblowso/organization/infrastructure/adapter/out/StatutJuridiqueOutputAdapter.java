package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.StatutJuridiqueOutputPort;
import ml.kalanblowso.organization.domain.model.StatutJuridique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.StatutJuridiqueJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.StatutJuridiqueMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class StatutJuridiqueOutputAdapter implements StatutJuridiqueOutputPort {

    private final StatutJuridiqueJpaRepository jpaRepository;
    private final StatutJuridiqueMapper mapper;

    public StatutJuridiqueOutputAdapter(StatutJuridiqueJpaRepository jpaRepository,
                                        StatutJuridiqueMapper mapper) {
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
    public List<StatutJuridique> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<StatutJuridique> findByStatut(StatutReference statut) {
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
