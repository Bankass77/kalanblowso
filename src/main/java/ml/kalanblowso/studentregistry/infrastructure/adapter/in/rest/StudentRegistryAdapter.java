package ml.kalanblowso.studentregistry.infrastructure.adapter.in.rest;

import ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd;
import ml.kalanblowso.studentregistry.application.usecases.StudentRegistryUseCase;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/learners")
public class StudentRegistryAdapter {

    private final StudentRegistryUseCase useCase;

    public StudentRegistryAdapter(StudentRegistryUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<LearnerId> creerLearner(@RequestBody CreateLearnerCmd cmd) {
        LearnerId id = useCase.creerLearner(cmd);
        return ResponseEntity.created(URI.create("/api/learners/" + id)).body(id);
    }
}
