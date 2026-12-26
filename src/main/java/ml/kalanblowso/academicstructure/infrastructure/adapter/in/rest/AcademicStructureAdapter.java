package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.api.SchoolClassView;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassQueryUseCase;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.mapper.SchoolClassMapper;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/school-classes", version = "1")
public class AcademicStructureAdapter implements AcademicStructureFacade {

    private final SchoolClassQueryUseCase schoolClassQueryUseCase;

    public AcademicStructureAdapter(SchoolClassQueryUseCase schoolClassQueryUseCase) {
        this.schoolClassQueryUseCase = schoolClassQueryUseCase;
    }

    @Override
    public Optional<SchoolClassView> findSchoolClass(@NonNull SchoolClassId id) {
        return schoolClassQueryUseCase.findSchoolClass(id).map(SchoolClassMapper.INSTANCE::toView);
    }

    @Override
    public List<SchoolClassView> findClassesByEtablissement(@NonNull UUID etablissementId,@NonNull String anneeScolaire) {
        List<ml.kalanblowso.academicstructure.domain.model.SchoolClass> classes =
                schoolClassQueryUseCase.findClassesByEtablissement(etablissementId, anneeScolaire);
        return classes.stream().map(SchoolClassMapper.INSTANCE::toView).toList();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<SchoolClassView>> listeClasses(
            @RequestParam String establishment,
            @RequestParam(required = false) String annee) {
        return ResponseEntity.ok(findClassesByEtablissement(UUID.fromString(establishment), annee));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<SchoolClassView> getSchoolClass(@PathVariable @NonNull String id) {
        return findSchoolClass(new SchoolClassId(UUID.fromString(id)))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
