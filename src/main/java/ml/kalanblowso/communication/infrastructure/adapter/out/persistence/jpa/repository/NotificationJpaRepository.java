package ml.kalanblowso.communication.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.communication.infrastructure.adapter.out.persistence.jpa.entity.NotificationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {
}
