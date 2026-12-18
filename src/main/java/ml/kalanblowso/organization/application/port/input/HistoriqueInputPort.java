package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.HistoriqueUseCase;
import ml.kalanblowso.organization.domain.vo.Id;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class HistoriqueInputPort implements HistoriqueUseCase {

    @Override
    public Object getHistorique(Id aggregateId, String typeAggregate) {
        throw new UnsupportedOperationException("A impliquer avec les repositories de version selon le type d'agregat");
    }

    @Override
    public Object getVersionALaDate(Id aggregateId, String typeAggregate, LocalDate date) {
        throw new UnsupportedOperationException("A impliquer avec les repositories de version selon le type d'agregat");
    }
}
