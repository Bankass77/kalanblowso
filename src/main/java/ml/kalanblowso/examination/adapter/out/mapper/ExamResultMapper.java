package ml.kalanblowso.examination.adapter.out.mapper;

import ml.kalanblowso.examination.api.ExamResultView;
import ml.kalanblowso.examination.domain.dto.ExamResultDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ExamResultMapper {

    ExamResultMapper INSTANCE = Mappers.getMapper(ExamResultMapper.class);

    ExamResultDto toDto(ml.kalanblowso.examination.domain.model.ExamResult result);

    ExamResultView toView(ExamResultDto dto);
}
