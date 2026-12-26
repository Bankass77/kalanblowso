package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.repository;

import java.util.UUID;

public interface ClassEnrollmentSexCountProjection {
    UUID getClassId();
    String getSex();
    long getTotal();
}
