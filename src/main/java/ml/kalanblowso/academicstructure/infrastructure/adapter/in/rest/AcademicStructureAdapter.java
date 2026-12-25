package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.api.SchoolClassView;
import ml.kalanblowso.academicstructure.application.port.output.SchoolClassRepository;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.mapper.SchoolClassMapper;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/school-classes", version = "1")
public class AcademicStructureAdapter implements AcademicStructureFacade {

    private final SchoolClassRepository schoolClassRepository;

    public AcademicStructureAdapter(SchoolClassRepository schoolClassRepository) {
        this.schoolClassRepository = schoolClassRepository;
    }

    @Override
    public Optional<SchoolClassView> findSchoolClass(@NonNull SchoolClassId id) {
        return schoolClassRepository.findById(id).map(SchoolClassMapper.INSTANCE::toView);
    }

    @Override
    public List<SchoolClassView> findClassesByEtablissement(@NonNull UUID etablissementId,@NonNull String anneeScolaire) {
        List<ml.kalanblowso.academicstructure.domain.model.SchoolClass> classes =
                schoolClassRepository.findByEtablissementId(etablissementId);
        classes = classes.stream()
                .filter(c -> c.anneeScolaire().equals(anneeScolaire))
                .toList();
        return classes.stream().map(SchoolClassMapper.INSTANCE::toView).toList();
    }

    @GetMapping
    public ResponseEntity<List<SchoolClassView>> listeClasses(
            @RequestParam String establishment,
            @RequestParam(required = false) String annee) {
        return ResponseEntity.ok(findClassesByEtablissement(UUID.fromString(establishment), annee));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolClassView> getSchoolClass(@PathVariable @NonNull String id) {
        return findSchoolClass(new SchoolClassId(UUID.fromString(id)))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
