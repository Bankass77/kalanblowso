package ml.kalanblowso.educationreference.infrastructure.adapter.out;

import ml.kalanblowso.educationreference.application.port.output.StudyLevelRepository;
import ml.kalanblowso.educationreference.domain.model.StudyLevel;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity.StudyLevelEntity;
import ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.repository.StudyLevelJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StudyLevelRepositoryAdapter implements StudyLevelRepository {

    private final StudyLevelJpaRepository jpaRepository;

    public StudyLevelRepositoryAdapter(StudyLevelJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<StudyLevel> findById(ReferenceId id) {
        return jpaRepository.findById(id.getId()).map(StudyLevelEntity::toDomaine);
    }

    @Override
    public void save(StudyLevel studyLevel) {
        jpaRepository.save(new StudyLevelEntity(
                studyLevel.id().getId(), studyLevel.cycleId().getId(),
                studyLevel.libelle(), studyLevel.ordre(), studyLevel.actif()
        ));
    }
}
