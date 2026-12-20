package org.example.pharmacyservice.models.dto.responses;

import org.example.pharmacyservice.models.dto.requests.BillItemDTO;

import java.math.BigDecimal;
import java.util.List;

public record BillResponseDTO(
        String branchName,
        List<BillItemDTO> items,
        BigDecimal subtotal,
        BigDecimal vatRate,
        BigDecimal vatAmount,
        BigDecimal total
) {
}
