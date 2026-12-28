package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.api.SchoolClassView;
import ml.kalanblowso.academicstructure.api.SubjectScheduleView;
import ml.kalanblowso.academicstructure.api.ClassCapacityView;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.SchoolClassEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import ml.kalanblowso.academicstructure.application.port.output.SubjectRepository;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassQueryUseCase;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.mapper.SchoolClassMapper;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessNotFoundException;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessPort;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/school-classes")
public class AcademicStructureAdapter implements AcademicStructureFacade {

    private final SchoolClassQueryUseCase schoolClassQueryUseCase;
    private final EstablishmentAccessPort establishmentAccessPort;
    private final SubjectRepository subjectRepository;
    private final EntityManager entityManager;

    public AcademicStructureAdapter(SchoolClassQueryUseCase schoolClassQueryUseCase,
                                    EstablishmentAccessPort establishmentAccessPort,
                                    SubjectRepository subjectRepository,
                                    EntityManager entityManager) {
        this.schoolClassQueryUseCase = schoolClassQueryUseCase;
        this.establishmentAccessPort = establishmentAccessPort;
        this.subjectRepository = subjectRepository;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<SchoolClassView> findSchoolClass(@NonNull SchoolClassId id) {
        return schoolClassQueryUseCase.findSchoolClass(id).map(SchoolClassMapper.INSTANCE::toView);
    }

    @Override
    public Optional<SchoolClassView> findSchoolClassById(@NonNull UUID id) {
        return findSchoolClass(new SchoolClassId(id));
    }

    @Override
    public List<SchoolClassView> findClassesByEtablissement(@NonNull UUID etablissementId, @NonNull UUID schoolYearId) {
        List<ml.kalanblowso.academicstructure.domain.model.SchoolClass> classes =
                schoolClassQueryUseCase.findClassesByEtablissement(etablissementId, schoolYearId);
        return classes.stream().map(SchoolClassMapper.INSTANCE::toView).toList();
    }

    @Override
    public Optional<SubjectScheduleView> findSubjectScheduleInfo(@NonNull UUID subjectId) {
        return subjectRepository.findById(subjectId)
                .map(s -> new SubjectScheduleView(s.id(), s.etablissementId(), s.actif()));
    }

    @Override
    public boolean schoolClassExists(@NonNull UUID classId) {
        return entityManager.find(SchoolClassEntity.class, classId) != null;
    }

    @Override
    public Optional<ClassCapacityView> findClassCapacityForUpdate(@NonNull UUID classId) {
        SchoolClassEntity entity = entityManager.find(SchoolClassEntity.class, classId, LockModeType.PESSIMISTIC_WRITE);
        if (entity == null) return Optional.empty();
        return Optional.of(new ClassCapacityView(entity.getId(), entity.getCapacity()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<SchoolClassView>> listeClasses(
            @RequestParam String establishment,
            @RequestParam(name = "schoolYearId") UUID schoolYearId) {
        assertPerimeter(establishment);
        return ResponseEntity.ok(findClassesByEtablissement(UUID.fromString(establishment), schoolYearId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<SchoolClassView> getSchoolClass(@PathVariable @NonNull String id) {
        Optional<ml.kalanblowso.academicstructure.domain.model.SchoolClass> found = schoolClassQueryUseCase.findSchoolClass(new SchoolClassId(UUID.fromString(id)));
        if (found.isEmpty()) return ResponseEntity.notFound().build();
        assertPerimeter(found.get().etablissementId().toString());
        return ResponseEntity.ok(SchoolClassMapper.INSTANCE.toView(found.get()));
    }

    @ExceptionHandler(EstablishmentAccessNotFoundException.class)
    public ResponseEntity<ProblemDetail> handlePerimeterNotFound(EstablishmentAccessNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Ressource introuvable"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Accès refusé"));
    }

    @ExceptionHandler(ml.kalanblowso.academicstructure.api.EstablishmentAccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handlePerimeterDenied(ml.kalanblowso.academicstructure.api.EstablishmentAccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Accès refusé"));
    }

    private void assertPerimeter(String etablissementId) {
        establishmentAccessPort.assertCanAccess(currentAccountId(), etablissementId);
    }

    private UUID currentAccountId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new AccessDeniedException("Non authentifié");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails ud) {
            try { return UUID.fromString(ud.getUsername()); } catch (Exception e) { throw new AccessDeniedException("Sujet invalide"); }
        }
        try {
            java.lang.reflect.Method m = principal.getClass().getMethod("getId");
            Object id = m.invoke(principal);
            if (id instanceof UUID uuid) return uuid;
        } catch (Exception ignored) { }
        String raw = principal.toString();
        try { return UUID.fromString(raw); } catch (Exception e) { throw new AccessDeniedException("Sujet invalide"); }
    }
}
