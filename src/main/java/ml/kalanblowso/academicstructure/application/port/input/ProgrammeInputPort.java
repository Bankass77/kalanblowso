package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import ml.kalanblowso.academicstructure.application.usecases.ConfigureProgramUseCase;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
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

    public ProgrammeInputPort(ProgramRepository programRepository, ProgramLevelRepository programLevelRepository) {
        this.programRepository = programRepository;
        this.programLevelRepository = programLevelRepository;
    }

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
        programLevelRepository.deleteById(levelId);
    }

    @Override
    public List<ProgramLevel> listerNiveaux(UUID programId) {
        return programLevelRepository.findByProgramId(programId);
    }

    @Override
    public void configurerCoefficient(ConfigureCoefficientCmd cmd) {
        if (cmd.coefficient() == null || cmd.coefficient().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le coefficient doit etre positif");
        }
    }
}
