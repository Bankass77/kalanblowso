package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.HistoriqueUseCase;
import ml.kalanblowso.organization.domain.vo.Id;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping(value = "/api/{version}/historique", version = "1")
public class HistoriqueAdapter {

    private final HistoriqueUseCase historiqueUseCase;

    public HistoriqueAdapter(HistoriqueUseCase historiqueUseCase) {
        this.historiqueUseCase = historiqueUseCase;
    }

    @GetMapping("/{typeAggregate}/{aggregateId}")
    public ResponseEntity<Object> getHistorique(@PathVariable String typeAggregate, @PathVariable Id aggregateId) {
        Object historique = historiqueUseCase.getHistorique(aggregateId, typeAggregate);
        return ResponseEntity.ok(historique);
    }

    @GetMapping("/{typeAggregate}/{aggregateId}/version")
    public ResponseEntity<Object> getVersionALaDate(@PathVariable String typeAggregate, @PathVariable Id aggregateId,
                                               @RequestParam LocalDate date) {
        Object version = historiqueUseCase.getVersionALaDate(aggregateId, typeAggregate, date);
        return ResponseEntity.ok(version);
    }
}
