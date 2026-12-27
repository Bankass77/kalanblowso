package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.SubjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubjectJpaRepository extends JpaRepository<SubjectEntity, UUID> {
    Optional<SubjectEntity> findByEtablissementIdAndCode(UUID etablissementId, String code);
    List<SubjectEntity> findByEtablissementId(UUID etablissementId);
    boolean existsById(UUID id);
}
