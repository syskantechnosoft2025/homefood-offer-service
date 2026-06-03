package com.homefood.offer;

import com.homefood.offer.repository.OfferRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class OfferServiceApplicationTest {

    @Mock
    OfferRepository offerRepository;

    @Test
    void contextLoads() {
        assertThat(offerRepository).isNotNull();
    }
}
