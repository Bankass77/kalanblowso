package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueOutputPort;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.TypeUniteGeographiqueJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.TypeUniteGeographiqueMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TypeUniteGeographiqueOutputAdapter implements TypeUniteGeographiqueOutputPort {

    private final TypeUniteGeographiqueJpaRepository jpaRepository;
    private final TypeUniteGeographiqueMapper mapper;

    public TypeUniteGeographiqueOutputAdapter(TypeUniteGeographiqueJpaRepository jpaRepository,
                                              TypeUniteGeographiqueMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<TypeUniteGeographique> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<TypeUniteGeographique> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomaine);
    }

    @Override
    public List<TypeUniteGeographique> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<TypeUniteGeographique> findByStatut(StatutReference statut) {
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
    public void save(TypeUniteGeographique typeUniteGeographique) {
        jpaRepository.save(mapper.toEntity(typeUniteGeographique));
    }

    @Override
    public void delete(TypeUniteGeographique typeUniteGeographique) {
        jpaRepository.delete(mapper.toEntity(typeUniteGeographique));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
