package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.PedagogicalGroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PedagogicalGroupJpaRepository extends JpaRepository<PedagogicalGroupEntity, UUID> {
    List<PedagogicalGroupEntity> findBySchoolClassId(UUID schoolClassId);
}
