package com.homefood.offer.service;

import com.homefood.offer.entity.Offer;
import com.homefood.offer.repository.OfferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferRepository offerRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Transactional(readOnly = true)
    public Map<String, Object> validateAndCalculateDiscount(String promoCode, UUID orderId,
                                                             UUID userId, BigDecimal orderAmount) {
        LocalDateTime now = LocalDateTime.now();

        Offer offer = offerRepository.findByPromoCodeAndIsActiveTrueAndValidFromBeforeAndValidToAfter(promoCode, now, now)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired promo code: " + promoCode));

        if (offer.getUsageLimit() > 0 && offer.getCurrentUsageCount() >= offer.getUsageLimit()) {
            throw new IllegalArgumentException("Promo code usage limit reached");
        }

        // Check per-user usage
        String userUsageKey = "offer:" + offer.getId() + ":user:" + userId;
        String usageStr = redisTemplate.opsForValue().get(userUsageKey);
        int userUsage = usageStr != null ? Integer.parseInt(usageStr) : 0;
        if (offer.getUsageLimitPerUser() > 0 && userUsage >= offer.getUsageLimitPerUser()) {
            throw new IllegalArgumentException("Promo code already used maximum times by this user");
        }

        if (offer.getMinOrderAmount() != null && orderAmount.compareTo(offer.getMinOrderAmount()) < 0) {
            throw new IllegalArgumentException("Minimum order amount is ₹" + offer.getMinOrderAmount());
        }

        BigDecimal discount = calculateDiscount(offer, orderAmount);
        boolean isFreeFood = offer.isFreeFood();

        return Map.of(
                "offerId", offer.getId(),
                "promoCode", promoCode,
                "discountAmount", discount,
                "isFreeFood", isFreeFood,
                "finalAmount", isFreeFood ? BigDecimal.ZERO : orderAmount.subtract(discount)
        );
    }

    @Transactional
    public void applyOffer(String promoCode, UUID orderId, UUID userId, BigDecimal orderAmount) {
        Map<String, Object> result = validateAndCalculateDiscount(promoCode, orderId, userId, orderAmount);
        UUID offerId = (UUID) result.get("offerId");
        BigDecimal discount = (BigDecimal) result.get("discountAmount");

        // Increment usage
        offerRepository.incrementUsage(offerId);

        // Track per-user usage in Redis
        String userUsageKey = "offer:" + offerId + ":user:" + userId;
        redisTemplate.opsForValue().increment(userUsageKey);
        redisTemplate.expire(userUsageKey, 30, TimeUnit.DAYS);

        // Notify order service
        kafkaTemplate.send("offer.applied", orderId.toString(),
                String.format("{\"type\":\"OFFER_APPLIED\",\"orderId\":\"%s\",\"discountAmount\":%.2f,\"isFreeFood\":%s}",
                        orderId, discount, result.get("isFreeFood")));

        log.info("Offer {} applied to order {} - discount: {}", promoCode, orderId, discount);
    }

    @Transactional
    public Offer createOffer(Offer offer) {
        return offerRepository.save(offer);
    }

    public List<Offer> getActiveOffers() {
        LocalDateTime now = LocalDateTime.now();
        return offerRepository.findByIsActiveTrueAndValidFromBeforeAndValidToAfter(now, now);
    }

    private BigDecimal calculateDiscount(Offer offer, BigDecimal amount) {
        if (offer.isFreeFood()) return amount;

        return switch (offer.getOfferType()) {
            case "FLAT_DISCOUNT" -> offer.getDiscountValue().min(amount);
            case "PERCENTAGE" -> {
                BigDecimal pct = amount.multiply(offer.getDiscountValue()).divide(new BigDecimal("100"));
                if (offer.getMaxDiscountAmount() != null) {
                    pct = pct.min(offer.getMaxDiscountAmount());
                }
                yield pct;
            }
            case "FREE_DELIVERY" -> new BigDecimal("30.00"); // standard delivery fee
            default -> BigDecimal.ZERO;
        };
    }
}
