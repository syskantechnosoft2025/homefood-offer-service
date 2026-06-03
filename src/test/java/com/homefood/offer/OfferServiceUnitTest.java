package com.homefood.offer;

import com.homefood.offer.entity.Offer;
import com.homefood.offer.repository.OfferRepository;
import com.homefood.offer.service.OfferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferServiceUnitTest {

    @Mock OfferRepository offerRepository;
    @Mock RedisTemplate<String, String> redisTemplate;
    @Mock KafkaTemplate<String, String> kafkaTemplate;
    @Mock ValueOperations<String, String> valueOperations;
    @InjectMocks OfferService offerService;

    private Offer activeOffer;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);

        activeOffer = Offer.builder()
            .id(UUID.randomUUID())
            .promoCode("FIRST50")
            .title("50% off")
            .offerType("PERCENTAGE")
            .discountValue(new BigDecimal("50"))
            .maxDiscountAmount(new BigDecimal("100"))
            .minOrderAmount(new BigDecimal("150"))
            .isFreeFood(false)
            .isActive(true)
            .validFrom(LocalDateTime.now().minusDays(1))
            .validTo(LocalDateTime.now().plusDays(30))
            .usageLimit(1000)
            .usageLimitPerUser(3)
            .currentUsageCount(0)
            .build();
    }

    @Test
    void validateAndCalculateDiscount_success() {
        when(offerRepository.findByPromoCodeAndIsActiveTrueAndValidFromBeforeAndValidToAfter(
            eq("FIRST50"), any(), any())).thenReturn(Optional.of(activeOffer));

        var result = offerService.validateAndCalculateDiscount(
            "FIRST50", UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("300"));

        assertThat(result.get("promoCode")).isEqualTo("FIRST50");
        assertThat((BigDecimal) result.get("discountAmount")).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    void validateAndCalculateDiscount_invalidPromo_throwsException() {
        when(offerRepository.findByPromoCodeAndIsActiveTrueAndValidFromBeforeAndValidToAfter(
            eq("INVALID"), any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            offerService.validateAndCalculateDiscount("INVALID", UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("300")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getActiveOffers_returnsList() {
        when(offerRepository.findByIsActiveTrueAndValidFromBeforeAndValidToAfter(any(), any()))
            .thenReturn(List.of(activeOffer));

        var result = offerService.getActiveOffers();
        assertThat(result).hasSize(1);
    }
}
