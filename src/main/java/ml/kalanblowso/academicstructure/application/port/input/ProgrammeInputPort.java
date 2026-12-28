package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.command.CreateSubjectCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSubjectCmd;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelSubjectRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import ml.kalanblowso.academicstructure.application.port.output.SubjectRepository;
import ml.kalanblowso.academicstructure.api.SubjectTimetableUsagePort;
import ml.kalanblowso.academicstructure.application.usecases.ConfigureProgramUseCase;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevelSubject;
import ml.kalanblowso.academicstructure.domain.model.Subject;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProgrammeInputPort implements ConfigureProgramUseCase {

    private final ProgramRepository programRepository;
    private final ProgramLevelRepository programLevelRepository;
    private final ProgramLevelSubjectRepository programLevelSubjectRepository;
    private final SubjectRepository subjectRepository;
    private final SubjectTimetableUsagePort subjectTimetableUsagePort;

    public ProgrammeInputPort(ProgramRepository programRepository,
                              ProgramLevelRepository programLevelRepository,
                              ProgramLevelSubjectRepository programLevelSubjectRepository,
                              SubjectRepository subjectRepository,
                              SubjectTimetableUsagePort subjectTimetableUsagePort) {
        this.programRepository = programRepository;
        this.programLevelRepository = programLevelRepository;
        this.programLevelSubjectRepository = programLevelSubjectRepository;
        this.subjectRepository = subjectRepository;
        this.subjectTimetableUsagePort = subjectTimetableUsagePort;
    }

    /* ---------- Programmes ---------- */

    @Override
    public ProgramId creerProgramme(CreateProgramCmd cmd) {
        Program program = new Program(
                new ProgramId(UUID.randomUUID()),
                cmd.code(),
                cmd.nom(),
                cmd.etablissementId(),
                true
        );
        programRepository.save(program);
        return program.id();
    }

    @Override
    public void modifierProgramme(UpdateProgramCmd cmd) {
        Program existing = programRepository.findById(new ProgramId(cmd.id()))
                .orElseThrow(() -> new IllegalArgumentException("Programme introuvable : " + cmd.id()));
        Program updated = new Program(existing.id(), cmd.code(), cmd.nom(), cmd.etablissementId(), cmd.actif());
        programRepository.save(updated);
    }

    @Override
    public void supprimerProgramme(UUID programId) {
        if (!programLevelRepository.findByProgramId(programId).isEmpty()) {
            throw new IllegalStateException("Impossible de supprimer le programme : des niveaux y sont rattachés");
        }
        programRepository.deleteById(programId);
    }

    @Override
    public List<Program> listerProgrammes(String etablissementId) {
        return programRepository.findByEtablissementId(etablissementId);
    }

    @Override
    public Program getProgramme(UUID programId) {
        return programRepository.findById(new ProgramId(programId))
                .orElseThrow(() -> new IllegalArgumentException("Programme introuvable : " + programId));
    }

    /* ---------- Niveaux ---------- */

    @Override
    public ProgramLevel ajouterNiveau(CreateProgramLevelCmd cmd) {
        programRepository.findById(new ProgramId(cmd.programId()))
                .orElseThrow(() -> new IllegalArgumentException("Programme introuvable : " + cmd.programId()));
        if (programLevelRepository.existsByProgramIdAndOrdre(cmd.programId(), cmd.ordre())) {
            throw new IllegalStateException("Un niveau avec l'ordre " + cmd.ordre() + " existe déjà pour ce programme");
        }
        ProgramLevel level = new ProgramLevel(UUID.randomUUID(), new ProgramId(cmd.programId()), cmd.libelle(), cmd.ordre(), true);
        programLevelRepository.save(level);
        return level;
    }

    @Override
    public void modifierNiveau(UpdateProgramLevelCmd cmd) {
        ProgramLevel existing = programLevelRepository.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Niveau introuvable : " + cmd.id()));
        if (!existing.programId().getId().equals(cmd.programId())) {
            throw new IllegalArgumentException("Le niveau n'appartient pas au programme indiqué");
        }
        if (existing.ordre() != cmd.ordre() && programLevelRepository.existsByProgramIdAndOrdre(cmd.programId(), cmd.ordre())) {
            throw new IllegalStateException("Un niveau avec l'ordre " + cmd.ordre() + " existe déjà pour ce programme");
        }
        ProgramLevel updated = new ProgramLevel(existing.id(), existing.programId(), cmd.libelle(), cmd.ordre(), cmd.actif());
        programLevelRepository.save(updated);
    }

    @Override
    public void supprimerNiveau(UUID programId, UUID levelId) {
        ProgramLevel existing = programLevelRepository.findById(levelId)
                .orElseThrow(() -> new IllegalArgumentException("Niveau introuvable : " + levelId));
        if (!existing.programId().getId().equals(programId)) {
            throw new IllegalArgumentException("Le niveau n'appartient pas au programme indiqué");
        }
        programLevelSubjectRepository.deleteByProgramLevelId(levelId);
        programLevelRepository.deleteById(levelId);
    }

    @Override
    public List<ProgramLevel> listerNiveaux(UUID programId) {
        return programLevelRepository.findByProgramId(programId);
    }

    /* ---------- Coefficients ---------- */

    @Override
    public void configurerCoefficient(ConfigureCoefficientCmd cmd) {
        if (cmd.coefficient() == null || cmd.coefficient().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le coefficient doit etre strictement positif");
        }

        Program program = programRepository.findById(new ProgramId(cmd.programmeId()))
                .orElseThrow(() -> new IllegalArgumentException("Programme introuvable : " + cmd.programmeId()));

        ProgramLevel level = programLevelRepository.findById(cmd.niveauId())
                .orElseThrow(() -> new IllegalArgumentException("Niveau introuvable : " + cmd.niveauId()));
        if (!level.programId().getId().equals(cmd.programmeId())) {
            throw new IllegalArgumentException("Le niveau n'appartient pas au programme indique");
        }

        Subject subject = subjectRepository.findById(cmd.matiereId())
                .orElseThrow(() -> new IllegalArgumentException("Matiere introuvable : " + cmd.matiereId()));
        if (!subject.etablissementId().toString().equals(program.etablissementId())) {
            throw new IllegalArgumentException("La matiere n'appartient pas au meme etablissement que le programme");
        }
        if (!subject.actif()) {
            throw new IllegalArgumentException("La matiere est inactive, aucune liaison ne peut etre creee");
        }

        var existing = programLevelSubjectRepository.findByProgramLevelAndSubject(cmd.niveauId(), cmd.matiereId());
        if (existing.isPresent()) {
            ProgramLevelSubject updated = new ProgramLevelSubject(
                    existing.get().id(), cmd.niveauId(), cmd.matiereId(), cmd.coefficient()
            );
            programLevelSubjectRepository.save(updated);
        } else {
            ProgramLevelSubject liaison = new ProgramLevelSubject(
                    UUID.randomUUID(), cmd.niveauId(), cmd.matiereId(), cmd.coefficient()
            );
            programLevelSubjectRepository.save(liaison);
        }
    }

    @Override
    public List<ProgramLevelSubject> listerCoefficients(UUID programLevelId) {
        return programLevelSubjectRepository.findByProgramLevelId(programLevelId);
    }

    @Override
    public void supprimerCoefficient(UUID programLevelId, UUID subjectId) {
        var liaison = programLevelSubjectRepository.findByProgramLevelAndSubject(programLevelId, subjectId)
                .orElseThrow(() -> new IllegalArgumentException("Liaison niveau-matiere introuvable"));
        programLevelSubjectRepository.deleteById(liaison.id());
    }

    /* ---------- Matieres ---------- */

    @Override
    public UUID creerMatiere(CreateSubjectCmd cmd) {
        String code = cmd.code().toUpperCase();
        if (subjectRepository.findByEtablissementAndCode(cmd.etablissementId(), code).isPresent()) {
            throw new IllegalStateException("Une matiere avec ce code existe deja dans cet etablissement");
        }
        Subject subject = new Subject(
                UUID.randomUUID(),
                code,
                cmd.libelle(),
                cmd.obligatoire(),
                cmd.actif(),
                cmd.etablissementId(),
                null
        );
        subjectRepository.save(subject);
        return subject.id();
    }

    @Override
    public void modifierMatiere(UpdateSubjectCmd cmd) {
        Subject existing = subjectRepository.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Matiere introuvable : " + cmd.id()));
        String code = cmd.code().toUpperCase();
        var doublon = subjectRepository.findByEtablissementAndCode(existing.etablissementId(), code);
        if (doublon.isPresent() && !doublon.get().id().equals(cmd.id())) {
            throw new IllegalStateException("Une matiere avec ce code existe deja dans cet etablissement");
        }
        Subject updated = new Subject(
                existing.id(),
                code,
                cmd.libelle(),
                cmd.obligatoire(),
                cmd.actif(),
                existing.etablissementId(),
                existing.coefficient()
        );
        subjectRepository.save(updated);
    }

    @Override
    public void supprimerMatiere(UUID subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new IllegalArgumentException("Matiere introuvable : " + subjectId));
        if (programLevelSubjectRepository.existsBySubjectId(subjectId)) {
            throw new IllegalStateException("Impossible de supprimer la matiere : elle est liee a un ou plusieurs niveaux");
        }
        if (subjectTimetableUsagePort.isUsedByTimetable(subjectId)) {
            throw new IllegalStateException("Impossible de supprimer la matiere : elle est utilisee par un creneau");
        }
        subjectRepository.deleteById(subjectId);
    }

    @Override
    public List<Subject> listerMatieres(String etablissementId) {
        return subjectRepository.findByEtablissementId(UUID.fromString(etablissementId));
    }
}
