package ml.kalanblowso.teaching.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;

import java.util.UUID;

@Service
public class CreateTimetableService implements CreateTimetableUseCase {

    private final TimetableRepository timetableRepository;

    public CreateTimetableService(TimetableRepository timetableRepository) {
        this.timetableRepository = timetableRepository;
    }

    @Override
    public UUID create(CreateTimetableCmd cmd) {
        if (timetableRepository.existsByRoomAndPeriod(cmd.roomId(), cmd.period())) {
            throw new IllegalStateException("conflit de salle sur la periode " + cmd.period());
        }
        return cmd.id();
    }
}
