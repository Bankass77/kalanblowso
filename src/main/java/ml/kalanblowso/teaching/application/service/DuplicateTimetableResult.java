package ml.kalanblowso.teaching.application.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record DuplicateTimetableResult(List<Item> items, int toCreate, int conflicts, int ignored) {
    public enum Status { TO_CREATE, CONFLICT, ALREADY_EXISTS, IGNORED }
    public record Item(UUID sourceSlotId, LocalDate targetDate, LocalTime startTime, LocalTime endTime,
                       String subjectLabel, Status status, String reason) {}
}
