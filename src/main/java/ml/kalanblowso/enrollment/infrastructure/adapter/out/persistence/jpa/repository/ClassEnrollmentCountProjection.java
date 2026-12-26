package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.repository;

import java.util.UUID;

public interface ClassEnrollmentCountProjection {
    UUID getClassId();
    long getTotal();
}
