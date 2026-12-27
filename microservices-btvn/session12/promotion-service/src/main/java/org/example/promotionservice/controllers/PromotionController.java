package org.example.promotionservice.controllers;

import org.example.promotionservice.models.dto.requests.PromotionRequestDTO;
import org.example.promotionservice.models.dto.responses.PromotionResponseDTO;
import org.example.promotionservice.publishers.PromotionPublisher;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
public class PromotionController {
    private final PromotionPublisher promotionPublisher;

    @PostMapping("/notify")
    public ResponseEntity<PromotionResponseDTO> notifyChange(@Valid @RequestBody PromotionRequestDTO request) {
        Long receivers = promotionPublisher.publish(request.productId());
        return ResponseEntity.ok(new PromotionResponseDTO(
                PromotionPublisher.PROMOTION_UPDATES,
                request.productId(),
                receivers,
                "Đã thông báo thay đổi khuyến mãi cho sản phẩm " + request.productId()
        ));
    }

}
