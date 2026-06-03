package com.homefood.offer;

import com.homefood.offer.controller.OfferController;
import com.homefood.offer.entity.Offer;
import com.homefood.offer.service.OfferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferControllerUnitTest {

    @Mock OfferService offerService;
    @InjectMocks OfferController offerController;

    @Test
    void getActiveOffers_returns200() {
        Offer offer = Offer.builder()
            .id(UUID.randomUUID())
            .promoCode("FIRST50")
            .title("50% off")
            .isActive(true)
            .build();
        when(offerService.getActiveOffers()).thenReturn(List.of(offer));

        ResponseEntity<List<Offer>> result = offerController.getActiveOffers();
        assertThat(result.getStatusCode().value()).isEqualTo(200);
        assertThat(result.getBody()).hasSize(1);
    }
}
