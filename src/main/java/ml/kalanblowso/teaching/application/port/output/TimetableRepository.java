package ml.kalanblowso.teaching.application.port.output;

public interface TimetableRepository {
    boolean existsByRoomAndPeriod(String roomId, String period);
}
