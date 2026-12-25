package ml.kalanblowso.reporting.adapter.out.mapper;

import ml.kalanblowso.reporting.api.DashboardView;
import ml.kalanblowso.reporting.domain.dto.DashboardDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DashboardMapper {

    DashboardMapper INSTANCE = Mappers.getMapper(DashboardMapper.class);

    DashboardDto toDto(DashboardView view);
}
