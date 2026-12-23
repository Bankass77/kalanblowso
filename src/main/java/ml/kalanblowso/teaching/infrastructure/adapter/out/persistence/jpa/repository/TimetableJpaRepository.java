package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TimetableJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TimetableJpaRepository extends JpaRepository<TimetableJpaEntity, UUID> {
    boolean existsByRoomIdAndPeriod(String roomId, String period);
}
