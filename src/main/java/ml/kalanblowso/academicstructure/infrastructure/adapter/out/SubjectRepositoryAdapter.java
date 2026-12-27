package ml.kalanblowso.academicstructure.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.application.port.output.SubjectRepository;
import ml.kalanblowso.academicstructure.domain.model.Subject;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.SubjectEntity;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository.SubjectJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SubjectRepositoryAdapter implements SubjectRepository {

    private final SubjectJpaRepository jpaRepository;

    public SubjectRepositoryAdapter(SubjectJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Subject> findById(UUID id) {
        return jpaRepository.findById(id).map(SubjectEntity::toDomaine);
    }

    @Override
    public List<Subject> findByEtablissementId(UUID etablissementId) {
        return jpaRepository.findByEtablissementId(etablissementId).stream()
                .map(SubjectEntity::toDomaine)
                .toList();
    }

    @Override
    public Optional<Subject> findByEtablissementAndCode(UUID etablissementId, String code) {
        return jpaRepository.findByEtablissementIdAndCode(etablissementId, code).map(SubjectEntity::toDomaine);
    }

    @Override
    public void save(Subject subject) {
        jpaRepository.save(SubjectEntity.fromDomaine(subject));
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
