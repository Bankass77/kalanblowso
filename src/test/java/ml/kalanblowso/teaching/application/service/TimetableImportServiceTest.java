package ml.kalanblowso.teaching.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TimetableImportServiceTest {

    @Test
    void preview_detecteLignesValidesEtInvalides() {
        String csv = "classId,dayDate,startTime,endTime,subjectId,subjectLabel,teacherId,roomId,period\n" +
                "11111111-1111-1111-1111-111111111111,2026-10-01,08:00,09:00,33333333-3333-3333-3333-333333333333,Math,22222222-2222-2222-2222-222222222222,S1,2026\n" +
                "bad,2026-10-01,08:00,09:00,33333333-3333-3333-3333-333333333333,Math,22222222-2222-2222-2222-222222222222,S1,2026\n";
        TimetableImportService.ImportReport report = new TimetableImportService().preview(csv);

        assertThat(report.total()).isEqualTo(2);
        assertThat(report.valid()).isEqualTo(1);
        assertThat(report.invalid()).isEqualTo(1);
    }
}
