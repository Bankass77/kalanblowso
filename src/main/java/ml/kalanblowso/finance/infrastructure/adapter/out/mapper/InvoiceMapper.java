package ml.kalanblowso.finance.infrastructure.adapter.out.mapper;

import ml.kalanblowso.finance.api.InvoiceView;
import ml.kalanblowso.finance.domain.model.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface InvoiceMapper {

    InvoiceMapper INSTANCE = Mappers.getMapper(InvoiceMapper.class);

    InvoiceView toView(Invoice domaine);
}
