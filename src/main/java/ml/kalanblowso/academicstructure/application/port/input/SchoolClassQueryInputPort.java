package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.port.output.SchoolClassRepository;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassQueryUseCase;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port d'entree (service) des lectures de classes scolaires.
 */
@Service
public class SchoolClassQueryInputPort implements SchoolClassQueryUseCase {

    private final SchoolClassRepository schoolClassRepository;

    public SchoolClassQueryInputPort(SchoolClassRepository schoolClassRepository) {
        this.schoolClassRepository = schoolClassRepository;
    }

    @Override
    public Optional<SchoolClass> findSchoolClass(SchoolClassId id) {
        return schoolClassRepository.findById(id);
    }

    @Override
    public List<SchoolClass> findClassesByEtablissement(UUID etablissementId, UUID schoolYearId) {
        return schoolClassRepository.findByEtablissementId(etablissementId).stream()
                .filter(c -> c.schoolYearId().equals(schoolYearId))
                .toList();
    }

    @Override
    public List<SchoolClass> findAll() {
        return schoolClassRepository.findAll();
    }
}
