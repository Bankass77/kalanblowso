package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.SchoolClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SchoolClassJpaRepository extends JpaRepository<SchoolClassEntity, UUID> {
    List<SchoolClassEntity> findByEtablissementId(UUID etablissementId);
}
