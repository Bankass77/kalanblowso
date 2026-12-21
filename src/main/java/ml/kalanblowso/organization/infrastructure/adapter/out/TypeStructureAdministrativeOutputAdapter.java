package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeOutputPort;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeStructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeStructureAdministrativeJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.TypeStructureAdministrativeMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TypeStructureAdministrativeOutputAdapter implements TypeStructureAdministrativeOutputPort {

    private final TypeStructureAdministrativeJpaRepository jpaRepository;
    private final TypeStructureAdministrativeMapper mapper;

    public TypeStructureAdministrativeOutputAdapter(TypeStructureAdministrativeJpaRepository jpaRepository,
                                                    TypeStructureAdministrativeMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<TypeStructureAdministrative> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<TypeStructureAdministrative> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomaine);
    }

    @Override
    public PageResult<TypeStructureAdministrative> findAll(PageRequest pageRequest) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        var page = jpaRepository.findAll(pageable).map(mapper::toDomaine);
        return PageResult.of(page.getContent(), page.getTotalElements(), page.getNumber(), page.getSize());
    }

    @Override
    public List<TypeStructureAdministrative> findByStatut(StatutReference statut) {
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
    public void save(TypeStructureAdministrative typeStructureAdministrative) {
        jpaRepository.save(mapper.toEntity(typeStructureAdministrative));
    }

    @Override
    public void delete(TypeStructureAdministrative typeStructureAdministrative) {
        jpaRepository.delete(mapper.toEntity(typeStructureAdministrative));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
