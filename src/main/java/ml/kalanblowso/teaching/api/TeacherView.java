package ml.kalanblowso.teaching.api;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

public record TeacherView(
        TeacherId id,
        String nom,
        String prenoms,
        String email
) {
}
