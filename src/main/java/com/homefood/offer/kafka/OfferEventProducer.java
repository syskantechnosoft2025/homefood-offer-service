package com.homefood.offer.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OfferEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void publishOfferApplied(String orderId, String promoCode, double discount) {
        String event = String.format("{\"type\":\"OFFER_APPLIED\",\"orderId\":\"%s\",\"promoCode\":\"%s\",\"discount\":%.2f}",
                orderId, promoCode, discount);
        kafkaTemplate.send("offer.applied", orderId, event);
        log.info("Published offer.applied for order: {}", orderId);
    }
}
