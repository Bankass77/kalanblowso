package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.CompatibiliteTypeGeographiqueOutputPort;
import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.CompatibiliteTypeGeographiqueJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.CompatibiliteTypeGeographiqueMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CompatibiliteTypeGeographiqueOutputAdapter implements CompatibiliteTypeGeographiqueOutputPort {

    private final CompatibiliteTypeGeographiqueJpaRepository jpaRepository;
    private final CompatibiliteTypeGeographiqueMapper mapper;

    public CompatibiliteTypeGeographiqueOutputAdapter(CompatibiliteTypeGeographiqueJpaRepository jpaRepository,
                                                      CompatibiliteTypeGeographiqueMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<CompatibiliteTypeGeographique> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public PageResult<CompatibiliteTypeGeographique> findAll(PageRequest pageRequest) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        var page = jpaRepository.findAll(pageable).map(mapper::toDomaine);
        return PageResult.of(page.getContent(), page.getTotalElements(), page.getNumber(), page.getSize());
    }

    @Override
    public List<CompatibiliteTypeGeographique> findByTypeParentId(Id typeParentId) {
        return jpaRepository.findByTypeParentId(typeParentId.getId()).stream()
                .map(mapper::toDomaine)
                .toList();
    }

    @Override
    public List<CompatibiliteTypeGeographique> findByTypeEnfantId(Id typeEnfantId) {
        return jpaRepository.findByTypeEnfantId(typeEnfantId.getId()).stream()
                .map(mapper::toDomaine)
                .toList();
    }

    @Override
    public List<CompatibiliteTypeGeographique> findByStatut(StatutReference statut) {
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
    public void save(CompatibiliteTypeGeographique compatibiliteTypeGeographique) {
        jpaRepository.save(mapper.toEntity(compatibiliteTypeGeographique));
    }

    @Override
    public void delete(CompatibiliteTypeGeographique compatibiliteTypeGeographique) {
        jpaRepository.delete(mapper.toEntity(compatibiliteTypeGeographique));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
