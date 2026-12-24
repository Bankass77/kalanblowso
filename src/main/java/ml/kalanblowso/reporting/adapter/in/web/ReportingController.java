package ml.kalanblowso.reporting.adapter.in.web;

import ml.kalanblowso.reporting.adapter.out.mapper.DashboardMapper;
import ml.kalanblowso.reporting.api.ReportingFacade;
import ml.kalanblowso.reporting.application.command.ExportReportCmd;
import ml.kalanblowso.reporting.application.command.GenerateDashboardCmd;
import ml.kalanblowso.reporting.application.port.in.ExportReportUseCase;
import ml.kalanblowso.reporting.application.port.in.GenerateDashboardUseCase;
import ml.kalanblowso.reporting.application.service.UnauthorizedExportException;
import ml.kalanblowso.reporting.domain.dto.DashboardDto;
import ml.kalanblowso.reporting.domain.vo.ReportId;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/dashboards")
public class ReportingController {

    private final ReportingFacade reportingFacade;
    private final GenerateDashboardUseCase generateDashboardUseCase;
    private final ExportReportUseCase exportReportUseCase;

    public ReportingController(ReportingFacade reportingFacade,
                               GenerateDashboardUseCase generateDashboardUseCase,
                               ExportReportUseCase exportReportUseCase) {
        this.reportingFacade = reportingFacade;
        this.generateDashboardUseCase = generateDashboardUseCase;
        this.exportReportUseCase = exportReportUseCase;
    }

    @GetMapping("/establishment")
    public ResponseEntity<DashboardDto> getEstablishmentDashboard(@RequestParam String establishment) {
        return toResponse(reportingFacade.findDashboard(establishment));
    }

    @GetMapping("/group")
    public ResponseEntity<DashboardDto> getGroupDashboard(@RequestParam String group) {
        return toResponse(reportingFacade.findGroupDashboard(group));
    }

    @GetMapping("/authority")
    public ResponseEntity<DashboardDto> getAuthorityDashboard(@RequestParam String authority) {
        return toResponse(reportingFacade.findAuthorityDashboard(authority));
    }

    @PostMapping("/generate")
    public ResponseEntity<ReportId> generate(@RequestBody GenerateDashboardCmd cmd) {
        return ResponseEntity.status(HttpStatus.CREATED).body(generateDashboardUseCase.generate(cmd));
    }

    @PostMapping(value = "/export", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> export(@RequestBody ExportReportCmd cmd) {
        try {
            return ResponseEntity.ok(exportReportUseCase.export(cmd));
        } catch (UnauthorizedExportException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    private ResponseEntity<DashboardDto> toResponse(Optional<ml.kalanblowso.reporting.api.DashboardView> view) {
        return view.map(v -> ResponseEntity.ok(DashboardMapper.INSTANCE.toDto(v)))
                .orElse(ResponseEntity.notFound().build());
    }
}
