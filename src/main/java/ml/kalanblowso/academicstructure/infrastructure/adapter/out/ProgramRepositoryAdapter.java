package ml.kalanblowso.academicstructure.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import ml.kalanblowso.academicstructure.application.port.output.SchoolClassRepository;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.ProgramEntity;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.SchoolClassEntity;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository.ProgramJpaRepository;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository.SchoolClassJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProgramRepositoryAdapter implements ProgramRepository, SchoolClassRepository {

    private final ProgramJpaRepository programJpaRepository;
    private final SchoolClassJpaRepository schoolClassJpaRepository;

    public ProgramRepositoryAdapter(ProgramJpaRepository programJpaRepository,
                                    SchoolClassJpaRepository schoolClassJpaRepository) {
        this.programJpaRepository = programJpaRepository;
        this.schoolClassJpaRepository = schoolClassJpaRepository;
    }

    @Override
    public Optional<Program> findById(ProgramId id) {
        return programJpaRepository.findById(id.getId()).map(ProgramEntity::toDomaine);
    }

    @Override
    public Optional<Program> findByCode(String code) {
        return programJpaRepository.findByCode(code).map(ProgramEntity::toDomaine);
    }

    @Override
    public List<Program> findByEtablissementId(String etablissementId) {
        return programJpaRepository.findByEtablissementId(etablissementId).stream().map(ProgramEntity::toDomaine).toList();
    }

    @Override
    public void save(Program program) {
        programJpaRepository.save(new ProgramEntity(
                program.id().getId(), program.code(), program.nom(),
                program.etablissementId(), program.actif()
        ));
    }

    @Override
    public void deleteById(UUID id) {
        programJpaRepository.deleteById(id);
    }

    @Override
    public Optional<SchoolClass> findById(SchoolClassId id) {
        return schoolClassJpaRepository.findById(id.getId()).map(SchoolClassEntity::toDomaine);
    }

    @Override
    public List<SchoolClass> findByEtablissementId(UUID etablissementId) {
        return schoolClassJpaRepository.findByEtablissementId(etablissementId).stream()
                .map(SchoolClassEntity::toDomaine)
                .toList();
    }

    @Override
    public List<SchoolClass> findAll() {
        return schoolClassJpaRepository.findAll().stream()
                .map(SchoolClassEntity::toDomaine)
                .toList();
    }

    @Override
    public void save(SchoolClass schoolClass) {
        schoolClassJpaRepository.save(new SchoolClassEntity(
                schoolClass.id().getId(), schoolClass.etablissementId(),
                schoolClass.codeClasse(), schoolClass.niveauOrdre(), schoolClass.actif(),
                schoolClass.schoolYearId(), schoolClass.capacite(), schoolClass.programLevelId()
        ));
    }
}
