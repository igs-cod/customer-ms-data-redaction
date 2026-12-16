package br.edu.catolica.customer_ms.dto;

import br.edu.catolica.customer_ms.utils.Redactor;
import lombok.Builder;

import java.util.List;

@Builder
public record OrderCreatedEventDTO(
        Long sellerId,
        Long customerId,
        String orderCode,
        String customerName,
        String customerEmail,
        List<ItemRequestDTO> items
) {

    @Override
    public String toString() {
        return "OrderCreatedEventDTO[sellerId=" + sellerId
                + ", customerId=" + customerId
                + ", orderCode=" + orderCode
                + ", customerName=***, customerEmail=" + Redactor.email(customerEmail)
                + ", items=" + items + "]";
    }
}
