package ml.kalanblowso.attendance.application.port.in;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional
@Service
public class AbsenceInputPort implements AbsenceUseCase {

    @Override
    public List<AbsenceView> listerAbsences() {
        return List.of();
    }

    @Override
    public void creerAbsence(CreerAbsenceCmd cmd) {
        // TODO: implémenter la création d'absence
    }
}
