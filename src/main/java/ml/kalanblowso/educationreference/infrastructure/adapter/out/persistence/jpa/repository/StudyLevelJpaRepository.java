package ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity.StudyLevelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface StudyLevelJpaRepository extends JpaRepository<StudyLevelEntity, UUID> {
}
