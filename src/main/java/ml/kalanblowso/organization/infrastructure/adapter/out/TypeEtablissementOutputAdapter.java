package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeEtablissementOutputPort;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeEtablissementJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.TypeEtablissementMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TypeEtablissementOutputAdapter implements TypeEtablissementOutputPort {

    private final TypeEtablissementJpaRepository jpaRepository;
    private final TypeEtablissementMapper mapper;

    public TypeEtablissementOutputAdapter(TypeEtablissementJpaRepository jpaRepository,
                                          TypeEtablissementMapper mapper) {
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
    public List<TypeEtablissement> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<TypeEtablissement> findByStatut(StatutReference statut) {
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
