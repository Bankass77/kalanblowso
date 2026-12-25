package ml.kalanblowso.assessment.adapter.out.mapper;

import ml.kalanblowso.assessment.api.GradeView;
import ml.kalanblowso.assessment.api.ReportCardView;
import ml.kalanblowso.assessment.domain.dto.GradeDto;
import ml.kalanblowso.assessment.domain.dto.ReportCardDto;
import ml.kalanblowso.assessment.domain.model.Grade;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface GradeMapper {

    GradeMapper INSTANCE = Mappers.getMapper(GradeMapper.class);

    GradeDto toDto(Grade grade);

    GradeView toView(GradeDto dto);

    ReportCardView toView(ReportCardDto dto);
}
