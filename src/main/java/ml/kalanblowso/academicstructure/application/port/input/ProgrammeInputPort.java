package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramCmd;
import ml.kalanblowso.academicstructure.application.usecases.ConfigureProgramUseCase;
import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Port d'entree (service) des cas d'usage de configuration des programmes.
 */
@Service
@Transactional
public class ProgrammeInputPort implements ConfigureProgramUseCase {

    private final ProgramRepository programRepository;

    public ProgrammeInputPort(ProgramRepository programRepository) {
        this.programRepository = programRepository;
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
    public void configurerCoefficient(ConfigureCoefficientCmd cmd) {
        if (cmd.coefficient() == null || cmd.coefficient().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le coefficient doit etre positif");
        }
    }
}
