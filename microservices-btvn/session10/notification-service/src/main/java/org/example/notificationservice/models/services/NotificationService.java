package org.example.notificationservice.models.services;

import org.example.notificationservice.models.events.OrderEvent;

public interface NotificationService {

    void sendInvoice(OrderEvent event);

}
