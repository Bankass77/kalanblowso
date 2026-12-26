package ml.kalanblowso.enrollment.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.enrollment.api.EnrollmentView;
import ml.kalanblowso.enrollment.application.command.CreateEnrollmentCmd;
import ml.kalanblowso.enrollment.application.port.input.EnrollmentQueryUseCase;
import ml.kalanblowso.enrollment.application.port.input.InscriptionInputPort;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.usecases.TransferStudentUseCase;
import ml.kalanblowso.enrollment.application.usecases.ValidateEnrollmentUseCase;
import ml.kalanblowso.enrollment.domain.model.DuplicateActiveEnrollmentException;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import ml.kalanblowso.enrollment.infrastructure.adapter.out.mapper.EnrollmentMapper;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/enrollments", version = "1")
public class EnrollmentAdapter implements EnrollmentFacade {

    private final InscriptionInputPort inscriptionUseCase;
    private final ValidateEnrollmentUseCase validateUseCase;
    private final TransferStudentUseCase transferUseCase;
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentQueryUseCase enrollmentQueryUseCase;

    public EnrollmentAdapter(InscriptionInputPort inscriptionUseCase,
                             ValidateEnrollmentUseCase validateUseCase,
                             TransferStudentUseCase transferUseCase,
                             EnrollmentRepository enrollmentRepository,
                             EnrollmentQueryUseCase enrollmentQueryUseCase) {
        this.inscriptionUseCase = inscriptionUseCase;
        this.validateUseCase = validateUseCase;
        this.transferUseCase = transferUseCase;
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentQueryUseCase = enrollmentQueryUseCase;
    }

    @Override
    public Optional<EnrollmentView> findValidatedEnrollment(EnrollmentId id) {
        return enrollmentRepository.findById(id).map(EnrollmentMapper.INSTANCE::toView);
    }

    @Override
    public Optional<UUID> findCurrentClassIdForLearner(UUID learnerId) {
        return enrollmentQueryUseCase.findCurrentClassIdForLearner(learnerId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentView> getValidatedEnrollment(@PathVariable @NonNull String id) {
        return findValidatedEnrollment(new EnrollmentId(UUID.fromString(id)))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> inscrire(@RequestBody @Valid CreateEnrollmentCmd cmd) {
        try {
            EnrollmentId id = inscriptionUseCase.inscrire(cmd);
            URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path("/{id}").buildAndExpand(id.getId().toString()).toUri();
            return ResponseEntity.created(location).build();
        } catch (DuplicateActiveEnrollmentException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.CONFLICT).build();
        }
    }
}
