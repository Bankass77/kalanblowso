package ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity.EducationSystemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EducationSystemJpaRepository extends JpaRepository<EducationSystemEntity, UUID> {
    Optional<EducationSystemEntity> findByCode(String code);
}
