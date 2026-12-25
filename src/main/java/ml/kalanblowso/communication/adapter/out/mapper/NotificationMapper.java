package ml.kalanblowso.communication.adapter.out.mapper;

import ml.kalanblowso.communication.api.NotificationView;
import ml.kalanblowso.communication.domain.dto.NotificationDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface NotificationMapper {

    NotificationMapper INSTANCE = Mappers.getMapper(NotificationMapper.class);

    NotificationDto toDto(ml.kalanblowso.communication.domain.model.Notification notification);

    NotificationView toView(NotificationDto dto);
}
