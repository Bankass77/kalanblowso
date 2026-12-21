package ml.kalanblowso.educationreference.infrastructure.adapter.in.rest;

import ml.kalanblowso.educationreference.application.usecases.EducationReferenceUseCase;
import ml.kalanblowso.educationreference.api.StudyLevelView;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/study-levels")
public class EducationReferenceAdapter {

    private final EducationReferenceUseCase useCase;

    public EducationReferenceAdapter(EducationReferenceUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudyLevelView> getStudyLevel(@PathVariable ReferenceId id) {
        StudyLevelView view = useCase.findStudyLevel(id);
        return ResponseEntity.ok(view);
    }
}
