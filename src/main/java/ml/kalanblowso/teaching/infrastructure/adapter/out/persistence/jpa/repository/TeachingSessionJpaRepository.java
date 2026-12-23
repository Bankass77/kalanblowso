package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TeachingSessionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TeachingSessionJpaRepository extends JpaRepository<TeachingSessionJpaEntity, UUID> {
}
