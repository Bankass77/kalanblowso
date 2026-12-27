package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.api.SchoolClassView;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassQueryUseCase;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.mapper.SchoolClassMapper;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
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
    private final EstablishmentPerimeterApi establishmentPerimeterApi;

    public AcademicStructureAdapter(SchoolClassQueryUseCase schoolClassQueryUseCase,
                                    EstablishmentPerimeterApi establishmentPerimeterApi) {
        this.schoolClassQueryUseCase = schoolClassQueryUseCase;
        this.establishmentPerimeterApi = establishmentPerimeterApi;
    }

    @Override
    public Optional<SchoolClassView> findSchoolClass(@NonNull SchoolClassId id) {
        return schoolClassQueryUseCase.findSchoolClass(id).map(SchoolClassMapper.INSTANCE::toView);
    }

    @Override
    public List<SchoolClassView> findClassesByEtablissement(@NonNull UUID etablissementId, @NonNull UUID schoolYearId) {
        List<ml.kalanblowso.academicstructure.domain.model.SchoolClass> classes =
                schoolClassQueryUseCase.findClassesByEtablissement(etablissementId, schoolYearId);
        return classes.stream().map(SchoolClassMapper.INSTANCE::toView).toList();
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

    @ExceptionHandler(EstablishmentPerimeterNotFoundException.class)
    public ResponseEntity<ProblemDetail> handlePerimeterNotFound(EstablishmentPerimeterNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Ressource introuvable"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Accès refusé"));
    }

    private void assertPerimeter(String etablissementId) {
        UUID accountId = currentAccountId();
        establishmentPerimeterApi.assertCanAccess(accountId, etablissementId);
    }

    private UUID currentAccountId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new AccessDeniedException("Non authentifié");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof AccountId aid) {
            return aid.getId();
        }
        String raw = principal instanceof UserDetails ud ? ud.getUsername() : principal.toString();
        try {
            return UUID.fromString(raw);
        } catch (Exception e) {
            throw new AccessDeniedException("Sujet invalide");
        }
    }
}
