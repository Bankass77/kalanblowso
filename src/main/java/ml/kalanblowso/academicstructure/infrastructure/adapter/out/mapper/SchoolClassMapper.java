package ml.kalanblowso.academicstructure.infrastructure.adapter.out.mapper;

import ml.kalanblowso.academicstructure.api.SchoolClassView;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SchoolClassMapper {

    SchoolClassMapper INSTANCE = Mappers.getMapper(SchoolClassMapper.class);

    SchoolClassView toView(SchoolClass domaine);
}
