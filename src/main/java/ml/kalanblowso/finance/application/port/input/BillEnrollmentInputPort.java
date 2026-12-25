package ml.kalanblowso.finance.application.port.input;

import ml.kalanblowso.finance.application.command.CreateInvoiceCmd;
import ml.kalanblowso.finance.application.port.output.InvoiceRepository;
import ml.kalanblowso.finance.application.usecases.BillEnrollmentUseCase;
import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.vo.InvoiceId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Service
@Transactional
public class BillEnrollmentInputPort implements BillEnrollmentUseCase {

    private final InvoiceRepository invoiceRepository;

    public BillEnrollmentInputPort(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public InvoiceId bill(CreateInvoiceCmd cmd) {
        Invoice invoice = new Invoice(
                new InvoiceId(UUID.randomUUID()), cmd.learnerId(), cmd.amount(),
                InvoiceStatus.EMIS, LocalDate.now(ZoneId.systemDefault())
        );
        invoiceRepository.save(invoice);
        return invoice.id();
    }
}
