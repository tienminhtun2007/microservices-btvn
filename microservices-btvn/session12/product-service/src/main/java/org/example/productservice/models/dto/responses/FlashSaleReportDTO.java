package org.example.productservice.models.dto.responses;

public record FlashSaleReportDTO(
        int buyers,
        long success,
        long failed,
        Integer remainingStock
) {
}
