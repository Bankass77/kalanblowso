package ml.kalanblowso.academicstructure.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelSubjectRepository;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevelSubject;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.ProgramLevelSubjectEntity;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository.ProgramLevelSubjectJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProgramLevelSubjectRepositoryAdapter implements ProgramLevelSubjectRepository {

    private final ProgramLevelSubjectJpaRepository jpaRepository;

    public ProgramLevelSubjectRepositoryAdapter(ProgramLevelSubjectJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<ProgramLevelSubject> findById(UUID id) {
        return jpaRepository.findById(id).map(ProgramLevelSubjectEntity::toDomaine);
    }

    @Override
    public List<ProgramLevelSubject> findByProgramLevelId(UUID programLevelId) {
        return jpaRepository.findByProgramLevelId(programLevelId).stream()
                .map(ProgramLevelSubjectEntity::toDomaine)
                .toList();
    }

    @Override
    public Optional<ProgramLevelSubject> findByProgramLevelAndSubject(UUID programLevelId, UUID subjectId) {
        return jpaRepository.findByProgramLevelIdAndSubjectId(programLevelId, subjectId).map(ProgramLevelSubjectEntity::toDomaine);
    }

    @Override
    public void save(ProgramLevelSubject programLevelSubject) {
        jpaRepository.save(ProgramLevelSubjectEntity.fromDomaine(programLevelSubject));
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteByProgramLevelId(UUID programLevelId) {
        jpaRepository.deleteByProgramLevelId(programLevelId);
    }

    @Override
    public void deleteBySubjectId(UUID subjectId) {
        // Nettoyage des liaisons quand une matiere est supprimee
        jpaRepository.findAll().stream()
                .filter(e -> e.getSubjectId().equals(subjectId))
                .map(ProgramLevelSubjectEntity::getId)
                .forEach(jpaRepository::deleteById);
    }

    @Override
    public boolean existsByProgramLevelAndSubject(UUID programLevelId, UUID subjectId) {
        return jpaRepository.existsByProgramLevelIdAndSubjectId(programLevelId, subjectId);
    }

    @Override
    public boolean existsBySubjectId(UUID subjectId) {
        return jpaRepository.existsBySubjectId(subjectId);
    }
}
