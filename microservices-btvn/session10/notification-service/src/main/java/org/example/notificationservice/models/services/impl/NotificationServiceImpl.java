package org.example.notificationservice.models.services.impl;

import org.example.notificationservice.models.events.OrderEvent;
import org.example.notificationservice.models.services.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {

    @Override
    public void sendInvoice(OrderEvent event) {
        log.info("Hóa đơn cho đơn hàng [{}] đã được gửi tới khách hàng (thuốc id={}, số lượng={}, thời gian={})",
                event.orderId(), event.medicineId(), event.quantity(), event.timestamp());
    }
}
