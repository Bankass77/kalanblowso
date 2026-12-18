package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeEtablissementOutputPort;
import ml.kalanblowso.organization.domain.model.TypeEtablissement;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeEtablissementJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.TypeEtablissementMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class TypeEtablissementOutputAdapter implements TypeEtablissementOutputPort {

    private final TypeEtablissementJpaRepository jpaRepository;
    private final TypeEtablissementMapper mapper;

    public TypeEtablissementOutputAdapter(TypeEtablissementJpaRepository jpaRepository, TypeEtablissementMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<TypeEtablissement> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<TypeEtablissement> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomaine);
    }

    @Override
    public Page<TypeEtablissement> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toDomaine);
    }

    @Override
    public Page<TypeEtablissement> findByStatut(StatutReference statut, Pageable pageable) {
        return jpaRepository.findAll(pageable)
                .filter(e -> e.getStatut() == statut)
                .map(mapper::toDomaine);
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(TypeEtablissement typeEtablissement) {
        jpaRepository.save(mapper.toEntity(typeEtablissement));
    }

    @Override
    public void delete(TypeEtablissement typeEtablissement) {
        jpaRepository.delete(mapper.toEntity(typeEtablissement));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
