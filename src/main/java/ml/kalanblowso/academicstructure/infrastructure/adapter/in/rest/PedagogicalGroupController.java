package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.usecases.PedagogicalGroupUseCase;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/pedagogical-groups")
public class PedagogicalGroupController {

    private final PedagogicalGroupUseCase useCase;

    public PedagogicalGroupController(PedagogicalGroupUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, String> body) {
        UUID classId = UUID.fromString(body.get("schoolClassId"));
        String code = body.get("code");
        String libelle = body.get("libelle");
        var id = useCase.createGroup(new SchoolClassId(classId), code, libelle);
        return ResponseEntity.ok(Map.of("id", id.getId().toString()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam UUID schoolClassId) {
        return ResponseEntity.ok(useCase.listByClass(new SchoolClassId(schoolClassId)).stream()
                .map(g -> Map.<String, Object>of(
                        "id", g.id().getId().toString(),
                        "schoolClassId", g.schoolClassId().getId().toString(),
                        "code", g.code(),
                        "libelle", g.libelle(),
                        "actif", g.actif()
                )).toList());
    }

    @PostMapping("/{groupId}/members")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> assign(@PathVariable UUID groupId, @RequestBody Map<String, String> body) {
        UUID learnerId = UUID.fromString(body.get("learnerId"));
        UUID id = useCase.assignLearner(new PedagogicalGroupId(groupId), learnerId);
        return ResponseEntity.ok(Map.of("membershipId", id.toString()));
    }

    @GetMapping("/{groupId}/members")
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> members(@PathVariable UUID groupId) {
        return ResponseEntity.ok(useCase.listMembers(new PedagogicalGroupId(groupId)).stream()
                .map(m -> Map.<String, Object>of(
                        "id", m.id().toString(),
                        "groupId", m.groupId().getId().toString(),
                        "learnerId", m.learnerId().toString(),
                        "actif", m.actif()
                )).toList());
    }
}
