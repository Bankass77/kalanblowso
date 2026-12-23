package ml.kalanblowso.attendance.adapter.out.mapper;

import ml.kalanblowso.attendance.api.AttendanceRecordView;
import ml.kalanblowso.attendance.domain.dto.AttendanceRecordDto;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AttendanceRecordMapper {

    AttendanceRecordMapper INSTANCE = Mappers.getMapper(AttendanceRecordMapper.class);

    @Named("sessionIdToString")
    default String sessionIdToString(AttendanceSessionId sessionId) {
        return sessionId != null ? sessionId.getId().toString() : null;
    }

    @Mapping(target = "sessionId", source = "sessionId", qualifiedByName = "sessionIdToString")
    AttendanceRecordDto toDto(ml.kalanblowso.attendance.domain.model.AttendanceRecord record);

    AttendanceRecordView toView(AttendanceRecordDto dto);
}
