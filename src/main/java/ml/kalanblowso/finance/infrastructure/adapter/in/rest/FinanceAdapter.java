package ml.kalanblowso.finance.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.finance.api.FinanceFacade;
import ml.kalanblowso.finance.api.InvoiceView;
import ml.kalanblowso.finance.application.command.CreateInvoiceCmd;
import ml.kalanblowso.finance.application.command.RecordPaymentCmd;
import ml.kalanblowso.finance.application.port.output.InvoiceRepository;
import ml.kalanblowso.finance.application.usecases.BillEnrollmentUseCase;
import ml.kalanblowso.finance.application.usecases.RecordPaymentUseCase;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.vo.InvoiceId;
import ml.kalanblowso.finance.infrastructure.adapter.out.mapper.InvoiceMapper;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/{version}/invoices", version = "1")
public class FinanceAdapter implements FinanceFacade {

    private final BillEnrollmentUseCase billEnrollmentUseCase;
    private final RecordPaymentUseCase recordPaymentUseCase;
    private final InvoiceRepository invoiceRepository;

    public FinanceAdapter(BillEnrollmentUseCase billEnrollmentUseCase,
                          RecordPaymentUseCase recordPaymentUseCase,
                          InvoiceRepository invoiceRepository) {
        this.billEnrollmentUseCase = billEnrollmentUseCase;
        this.recordPaymentUseCase = recordPaymentUseCase;
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public Optional<InvoiceView> findInvoice(InvoiceId id) {
        return invoiceRepository.findById(id).map(InvoiceMapper.INSTANCE::toView);
    }

    @Override
    public List<InvoiceView> findUnpaidInvoicesForLearner(UUID learnerId) {
        // Non soldees = EMIS (emises) + PARTIEL (partiellement payees)
        return java.util.stream.Stream.concat(
                        invoiceRepository.findByLearnerAndStatut(learnerId, InvoiceStatus.EMIS).stream(),
                        invoiceRepository.findByLearnerAndStatut(learnerId, InvoiceStatus.PARTIEL).stream())
                .map(InvoiceMapper.INSTANCE::toView)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceView> getInvoice(@PathVariable @NonNull String id) {
        return findInvoice(new InvoiceId(UUID.fromString(id)))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<InvoiceView>> listInvoices(
            @RequestParam(required = false) UUID learner,
            @RequestParam(required = false) String status) {
        if (learner == null) {
            return ResponseEntity.badRequest().build();
        }
        if (status != null && !"UNPAID".equalsIgnoreCase(status)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(findUnpaidInvoicesForLearner(learner));
    }

    @PostMapping
    public ResponseEntity<Void> facturer(@RequestBody @Valid CreateInvoiceCmd cmd) {
        InvoiceId id = billEnrollmentUseCase.bill(cmd);
        return ResponseEntity.created(URI.create("/api/v1/invoices/" + id)).build();
    }

    @PostMapping("/{id}/paiements")
    public ResponseEntity<Void> enregistrerPaiement(@PathVariable @NonNull String id,
                                                    @RequestBody @Valid RecordPaymentCmd cmd) {
        recordPaymentUseCase.enregistrer(cmd);
        return ResponseEntity.ok().build();
    }
}
