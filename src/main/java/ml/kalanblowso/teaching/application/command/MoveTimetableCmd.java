package ml.kalanblowso.teaching.application.command;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record MoveTimetableCmd(
        UUID slotId,
        UUID newSlotId,
        LocalDate newDayDate,
        LocalTime newStartTime,
        LocalTime newEndTime,
        String newRoomId,
        String newPeriod,
        String movedNote
) {}
