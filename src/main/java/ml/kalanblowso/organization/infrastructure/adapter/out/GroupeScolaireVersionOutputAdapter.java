package ml.kalanblowso.organization.infrastructure.adapter.out;

import ml.kalanblowso.organization.application.port.output.GroupeScolaireVersionOutputPort;
import ml.kalanblowso.organization.domain.model.GroupeScolaireVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.GroupeScolaireVersionMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.GroupeScolaireVersionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class GroupeScolaireVersionOutputAdapter implements GroupeScolaireVersionOutputPort {

    private final GroupeScolaireVersionJpaRepository jpaRepository;
    private final GroupeScolaireVersionMapper mapper;

    public GroupeScolaireVersionOutputAdapter(GroupeScolaireVersionJpaRepository jpaRepository,
                                              GroupeScolaireVersionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<GroupeScolaireVersion> findById(Id id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public List<GroupeScolaireVersion> findByAggregateId(Id aggregateId) {
        return jpaRepository.findByAggregateId(aggregateId.getId()).stream()
                .map(mapper::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Id id) {
        return jpaRepository.existsById(id.getId());
    }

    @Override
    public void save(GroupeScolaireVersion groupeScolaireVersion) {
        jpaRepository.save(mapper.toEntity(groupeScolaireVersion));
    }
}
