package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.command.CreateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassCommandUseCase;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassQueryUseCase;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessPort;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessNotFoundException;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessDeniedException;
import ml.kalanblowso.academicstructure.api.CurrentAccountIdResolver;


import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/school-classes")
public class SchoolClassController {

    private final SchoolClassQueryUseCase schoolClassQueryUseCase;
    private final SchoolClassCommandUseCase schoolClassCommandUseCase;
    private final EstablishmentAccessPort establishmentAccessPort;
    private final CurrentAccountIdResolver accountIdResolver;
    private final JdbcTemplate jdbcTemplate;

    public SchoolClassController(SchoolClassQueryUseCase schoolClassQueryUseCase,
                                 SchoolClassCommandUseCase schoolClassCommandUseCase,
                                 EstablishmentAccessPort establishmentAccessPort,
                                 CurrentAccountIdResolver accountIdResolver,
                                 JdbcTemplate jdbcTemplate) {
        this.schoolClassQueryUseCase = schoolClassQueryUseCase;
        this.schoolClassCommandUseCase = schoolClassCommandUseCase;
        this.establishmentAccessPort = establishmentAccessPort;
        this.accountIdResolver = accountIdResolver;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam String establishmentId,
                                                          @RequestParam UUID schoolYearId) {
        UUID etabUuid = resolveEstablishmentUuid(establishmentId);
        assertPerimeter(etabUuid.toString());
        return ResponseEntity.ok(schoolClassQueryUseCase.findClassesByEtablissement(etabUuid, schoolYearId)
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

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> listAll() {
        return ResponseEntity.ok(schoolClassQueryUseCase.findAll().stream()
                .<Map<String, Object>>map(c -> {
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
        establishmentAccessPort.assertCanAccess(accountIdResolver.currentAccountId(), etablissementId);
    }

    private UUID parseUuid(Object value) {
        if (value == null) return null;
        String s = value.toString().trim();
        if (s.isEmpty()) return null;
        return UUID.fromString(s);
    }

    // Résolution serveur (code public -> UUID interne). L'UUID n'est jamais exposé par le BFF.
    private UUID resolveEstablishmentUuid(String ref) {
        if (ref == null || ref.isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "etablissementId requis");
        }
        try {
            return UUID.fromString(ref);
        } catch (IllegalArgumentException ignored) {
            // not a UUID -> resolve by code
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select id from etablissement where lower(code) = lower(?) limit 1", ref);
        if (rows.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Établissement introuvable");
        }
        Object id = rows.get(0).get("id");
        if (id instanceof UUID u) return u;
        return UUID.fromString(String.valueOf(id));
    }
}
