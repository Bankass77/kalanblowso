package ml.kalanblowso.academicstructure.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.application.port.output.PedagogicalGroupRepository;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroup;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.PedagogicalGroupEntity;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository.PedagogicalGroupJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PedagogicalGroupRepositoryAdapter implements PedagogicalGroupRepository {

    private final PedagogicalGroupJpaRepository jpaRepository;

    public PedagogicalGroupRepositoryAdapter(PedagogicalGroupJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<PedagogicalGroup> findById(PedagogicalGroupId id) {
        return jpaRepository.findById(id.getId()).map(PedagogicalGroupEntity::toDomaine);
    }

    @Override
    public List<PedagogicalGroup> findBySchoolClassId(SchoolClassId schoolClassId) {
        return jpaRepository.findBySchoolClassId(schoolClassId.getId()).stream().map(PedagogicalGroupEntity::toDomaine).toList();
    }

    @Override
    public void save(PedagogicalGroup group) {
        jpaRepository.save(new PedagogicalGroupEntity(group.id().getId(), group.schoolClassId().getId(), group.code(), group.libelle(), group.actif()));
    }
}
