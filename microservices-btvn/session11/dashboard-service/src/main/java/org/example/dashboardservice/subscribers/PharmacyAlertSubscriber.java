package org.example.dashboardservice.subscribers;

import org.example.dashboardservice.models.dto.events.PharmacyAlert;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class PharmacyAlertSubscriber {
    private final ObjectMapper objectMapper;

    public void onMessage(String message) {
        PharmacyAlert alert = objectMapper.readValue(message, PharmacyAlert.class);
        System.out.println("============ PHARMACY DASHBOARD ============");
        System.out.println("Loại thông báo : " + alert.type());
        System.out.println("Nội dung       : " + alert.message());
        System.out.println("============================================");
    }
}
