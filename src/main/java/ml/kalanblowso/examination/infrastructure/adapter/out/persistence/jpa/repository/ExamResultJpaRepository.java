package ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.entity.ExamResultJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamResultJpaRepository extends JpaRepository<ExamResultJpaEntity, UUID> {
}
