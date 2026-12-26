package ml.kalanblowso.schoolyear.application.port.input;

import ml.kalanblowso.schoolyear.application.port.output.SchoolYearRepository;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SchoolYearQueryInputPort implements SchoolYearQueryUseCase {

    private final SchoolYearRepository repository;

    public SchoolYearQueryInputPort(SchoolYearRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<SchoolYear> listByEtablissement(UUID etablissementId) {
        return repository.findByEtablissementId(etablissementId);
    }

    @Override
    public List<SchoolYear> listAll() {
        return repository.findAll();
    }
}
