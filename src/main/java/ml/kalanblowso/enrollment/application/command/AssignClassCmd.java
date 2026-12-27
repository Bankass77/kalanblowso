package ml.kalanblowso.enrollment.application.command;

import java.util.UUID;

public record AssignClassCmd(
        UUID enrollmentId,
        UUID schoolClassId
) {}
