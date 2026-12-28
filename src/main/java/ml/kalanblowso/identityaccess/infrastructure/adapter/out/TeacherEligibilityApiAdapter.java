package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.api.TeacherEligibilityApi;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class TeacherEligibilityApiAdapter implements TeacherEligibilityApi {

    private final RoleAssignmentRepository roleAssignmentRepository;

    public TeacherEligibilityApiAdapter(RoleAssignmentRepository roleAssignmentRepository) {
        this.roleAssignmentRepository = roleAssignmentRepository;
    }

    @Override
    public boolean isActiveTeacherInEstablishment(UUID accountId, UUID establishmentId) {
        LocalDate today = LocalDate.now();
        return roleAssignmentRepository.findByAccountId(new AccountId(accountId)).stream()
                .anyMatch(ra -> "ENSEIGNANT".equals(ra.role())
                        && "ETABLISSEMENT".equals(ra.scopeType())
                        && establishmentId.toString().equals(ra.scopeId())
                        && ra.covers("ETABLISSEMENT", establishmentId.toString(), today));
    }
}
