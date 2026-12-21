package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.StructureAdministrativeOutputPort;
import ml.kalanblowso.organization.domain.model.StructureAdministrative;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.StructureAdministrativeJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.StructureAdministrativeMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class StructureAdministrativeOutputAdapter implements StructureAdministrativeOutputPort {

    private final StructureAdministrativeJpaRepository jpaRepository;
    private final StructureAdministrativeMapper mapper;

    public StructureAdministrativeOutputAdapter(StructureAdministrativeJpaRepository jpaRepository,
                                                StructureAdministrativeMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<StructureAdministrative> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<StructureAdministrative> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomaine);
    }

    @Override
    public PageResult<StructureAdministrative> findAll(PageRequest pageRequest) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        var page = jpaRepository.findAll(pageable).map(mapper::toDomaine);
        return PageResult.of(page.getContent(), page.getTotalElements(), page.getNumber(), page.getSize());
    }

    @Override
    public List<StructureAdministrative> findByStatut(StatutStructureAdministrative statut) {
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
    public void save(StructureAdministrative structureAdministrative) {
        jpaRepository.save(mapper.toEntity(structureAdministrative));
    }

    @Override
    public void delete(StructureAdministrative structureAdministrative) {
        jpaRepository.delete(mapper.toEntity(structureAdministrative));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
