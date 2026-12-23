package ml.kalanblowso.studentregistry.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd;
import ml.kalanblowso.studentregistry.application.usecases.StudentRegistryUseCase;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(value = "/api/{version}/learners", version = "1")
public class StudentRegistryAdapter {

    private final StudentRegistryUseCase useCase;

    public StudentRegistryAdapter(StudentRegistryUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<LearnerId> creerLearner(@RequestBody @Valid CreateLearnerCmd cmd) {
        LearnerId id = useCase.creerLearner(cmd);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path("/{id}").buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }
}
