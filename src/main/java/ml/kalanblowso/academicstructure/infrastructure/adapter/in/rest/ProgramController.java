package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.usecases.ConfigureProgramUseCase;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevelSubject;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessPort;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessNotFoundException;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessDeniedException;


import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/programs")
public class ProgramController {

    private final ConfigureProgramUseCase configureProgramUseCase;
    private final EstablishmentAccessPort establishmentAccessPort;

    public ProgramController(ConfigureProgramUseCase configureProgramUseCase,
                             EstablishmentAccessPort establishmentAccessPort) {
        this.configureProgramUseCase = configureProgramUseCase;
        this.establishmentAccessPort = establishmentAccessPort;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam String etablissementId) {
        assertPerimeter(etablissementId);
        var list = configureProgramUseCase.listerProgrammes(etablissementId).stream()
                .map(p -> Map.<String, Object>of(
                        "id", p.id().getId().toString(),
                        "code", p.code(),
                        "nom", p.nom(),
                        "etablissementId", p.etablissementId(),
                        "actif", p.actif()
                )).toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        String etablissementId = (String) body.get("etablissementId");
        assertPerimeter(etablissementId);
        var id = configureProgramUseCase.creerProgramme(new CreateProgramCmd(
                etablissementId,
                (String) body.get("code"),
                (String) body.get("nom")
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id.getId().toString()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        Program existing = configureProgramUseCase.getProgramme(id);
        assertPerimeter(existing.etablissementId());
        String targetEtab = (String) body.get("etablissementId");
        if (targetEtab != null) {
            assertPerimeter(targetEtab);
        }
        configureProgramUseCase.modifierProgramme(new UpdateProgramCmd(
                id,
                (String) body.get("code"),
                (String) body.get("nom"),
                targetEtab,
                Boolean.TRUE.equals(body.get("actif"))
        ));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        Program existing = configureProgramUseCase.getProgramme(id);
        assertPerimeter(existing.etablissementId());
        try {
            configureProgramUseCase.supprimerProgramme(id);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping("/{programId}/levels")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> listLevels(@PathVariable UUID programId) {
        Program program = configureProgramUseCase.getProgramme(programId);
        assertPerimeter(program.etablissementId());
        var list = configureProgramUseCase.listerNiveaux(programId).stream()
                .map(l -> Map.<String, Object>of(
                        "id", l.id().toString(),
                        "programId", l.programId().getId().toString(),
                        "libelle", l.libelle(),
                        "ordre", l.ordre(),
                        "actif", l.actif()
                )).toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/{programId}/levels")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createLevel(@PathVariable UUID programId, @RequestBody Map<String, Object> body) {
        Program program = configureProgramUseCase.getProgramme(programId);
        assertPerimeter(program.etablissementId());
        var level = configureProgramUseCase.ajouterNiveau(new CreateProgramLevelCmd(
                programId,
                (String) body.get("libelle"),
                ((Number) body.get("ordre")).intValue()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", level.id().toString()));
    }

    @PutMapping("/{programId}/levels/{levelId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateLevel(@PathVariable UUID programId, @PathVariable UUID levelId, @RequestBody Map<String, Object> body) {
        Program program = configureProgramUseCase.getProgramme(programId);
        assertPerimeter(program.etablissementId());
        configureProgramUseCase.modifierNiveau(new UpdateProgramLevelCmd(
                levelId,
                programId,
                (String) body.get("libelle"),
                ((Number) body.get("ordre")).intValue(),
                Boolean.TRUE.equals(body.get("actif"))
        ));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{programId}/levels/{levelId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLevel(@PathVariable UUID programId, @PathVariable UUID levelId) {
        Program program = configureProgramUseCase.getProgramme(programId);
        assertPerimeter(program.etablissementId());
        try {
            configureProgramUseCase.supprimerNiveau(programId, levelId);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping("/{programId}/levels/{levelId}/coefficients")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> listCoefficients(@PathVariable UUID programId, @PathVariable UUID levelId) {
        Program program = configureProgramUseCase.getProgramme(programId);
        assertPerimeter(program.etablissementId());
        var list = configureProgramUseCase.listerCoefficients(levelId).stream()
                .map(c -> Map.<String, Object>of(
                        "id", c.id().toString(),
                        "programLevelId", c.programLevelId().toString(),
                        "subjectId", c.subjectId().toString(),
                        "coefficient", c.coefficient()
                )).toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/{programId}/levels/{levelId}/coefficients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createCoefficient(@PathVariable UUID programId, @PathVariable UUID levelId, @RequestBody Map<String, Object> body) {
        Program program = configureProgramUseCase.getProgramme(programId);
        assertPerimeter(program.etablissementId());
        UUID subjectId = UUID.fromString((String) body.get("matiereId"));
        // Ressource d'un autre etablissement : 404
        var matiere = configureProgramUseCase.listerMatieres(program.etablissementId()).stream()
                .filter(s -> s.id().equals(subjectId))
                .findFirst();
        if (matiere.isEmpty()) {
            throw new ml.kalanblowso.academicstructure.api.EstablishmentAccessNotFoundException("Matiere introuvable dans cet etablissement");
        }
        configureProgramUseCase.configurerCoefficient(new ConfigureCoefficientCmd(
                programId,
                levelId,
                subjectId,
                new BigDecimal((String) body.get("coefficient"))
        ));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{programId}/levels/{levelId}/coefficients/{subjectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCoefficient(@PathVariable UUID programId, @PathVariable UUID levelId, @PathVariable UUID subjectId) {
        Program program = configureProgramUseCase.getProgramme(programId);
        assertPerimeter(program.etablissementId());
        configureProgramUseCase.supprimerCoefficient(levelId, subjectId);
        return ResponseEntity.noContent().build();
    }


    @ExceptionHandler(EstablishmentAccessNotFoundException.class)
    public ResponseEntity<ProblemDetail> handlePerimeterNotFound(EstablishmentAccessNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Ressource introuvable"));
    }

    @ExceptionHandler(EstablishmentAccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handlePerimeterDenied(EstablishmentAccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Accès refusé"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Accès refusé"));
    }

    private void assertPerimeter(String etablissementId) {
        UUID accountId = currentAccountId();
        establishmentAccessPort.assertCanAccess(accountId, etablissementId);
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
