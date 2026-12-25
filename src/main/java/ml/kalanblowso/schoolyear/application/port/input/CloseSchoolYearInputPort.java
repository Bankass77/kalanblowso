package ml.kalanblowso.schoolyear.application.port.input;

import ml.kalanblowso.schoolyear.application.command.CloseSchoolYearCmd;
import ml.kalanblowso.schoolyear.application.port.output.SchoolYearRepository;
import ml.kalanblowso.schoolyear.application.usecases.CloseSchoolYearUseCase;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CloseSchoolYearInputPort implements CloseSchoolYearUseCase {

    private final SchoolYearRepository repository;

    public CloseSchoolYearInputPort(SchoolYearRepository repository) {
        this.repository = repository;
    }

    @Override
    public void fermer(CloseSchoolYearCmd cmd) {
        SchoolYear annee = repository.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Annee scolaire introuvable : " + cmd.id()));
        if (annee.cloturee()) {
            throw new IllegalArgumentException("L'annee scolaire est deja fermee : les editions sont bloquees");
        }
        repository.save(annee.cloturer());
    }
}
