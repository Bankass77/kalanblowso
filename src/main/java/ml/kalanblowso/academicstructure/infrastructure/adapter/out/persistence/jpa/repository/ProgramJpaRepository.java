package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.ProgramEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProgramJpaRepository extends JpaRepository<ProgramEntity, UUID> {
    Optional<ProgramEntity> findByCode(String code);
    List<ProgramEntity> findByEtablissementId(String etablissementId);
}
