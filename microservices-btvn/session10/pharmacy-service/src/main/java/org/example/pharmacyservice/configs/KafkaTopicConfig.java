package org.example.pharmacyservice.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    public static final String MEDICINE_STOCK_EVENTS = "medicine-stock-events";
    public static final String MEDICINE_PRICE_UPDATES = "medicine-price-updates";
    public static final String PHARMACY_NOTIFICATIONS = "pharmacy-notifications";

    @Bean
    public NewTopic medicineStockEventsTopic() {
        return TopicBuilder.name(MEDICINE_STOCK_EVENTS).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic medicinePriceUpdatesTopic() {
        return TopicBuilder.name(MEDICINE_PRICE_UPDATES).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic pharmacyNotificationsTopic() {
        return TopicBuilder.name(PHARMACY_NOTIFICATIONS).partitions(2).replicas(1).build();
    }

}
