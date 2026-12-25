package ml.kalanblowso.enrollment.infrastructure.adapter.out.mapper;

import ml.kalanblowso.enrollment.api.EnrollmentView;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnrollmentMapper {

    EnrollmentMapper INSTANCE = Mappers.getMapper(EnrollmentMapper.class);

    EnrollmentView toView(Enrollment domaine);
}
