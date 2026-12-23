package ml.kalanblowso.teaching.adapter.out.mapper;

import ml.kalanblowso.teaching.api.TeacherView;
import ml.kalanblowso.teaching.domain.dto.TeacherDto;
import ml.kalanblowso.teaching.domain.model.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TeacherMapper {

    TeacherMapper INSTANCE = Mappers.getMapper(TeacherMapper.class);

    TeacherDto toDto(Teacher teacher);

    TeacherView toView(TeacherDto dto);
}
