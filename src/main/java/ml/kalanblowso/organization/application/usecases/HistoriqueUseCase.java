package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

public interface HistoriqueUseCase {
    Object getHistorique(Id aggregateId, String typeAggregate);

    Object getVersionALaDate(Id aggregateId, String typeAggregate, LocalDate date);
}
