package ml.kalanblowso.teaching.domain.dto;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

public record TeacherDto(
        TeacherId id,
        String nom,
        String prenoms,
        String email
) {
}
