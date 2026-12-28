package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.teaching.application.port.output.TeacherEligibilityPort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class TeacherEligibilityAdapter implements TeacherEligibilityPort {

    private final RoleAssignmentRepository roleAssignmentRepository;

    public TeacherEligibilityAdapter(RoleAssignmentRepository roleAssignmentRepository) {
        this.roleAssignmentRepository = roleAssignmentRepository;
    }

    @Override
    public boolean isActiveTeacherInEstablishment(UUID teacherId, UUID establishmentId) {
        LocalDate today = LocalDate.now();
        return roleAssignmentRepository.findByAccountId(new AccountId(teacherId)).stream()
                .anyMatch(ra -> "ENSEIGNANT".equals(ra.role())
                        && "ETABLISSEMENT".equals(ra.scopeType())
                        && establishmentId.toString().equals(ra.scopeId())
                        && ra.covers("ETABLISSEMENT", establishmentId.toString(), today));
    }
}
