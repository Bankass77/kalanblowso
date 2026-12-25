package ml.kalanblowso.schoolyear.infrastructure.adapter.out.mapper;

import ml.kalanblowso.schoolyear.api.SchoolYearView;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SchoolYearMapper {

    SchoolYearMapper INSTANCE = Mappers.getMapper(SchoolYearMapper.class);

    SchoolYearView toView(SchoolYear domaine);
}
