package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.PedagogicalGroupMembershipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PedagogicalGroupMembershipJpaRepository extends JpaRepository<PedagogicalGroupMembershipEntity, UUID> {

    List<PedagogicalGroupMembershipEntity> findByGroupIdAndActifTrue(UUID groupId);

    @Query("""
            select m from PedagogicalGroupMembershipEntity m, ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.PedagogicalGroupEntity g
            where m.groupId = g.id
              and m.learnerId = :learnerId
              and g.schoolClassId = :schoolClassId
              and m.actif = true
            """)
    Optional<PedagogicalGroupMembershipEntity> findActiveByLearnerAndClass(@Param("learnerId") UUID learnerId,
                                                                            @Param("schoolClassId") UUID schoolClassId);
}
