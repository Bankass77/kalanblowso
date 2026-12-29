package ml.kalanblowso.schoolyear.infrastructure.adapter.in.rest;

import ml.kalanblowso.schoolyear.api.SchoolYearFacade;
import ml.kalanblowso.schoolyear.api.SchoolYearView;
import ml.kalanblowso.schoolyear.application.command.CloseSchoolYearCmd;
import ml.kalanblowso.schoolyear.application.port.output.SchoolYearRepository;
import ml.kalanblowso.schoolyear.application.usecases.CloseSchoolYearUseCase;
import ml.kalanblowso.schoolyear.application.usecases.OpenSchoolYearUseCase;
import ml.kalanblowso.schoolyear.application.command.OpenSchoolYearCmd;
import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;
import ml.kalanblowso.schoolyear.infrastructure.adapter.out.mapper.SchoolYearMapper;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/school-years")
public class SchoolYearAdapter implements SchoolYearFacade {

    private final OpenSchoolYearUseCase openUseCase;
    private final CloseSchoolYearUseCase closeUseCase;
    private final SchoolYearRepository schoolYearRepository;

    public SchoolYearAdapter(OpenSchoolYearUseCase openUseCase,
                             CloseSchoolYearUseCase closeUseCase,
                             SchoolYearRepository schoolYearRepository) {
        this.openUseCase = openUseCase;
        this.closeUseCase = closeUseCase;
        this.schoolYearRepository = schoolYearRepository;
    }

    @Override
    public Optional<SchoolYearView> findSchoolYear(SchoolYearId id) {
        return schoolYearRepository.findById(id).map(SchoolYearMapper.INSTANCE::toView);
    }

    @Override
    public List<SchoolYearView> listAllSchoolYears() {
        return schoolYearRepository.findAll().stream()
                .map(SchoolYearMapper.INSTANCE::toView)
                .toList();
    }

    @Override
    public List<SchoolYearView> listSchoolYearsByEtablissement(UUID etablissementId) {
        return schoolYearRepository.findByEtablissementId(etablissementId).stream()
                .map(SchoolYearMapper.INSTANCE::toView)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolYearView> getSchoolYear(@PathVariable @NonNull String id) {
        return findSchoolYear(new SchoolYearId(UUID.fromString(id)))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/open")
    public ResponseEntity<Void> open(@PathVariable @NonNull String id) {
        openUseCase.ouvrir(new OpenSchoolYearCmd(new SchoolYearId(UUID.fromString(id))));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<Void> close(@PathVariable @NonNull String id) {
        closeUseCase.fermer(new CloseSchoolYearCmd(new SchoolYearId(UUID.fromString(id)), "cloture via API"));
        return ResponseEntity.ok().build();
    }
}
