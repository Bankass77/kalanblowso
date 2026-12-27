package ml.kalanblowso.schoolyear.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.schoolyear.infrastructure.adapter.out.persistence.jpa.entity.SchoolYearEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SchoolYearJpaRepository extends JpaRepository<SchoolYearEntity, UUID> {
    List<SchoolYearEntity> findByEtablissementId(UUID etablissementId);
}
