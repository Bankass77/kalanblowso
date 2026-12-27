package ml.kalanblowso.academicstructure.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.application.port.output.SchoolClassConstraints;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SchoolClassConstraintsAdapter implements SchoolClassConstraints {

    private final JdbcTemplate jdbcTemplate;

    public SchoolClassConstraintsAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long countActiveEnrollments(UUID schoolClassId) {
        Long count = jdbcTemplate.queryForObject(
                """
                select count(ca.id)
                from class_assignment ca
                join enrollment e on e.id = ca.enrollment_id
                where ca.school_class_id = ?
                  and ca.actif = true
                  and e.statut = 'ACTIVE'
                """,
                Long.class, schoolClassId);
        return count == null ? 0L : count;
    }

    @Override
    public Optional<UUID> findSchoolYearEtablissementId(UUID schoolYearId) {
        return jdbcTemplate.query("select etablissement_id from school_year where id = ?",
                ps -> ps.setObject(1, schoolYearId),
                rs -> {
                    if (!rs.next()) return Optional.empty();
                    Object v = rs.getObject(1);
                    if (v == null) return Optional.empty();
                    if (v instanceof UUID u) return Optional.of(u);
                    return Optional.of(UUID.fromString(v.toString()));
                });
    }
}
