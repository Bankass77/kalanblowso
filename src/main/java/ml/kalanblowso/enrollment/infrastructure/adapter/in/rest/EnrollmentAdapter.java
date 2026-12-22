package ml.kalanblowso.enrollment.infrastructure.adapter.in.rest;

import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.enrollment.api.EnrollmentView;
import ml.kalanblowso.enrollment.application.command.CreateEnrollmentCmd;
import ml.kalanblowso.enrollment.application.port.input.InscriptionInputPort;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.usecases.TransferStudentUseCase;
import ml.kalanblowso.enrollment.application.usecases.ValidateEnrollmentUseCase;
import ml.kalanblowso.enrollment.domain.model.DuplicateActiveEnrollmentException;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import ml.kalanblowso.enrollment.infrastructure.adapter.out.mapper.EnrollmentMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentAdapter implements EnrollmentFacade {

    private final InscriptionInputPort inscriptionUseCase;
    private final ValidateEnrollmentUseCase validateUseCase;
    private final TransferStudentUseCase transferUseCase;
    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentAdapter(InscriptionInputPort inscriptionUseCase,
                             ValidateEnrollmentUseCase validateUseCase,
                             TransferStudentUseCase transferUseCase,
                             EnrollmentRepository enrollmentRepository) {
        this.inscriptionUseCase = inscriptionUseCase;
        this.validateUseCase = validateUseCase;
        this.transferUseCase = transferUseCase;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public Optional<EnrollmentView> findValidatedEnrollment(EnrollmentId id) {
        return enrollmentRepository.findById(id).map(EnrollmentMapper.INSTANCE::toView);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentView> getValidatedEnrollment(@PathVariable String id) {
        return findValidatedEnrollment(new EnrollmentId(UUID.fromString(id)))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Void> inscrire(@RequestBody CreateEnrollmentCmd cmd) {
        try {
            EnrollmentId id = inscriptionUseCase.inscrire(cmd);
            return ResponseEntity.created(URI.create("/api/enrollments/" + id)).build();
        } catch (DuplicateActiveEnrollmentException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.CONFLICT).build();
        }
    }
}
