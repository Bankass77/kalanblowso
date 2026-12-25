package ml.kalanblowso.educationreference.application.port.input;

import ml.kalanblowso.educationreference.api.StudyLevelView;
import ml.kalanblowso.educationreference.application.port.output.StudyLevelRepository;
import ml.kalanblowso.educationreference.domain.model.StudyLevel;
import ml.kalanblowso.educationreference.application.usecases.EducationReferenceUseCase;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EducationReferenceInputPort implements EducationReferenceUseCase {

    private final StudyLevelRepository repository;

    public EducationReferenceInputPort(StudyLevelRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudyLevelView findStudyLevel(ReferenceId id) {
        StudyLevel existant = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Niveau d'etude introuvable : " + id));
        return new StudyLevelView(
                existant.id().getId(), existant.libelle(), existant.ordre(), existant.actif()
        );
    }
}
