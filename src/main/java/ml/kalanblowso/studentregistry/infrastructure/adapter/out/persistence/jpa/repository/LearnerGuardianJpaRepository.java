package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.LearnerGuardianEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public interface LearnerGuardianJpaRepository extends JpaRepository<LearnerGuardianEntity, LearnerGuardianEntity.Pk> {

    @Query("select lg.guardianId from LearnerGuardianEntity lg where lg.learnerId = :learnerId")
    List<UUID> findGuardianIdsByLearnerId(@Param("learnerId") UUID learnerId);

    @Query("select lg.learnerId from LearnerGuardianEntity lg where lg.guardianId = :guardianId")
    List<UUID> findLearnerIdsByGuardianId(@Param("guardianId") UUID guardianId);

    @Modifying
    @Transactional
    void deleteByLearnerId(UUID learnerId);
}
