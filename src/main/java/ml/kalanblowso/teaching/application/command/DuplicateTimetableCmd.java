package ml.kalanblowso.teaching.application.command;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DuplicateTimetableCmd(
        UUID classId,
        LocalDate sourceWeekStart,
        LocalDate targetStart,
        LocalDate targetEnd,
        List<LocalDate> excludedWeekStarts
) {}
