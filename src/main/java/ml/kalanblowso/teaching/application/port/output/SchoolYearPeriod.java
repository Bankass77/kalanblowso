package ml.kalanblowso.teaching.application.port.output;

import java.time.LocalDate;
import java.util.UUID;

public record SchoolYearPeriod(UUID schoolYearId, LocalDate startDate, LocalDate endDate) {}
