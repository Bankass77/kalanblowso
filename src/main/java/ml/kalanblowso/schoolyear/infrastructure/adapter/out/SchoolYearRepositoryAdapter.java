package ml.kalanblowso.schoolyear.infrastructure.adapter.out;

import ml.kalanblowso.schoolyear.application.port.output.SchoolYearRepository;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;
import ml.kalanblowso.schoolyear.infrastructure.adapter.out.persistence.jpa.entity.SchoolYearEntity;
import ml.kalanblowso.schoolyear.infrastructure.adapter.out.persistence.jpa.repository.SchoolYearJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SchoolYearRepositoryAdapter implements SchoolYearRepository {

    private final SchoolYearJpaRepository jpaRepository;

    public SchoolYearRepositoryAdapter(SchoolYearJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<SchoolYear> findById(SchoolYearId id) {
        return jpaRepository.findById(id.getId()).map(SchoolYearEntity::toDomaine);
    }

    @Override
    public List<SchoolYear> findAll() {
        return jpaRepository.findAll().stream().map(SchoolYearEntity::toDomaine).toList();
    }

    @Override
    public List<SchoolYear> findByEtablissementId(UUID etablissementId) {
        return jpaRepository.findByEtablissementId(etablissementId).stream().map(SchoolYearEntity::toDomaine).toList();
    }

    @Override
    public void save(SchoolYear schoolYear) {
        jpaRepository.save(new SchoolYearEntity(
                schoolYear.id().getId(), schoolYear.etablissementId(),
                schoolYear.libelle(), schoolYear.dateDebut(), schoolYear.dateFin(),
                schoolYear.actif(), schoolYear.cloturee()
        ));
    }
}
