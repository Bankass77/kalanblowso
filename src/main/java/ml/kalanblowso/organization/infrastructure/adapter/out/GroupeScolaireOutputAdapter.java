package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.GroupeScolaireOutputPort;
import ml.kalanblowso.organization.domain.model.GroupeScolaire;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.GroupeScolaireJpaRepository;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.GroupeScolaireMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class GroupeScolaireOutputAdapter implements GroupeScolaireOutputPort {

    private final GroupeScolaireJpaRepository jpaRepository;
    private final GroupeScolaireMapper mapper;

    public GroupeScolaireOutputAdapter(GroupeScolaireJpaRepository jpaRepository, GroupeScolaireMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<GroupeScolaire> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<GroupeScolaire> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomaine);
    }

    @Override
    public List<GroupeScolaire> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupeScolaire> findByStatut(StatutGroupeScolaire statut) {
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
    public void save(GroupeScolaire groupeScolaire) {
        jpaRepository.save(mapper.toEntity(groupeScolaire));
    }

    @Override
    public void delete(GroupeScolaire groupeScolaire) {
        jpaRepository.delete(mapper.toEntity(groupeScolaire));
    }

    @Override
    public void deleteById(Id id) {
        jpaRepository.deleteById(id.getId());
    }
}
