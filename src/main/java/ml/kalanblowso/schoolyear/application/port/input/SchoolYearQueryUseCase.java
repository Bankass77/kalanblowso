package ml.kalanblowso.schoolyear.application.port.input;

import ml.kalanblowso.schoolyear.domain.model.SchoolYear;

import java.util.List;
import java.util.UUID;

public interface SchoolYearQueryUseCase {
    List<SchoolYear> listByEtablissement(UUID etablissementId);
    List<SchoolYear> listAll();
}
