package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.command.CreateSubjectCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSubjectCmd;
import ml.kalanblowso.academicstructure.application.usecases.ConfigureProgramUseCase;
import ml.kalanblowso.academicstructure.domain.model.Subject;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final ConfigureProgramUseCase configureProgramUseCase;
    private final EstablishmentPerimeterApi establishmentPerimeterApi;

    public SubjectController(ConfigureProgramUseCase configureProgramUseCase,
                             EstablishmentPerimeterApi establishmentPerimeterApi) {
        this.configureProgramUseCase = configureProgramUseCase;
        this.establishmentPerimeterApi = establishmentPerimeterApi;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam String etablissementId) {
        assertPerimeter(etablissementId);
        List<Subject> matieres = configureProgramUseCase.listerMatieres(etablissementId);
        List<Map<String, Object>> body = matieres.stream()
                .map(s -> Map.<String, Object>of(
                        "id", s.id().toString(),
                        "code", s.code(),
                        "libelle", s.libelle(),
                        "obligatoire", s.obligatoire(),
                        "actif", s.actif(),
                        "etablissementId", s.etablissementId().toString(),
                        "coefficient", s.coefficient()
                ))
                .toList();
        return ResponseEntity.ok(body);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        String etablissementId = (String) body.get("etablissementId");
        assertPerimeter(etablissementId);
        UUID id = configureProgramUseCase.creerMatiere(new CreateSubjectCmd(
                UUID.fromString(etablissementId),
                (String) body.get("code"),
                (String) body.get("libelle"),
                Boolean.TRUE.equals(body.get("obligatoire")),
                Boolean.TRUE.equals(body.get("actif"))
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id.toString()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        String etablissementId = (String) body.get("etablissementId");
        if (etablissementId != null) {
            assertPerimeter(etablissementId);
        }
        configureProgramUseCase.modifierMatiere(new UpdateSubjectCmd(
                id,
                (String) body.get("code"),
                (String) body.get("libelle"),
                Boolean.TRUE.equals(body.get("obligatoire")),
                Boolean.TRUE.equals(body.get("actif"))
        ));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        try {
            configureProgramUseCase.supprimerMatiere(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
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

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Conflit de donnees (code en double ou contrainte)"));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ProblemDetail> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage()));
    }

    private void assertPerimeter(String etablissementId) {
        UUID accountId = currentAccountId();
        establishmentPerimeterApi.assertCanAccess(accountId, etablissementId);
    }

    private UUID currentAccountId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new AccessDeniedException("Non authentifie");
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

    private LinkedHashMap<String, Object> toMap(Subject s) {
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.id().toString());
        m.put("code", s.code());
        m.put("libelle", s.libelle());
        m.put("obligatoire", s.obligatoire());
        m.put("actif", s.actif());
        m.put("etablissementId", s.etablissementId().toString());
        m.put("coefficient", s.coefficient());
        return m;
    }
}
