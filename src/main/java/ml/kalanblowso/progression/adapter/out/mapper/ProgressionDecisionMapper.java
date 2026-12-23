package ml.kalanblowso.progression.adapter.out.mapper;

import ml.kalanblowso.progression.api.ProgressionDecisionView;
import ml.kalanblowso.progression.domain.dto.ProgressionDecisionDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ProgressionDecisionMapper {

    ProgressionDecisionMapper INSTANCE = Mappers.getMapper(ProgressionDecisionMapper.class);

    ProgressionDecisionDto toDto(ml.kalanblowso.progression.domain.model.ProgressionDecision decision);

    ProgressionDecisionView toView(ProgressionDecisionDto dto);
}
