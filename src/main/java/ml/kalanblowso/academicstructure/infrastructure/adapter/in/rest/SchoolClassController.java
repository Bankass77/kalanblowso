package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.command.CreateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassCommandUseCase;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassQueryUseCase;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/school-classes")
public class SchoolClassController {

    private final SchoolClassQueryUseCase schoolClassQueryUseCase;
    private final SchoolClassCommandUseCase schoolClassCommandUseCase;
    private final EstablishmentPerimeterApi establishmentPerimeterApi;

    public SchoolClassController(SchoolClassQueryUseCase schoolClassQueryUseCase,
                                 SchoolClassCommandUseCase schoolClassCommandUseCase,
                                 EstablishmentPerimeterApi establishmentPerimeterApi) {
        this.schoolClassQueryUseCase = schoolClassQueryUseCase;
        this.schoolClassCommandUseCase = schoolClassCommandUseCase;
        this.establishmentPerimeterApi = establishmentPerimeterApi;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam UUID establishmentId,
                                                          @RequestParam UUID schoolYearId) {
        assertPerimeter(establishmentId.toString());
        return ResponseEntity.ok(schoolClassQueryUseCase.findClassesByEtablissement(establishmentId, schoolYearId)
                .stream().<Map<String, Object>>map(c -> {
                    Map<String, Object> m = new java.util.HashMap<>();
                    m.put("id", c.id().getId().toString());
                    m.put("etablissementId", c.etablissementId().toString());
                    m.put("codeClasse", c.codeClasse());
                    m.put("niveauOrdre", c.niveauOrdre());
                    m.put("schoolYearId", c.schoolYearId().toString());
                    m.put("capacite", c.capacite());
                    m.put("actif", c.actif());
                    m.put("programLevelId", c.programLevelId() == null ? null : c.programLevelId().toString());
                    return m;
                }).toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        String etablissementId = (String) body.get("etablissementId");
        assertPerimeter(etablissementId);
        UUID id = schoolClassCommandUseCase.create(new CreateSchoolClassCmd(
                UUID.fromString(etablissementId),
                (String) body.get("codeClasse"),
                ((Number) body.get("niveauOrdre")).intValue(),
                UUID.fromString((String) body.get("schoolYearId")),
                ((Number) body.get("capacite")).intValue(),
                parseUuid(body.get("programLevelId"))
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id.toString()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        String etablissementId = (String) body.get("etablissementId");
        assertPerimeter(etablissementId);
        schoolClassCommandUseCase.update(new UpdateSchoolClassCmd(
                id,
                UUID.fromString(etablissementId),
                (String) body.get("codeClasse"),
                ((Number) body.get("niveauOrdre")).intValue(),
                Boolean.TRUE.equals(body.get("actif")),
                UUID.fromString((String) body.get("schoolYearId")),
                ((Number) body.get("capacite")).intValue(),
                parseUuid(body.get("programLevelId"))
        ));
        return ResponseEntity.noContent().build();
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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Données invalides (niveau ou contrainte)"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage()));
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

    private UUID parseUuid(Object value) {
        if (value == null) return null;
        String s = value.toString().trim();
        if (s.isEmpty()) return null;
        return UUID.fromString(s);
    }
}
