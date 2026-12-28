package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.api.TeacherEligibilityApi;
import ml.kalanblowso.teaching.application.port.output.TeacherEligibilityPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TeacherEligibilityAdapter implements TeacherEligibilityPort {

    private final TeacherEligibilityApi teacherEligibilityApi;

    public TeacherEligibilityAdapter(TeacherEligibilityApi teacherEligibilityApi) {
        this.teacherEligibilityApi = teacherEligibilityApi;
    }

    @Override
    public boolean isActiveTeacherInEstablishment(UUID teacherId, UUID establishmentId) {
        return teacherEligibilityApi.isActiveTeacherInEstablishment(teacherId, establishmentId);
    }
}
