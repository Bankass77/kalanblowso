package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.UniteGeographiqueOutputPort;
import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.UniteGeographiqueJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.UniteGeographiqueMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UniteGeographiqueOutputAdapter implements UniteGeographiqueOutputPort {

    private final UniteGeographiqueJpaRepository jpaRepository;
    private final UniteGeographiqueMapper mapper;

    public UniteGeographiqueOutputAdapter(UniteGeographiqueJpaRepository jpaRepository, UniteGeographiqueMapper mapper) {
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
    public Page<UniteGeographique> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toDomaine);
    }

    @Override
    public Page<UniteGeographique> findByStatut(StatutUniteGeographique statut, Pageable pageable) {
        return jpaRepository.findAll(pageable)
                .filter(e -> e.getStatut() == statut)
                .map(mapper::toDomaine);
    }

    @Override
    public Page<UniteGeographique> findByTypeUniteGeographiqueId(Id typeUniteGeographiqueId, Pageable pageable) {
        return jpaRepository.findAll(pageable)
                .filter(e -> e.getTypeUniteGeographiqueId().equals(typeUniteGeographiqueId.getId()))
                .map(mapper::toDomaine);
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
