package ml.kalanblowso.teaching.application.port.input;

import ml.kalanblowso.teaching.api.TimetableSlotView;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TimetableQueryInputPort implements GetDayScheduleUseCase, GetClassScheduleUseCase {

    private final TimetableRepository timetableRepository;

    public TimetableQueryInputPort(TimetableRepository timetableRepository) {
        this.timetableRepository = timetableRepository;
    }

    @Override
    public List<TimetableSlotView> getDaySchedule(UUID classId, LocalDate date) {
        return timetableRepository.findByClassIdAndDayDateOrderByStartTimeAsc(classId, date).stream()
                .map(t -> new TimetableSlotView(
                        t.id(),
                        t.startTime(),
                        t.endTime(),
                        t.subjectLabel(),
                        t.teacherId(),
                        t.roomId(),
                        t.status() == null ? null : t.status().name(),
                        t.movedNote()
                ))
                .toList();
    }

    @Override
    public List<TimetableSlotView> getClassSchedule(UUID classId, LocalDate from, LocalDate to) {
        return timetableRepository.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, from, to).stream()
                .map(t -> new TimetableSlotView(
                        t.id(),
                        t.startTime(),
                        t.endTime(),
                        t.subjectLabel(),
                        t.teacherId(),
                        t.roomId(),
                        t.status() == null ? null : t.status().name(),
                        t.movedNote()
                ))
                .toList();
    }
}
