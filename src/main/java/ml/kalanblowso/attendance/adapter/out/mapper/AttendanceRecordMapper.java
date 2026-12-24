package ml.kalanblowso.attendance.adapter.out.mapper;

import ml.kalanblowso.attendance.api.AttendanceRecordView;
import ml.kalanblowso.attendance.domain.dto.AttendanceRecordDto;
import ml.kalanblowso.attendance.domain.model.AttendanceRecord;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AttendanceRecordMapper {

    AttendanceRecordMapper INSTANCE = Mappers.getMapper(AttendanceRecordMapper.class);

    AttendanceRecordDto toDto(AttendanceRecord attendanceRecord);

    AttendanceRecordView toView(AttendanceRecordDto dto);
}
