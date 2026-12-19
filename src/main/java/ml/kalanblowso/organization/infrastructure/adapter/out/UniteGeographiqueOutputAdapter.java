package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.UniteGeographiqueOutputPort;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.UniteGeographiqueJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.UniteGeographiqueMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class UniteGeographiqueOutputAdapter implements UniteGeographiqueOutputPort {

    private final UniteGeographiqueJpaRepository jpaRepository;
    private final UniteGeographiqueMapper mapper;

    public UniteGeographiqueOutputAdapter(UniteGeographiqueJpaRepository jpaRepository,
                                          UniteGeographiqueMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<UniteGeographique> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<UniteGeographique> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomaine);
    }

    @Override
    public List<UniteGeographique> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<UniteGeographique> findByStatut(StatutUniteGeographique statut) {
        return jpaRepository.findAll().stream()
                .filter(e -> e.getStatut() == statut)
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<UniteGeographique> findByTypeUniteGeographiqueId(Id typeUniteGeographiqueId) {
        return jpaRepository.findByTypeUniteGeographiqueId(typeUniteGeographiqueId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(UniteGeographique uniteGeographique) {
        jpaRepository.save(mapper.toEntity(uniteGeographique));
    }

    @Override
    public void delete(UniteGeographique uniteGeographique) {
        jpaRepository.delete(mapper.toEntity(uniteGeographique));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
