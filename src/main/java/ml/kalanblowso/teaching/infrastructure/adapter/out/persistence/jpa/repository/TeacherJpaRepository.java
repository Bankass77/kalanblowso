package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TeacherJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeacherJpaRepository extends JpaRepository<TeacherJpaEntity, UUID> {
    Optional<TeacherJpaEntity> findByEmail(String email);
}
