package org.example.pharmacyservice.models.dto.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BillRequestDTO(
        @NotEmpty(message = "Hóa đơn phải có ít nhất một loại thuốc")
        List<@Valid BillItemDTO> items
) {
}
