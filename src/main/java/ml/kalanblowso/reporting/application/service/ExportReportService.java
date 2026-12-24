package ml.kalanblowso.reporting.application.service;

import ml.kalanblowso.reporting.application.command.ExportReportCmd;
import ml.kalanblowso.reporting.application.port.in.ExportReportUseCase;
import ml.kalanblowso.reporting.application.port.output.ReportReadModelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.TreeMap;

@Service
public class ExportReportService implements ExportReportUseCase {

    private static final Logger log = LoggerFactory.getLogger(ExportReportService.class);
    private static final String REQUIRED_ROLE = "REPORT_AUDITOR";
    public static final String TABLEAU_DE_BORD_INTROUVABLE = "tableau de bord introuvable";

    private final ReportReadModelRepository reportReadModelRepository;

    public ExportReportService(ReportReadModelRepository reportReadModelRepository) {
        this.reportReadModelRepository = reportReadModelRepository;
    }

    @Override
    public String export(ExportReportCmd cmd, java.util.Set<String> requesterRoles) {
        if (requesterRoles == null || !requesterRoles.contains(REQUIRED_ROLE)) {
            throw new UnauthorizedExportException(
                    "export refuse: le role " + REQUIRED_ROLE + " est requis");
        }
        Map<String, Double> indicators = switch (cmd.kind()) {
            case ESTABLISHMENT -> reportReadModelRepository.findEstablishmentDashboard(cmd.scopeId())
                    .map(d -> d.indicators())
                    .orElseThrow(() -> new IllegalArgumentException(TABLEAU_DE_BORD_INTROUVABLE));
            case GROUP -> reportReadModelRepository.findGroupDashboard(cmd.scopeId())
                    .map(d -> d.indicators())
                    .orElseThrow(() -> new IllegalArgumentException(TABLEAU_DE_BORD_INTROUVABLE));
            case AUTHORITY -> reportReadModelRepository.findAuthorityDashboard(cmd.scopeId())
                    .map(d -> d.indicators())
                    .orElseThrow(() -> new IllegalArgumentException(TABLEAU_DE_BORD_INTROUVABLE));
        };
        log.info("Export reporting {} pour perimetre {} ({} indicateurs)",
                cmd.kind(), cmd.scopeId(), indicators.size());
        StringBuilder csv = new StringBuilder("indicateur;valeur\n");
        new TreeMap<>(indicators).forEach((key, value) ->
                csv.append(key).append(';').append(value).append('\n'));
        return csv.toString();
    }
}
