package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.command.CreateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import ml.kalanblowso.academicstructure.application.port.output.SchoolClassConstraints;
import ml.kalanblowso.academicstructure.application.port.output.SchoolClassRepository;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassCommandUseCase;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class SchoolClassCommandInputPort implements SchoolClassCommandUseCase {

    private final SchoolClassRepository schoolClassRepository;
    private final ProgramLevelRepository programLevelRepository;
    private final ProgramRepository programRepository;
    private final SchoolClassConstraints schoolClassConstraints;

    public SchoolClassCommandInputPort(SchoolClassRepository schoolClassRepository,
                                       ProgramLevelRepository programLevelRepository,
                                       ProgramRepository programRepository,
                                       SchoolClassConstraints schoolClassConstraints) {
        this.schoolClassRepository = schoolClassRepository;
        this.programLevelRepository = programLevelRepository;
        this.programRepository = programRepository;
        this.schoolClassConstraints = schoolClassConstraints;
    }

    @Override
    public UUID create(CreateSchoolClassCmd cmd) {
        assertLevelBelongsToEstablishment(cmd.programLevelId(), cmd.etablissementId());
        assertSchoolYearBelongsToEstablishment(cmd.schoolYearId(), cmd.etablissementId());
        UUID id = UUID.randomUUID();
        SchoolClass schoolClass = new SchoolClass(
                new SchoolClassId(id),
                cmd.etablissementId(),
                cmd.codeClasse(),
                cmd.niveauOrdre(),
                true,
                cmd.schoolYearId(),
                cmd.capacite(),
                cmd.programLevelId()
        );
        schoolClassRepository.save(schoolClass);
        return id;
    }

    @Override
    public void update(UpdateSchoolClassCmd cmd) {
        SchoolClass existing = schoolClassRepository.findById(new SchoolClassId(cmd.id()))
                .orElseThrow(() -> new IllegalArgumentException("Classe introuvable : " + cmd.id()));
        assertLevelBelongsToEstablishment(cmd.programLevelId(), cmd.etablissementId());
        assertSchoolYearBelongsToEstablishment(cmd.schoolYearId(), cmd.etablissementId());
        long enrolled = schoolClassConstraints.countActiveEnrollments(cmd.id());
        if (cmd.capacite() < enrolled) {
            throw new IllegalArgumentException("La capacité (" + cmd.capacite() + ") est inférieure au nombre d'inscrits actifs (" + enrolled + ")");
        }
        SchoolClass updated = new SchoolClass(
                existing.id(),
                cmd.etablissementId(),
                cmd.codeClasse(),
                cmd.niveauOrdre(),
                cmd.actif(),
                cmd.schoolYearId(),
                cmd.capacite(),
                cmd.programLevelId()
        );
        schoolClassRepository.save(updated);
    }

    private void assertLevelBelongsToEstablishment(UUID programLevelId, UUID etablissementId) {
        if (programLevelId == null) return;
        ProgramLevel level = programLevelRepository.findById(programLevelId)
                .orElseThrow(() -> new IllegalArgumentException("Niveau introuvable : " + programLevelId));
        Program program = programRepository.findById(level.programId())
                .orElseThrow(() -> new IllegalArgumentException("Programme introuvable : " + level.programId().getId()));
        if (program.etablissementId() == null || !program.etablissementId().equalsIgnoreCase(etablissementId.toString())) {
            throw new IllegalArgumentException("Le niveau n'appartient pas à l'établissement de la classe");
        }
    }

    private void assertSchoolYearBelongsToEstablishment(UUID schoolYearId, UUID etablissementId) {
        if (schoolYearId == null) return;
        var yearEtab = schoolClassConstraints.findSchoolYearEtablissementId(schoolYearId);
        if (yearEtab.isEmpty()) {
            throw new IllegalArgumentException("Année scolaire introuvable : " + schoolYearId);
        }
        if (!yearEtab.get().toString().equalsIgnoreCase(etablissementId.toString())) {
            throw new IllegalArgumentException("L'année scolaire n'appartient pas à l'établissement de la classe");
        }
    }
}
