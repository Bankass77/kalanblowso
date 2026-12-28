package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.StringReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * Import EDT CSV (gabarit provisoire A6). Validation uniquement, pas d'enregistrement implicite.
 * Colonnes attendues: classId,dayDate,startTime,endTime,subjectLabel,teacherId,roomId,period
 */
@Service
public class TimetableImportService {

    public record ImportRow(int line, CreateTimetableCmd cmd, List<String> errors) {
        public boolean valid() { return errors.isEmpty(); }
    }

    public record ImportReport(int total, int valid, int invalid, List<ImportRow> rows) {}

    public ImportReport preview(String csv) {
        List<ImportRow> rows = new ArrayList<>();
        if (csv == null || csv.isBlank()) {
            return new ImportReport(0, 0, 0, List.of());
        }
        try (BufferedReader br = new BufferedReader(new StringReader(csv))) {
            String header = br.readLine();
            if (header == null) return new ImportReport(0,0,0,List.of());
            String[] cols = header.split(",");
            Map<String,Integer> idx = new HashMap<>();
            for (int i = 0; i < cols.length; i++) idx.put(cols[i].trim().toLowerCase(), i);
            String line; int n = 1;
            while ((line = br.readLine()) != null) {
                n++;
                if (line.isBlank()) continue;
                rows.add(parseLine(n, line.split(",", -1), idx));
            }
        } catch (Exception e) {
            rows.add(new ImportRow(0, null, List.of("Fichier CSV invalide: " + e.getMessage())));
        }
        int valid = (int) rows.stream().filter(ImportRow::valid).count();
        return new ImportReport(rows.size(), valid, rows.size() - valid, rows);
    }

    private ImportRow parseLine(int lineNo, String[] v, Map<String,Integer> idx) {
        List<String> errors = new ArrayList<>();
        try {
            UUID classId = uuid(v, idx, "classid", "classId", errors);
            LocalDate day = date(v, idx, "daydate", errors);
            LocalTime start = time(v, idx, "starttime", errors);
            LocalTime end = time(v, idx, "endtime", errors);
            UUID subjectId = uuid(v, idx, "subjectid", "subjectId", errors);
            String subject = textOptional(v, idx, "subjectlabel");
            UUID teacherId = uuidOptional(v, idx, "teacherid");
            String room = text(v, idx, "roomid", errors);
            String period = text(v, idx, "period", errors);
            if (start != null && end != null && !start.isBefore(end)) errors.add("startTime doit être avant endTime");
            CreateTimetableCmd cmd = errors.isEmpty() ? new CreateTimetableCmd(UUID.randomUUID(), classId, day, start, end, subjectId, subject, teacherId, room, period, TimetableStatus.PLANNED, null, null) : null;
            return new ImportRow(lineNo, cmd, errors);
        } catch (Exception e) {
            errors.add("Ligne invalide: " + e.getMessage());
            return new ImportRow(lineNo, null, errors);
        }
    }

    private String text(String[] v, Map<String,Integer> idx, String key, List<String> errors) {
        Integer i = idx.get(key);
        String val = i != null && i < v.length ? v[i].trim() : "";
        if (val.isBlank()) errors.add("Colonne manquante: " + key);
        return val;
    }
    private String textOptional(String[] v, Map<String,Integer> idx, String key) {
        Integer i = idx.get(key);
        return i != null && i < v.length ? v[i].trim() : null;
    }
    private UUID uuid(String[] v, Map<String,Integer> idx, String key, String key2, List<String> errors) {
        Integer i = idx.getOrDefault(key, idx.get(key2.toLowerCase()));
        String val = i != null && i < v.length ? v[i].trim() : "";
        try { return UUID.fromString(val); } catch (Exception e) { errors.add("UUID invalide: " + key); return null; }
    }
    private UUID uuidOptional(String[] v, Map<String,Integer> idx, String key) {
        Integer i = idx.get(key);
        String val = i != null && i < v.length ? v[i].trim() : "";
        if (val.isBlank()) return null;
        try { return UUID.fromString(val); } catch (Exception e) { return null; }
    }
    private LocalDate date(String[] v, Map<String,Integer> idx, String key, List<String> errors) {
        Integer i = idx.get(key); String val = i != null && i < v.length ? v[i].trim() : "";
        try { return LocalDate.parse(val); } catch (Exception e) { errors.add("Date invalide (YYYY-MM-DD): " + key); return null; }
    }
    private LocalTime time(String[] v, Map<String,Integer> idx, String key, List<String> errors) {
        Integer i = idx.get(key); String val = i != null && i < v.length ? v[i].trim() : "";
        try { return LocalTime.parse(val); } catch (Exception e) { errors.add("Heure invalide (HH:MM): " + key); return null; }
    }
}
