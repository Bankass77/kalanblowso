package ml.kalanblowso.academicstructure.application.usecases;

import ml.kalanblowso.academicstructure.application.command.CreateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSchoolClassCmd;

import java.util.UUID;

public interface SchoolClassCommandUseCase {
    UUID create(CreateSchoolClassCmd cmd);
    void update(UpdateSchoolClassCmd cmd);
}
