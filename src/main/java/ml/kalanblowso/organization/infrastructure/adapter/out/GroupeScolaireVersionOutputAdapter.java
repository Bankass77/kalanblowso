package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.GroupeScolaireVersionOutputPort;
import ml.kalanblowso.organization.domain.model.GroupeScolaireVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.GroupeScolaireVersionEntity;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.GroupeScolaireVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class GroupeScolaireVersionOutputAdapter implements GroupeScolaireVersionOutputPort {

    private final GroupeScolaireVersionJpaRepository jpaRepository;

    public GroupeScolaireVersionOutputAdapter(GroupeScolaireVersionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<GroupeScolaireVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public List<GroupeScolaireVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(GroupeScolaireVersion groupeScolaireVersion) {
        jpaRepository.save(toEntity(groupeScolaireVersion));
    }

    private GroupeScolaireVersion toDomaine(GroupeScolaireVersionEntity entity) {
        return new GroupeScolaireVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                null,
                null
        );
    }

    private GroupeScolaireVersionEntity toEntity(GroupeScolaireVersion domaine) {
        GroupeScolaireVersionEntity entity = new GroupeScolaireVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        return entity;
    }
}
