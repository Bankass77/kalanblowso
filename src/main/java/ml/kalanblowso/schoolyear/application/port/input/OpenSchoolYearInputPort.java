package ml.kalanblowso.schoolyear.application.port.input;

import ml.kalanblowso.schoolyear.application.command.OpenSchoolYearCmd;
import ml.kalanblowso.schoolyear.application.port.output.SchoolYearRepository;
import ml.kalanblowso.schoolyear.application.usecases.OpenSchoolYearUseCase;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OpenSchoolYearInputPort implements OpenSchoolYearUseCase {

    private final SchoolYearRepository repository;

    public OpenSchoolYearInputPort(SchoolYearRepository repository) {
        this.repository = repository;
    }

    @Override
    public void ouvrir(OpenSchoolYearCmd cmd) {
        SchoolYear annee = repository.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Annee scolaire introuvable : " + cmd.id()));
        if (!annee.cloturee()) {
            throw new IllegalArgumentException("L'annee scolaire est deja ouverte");
        }
        repository.save(annee.rouvrir());
    }
}
