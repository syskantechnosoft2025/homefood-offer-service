package com.homefood.offer.controller;

import com.homefood.offer.entity.Offer;
import com.homefood.offer.service.OfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/offers")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;

    @GetMapping
    public ResponseEntity<List<Offer>> getActiveOffers() {
        return ResponseEntity.ok(offerService.getActiveOffers());
    }

    @PostMapping
    public ResponseEntity<Offer> createOffer(@RequestBody Offer offer) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offerService.createOffer(offer));
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validatePromo(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestBody Map<String, String> body) {
        String promoCode = body.get("promoCode");
        UUID orderId = UUID.fromString(body.get("orderId"));
        BigDecimal orderAmount = new BigDecimal(body.get("orderAmount"));
        return ResponseEntity.ok(offerService.validateAndCalculateDiscount(promoCode, orderId, userId, orderAmount));
    }

    @PostMapping("/apply")
    public ResponseEntity<Map<String, String>> applyOffer(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestBody Map<String, String> body) {
        offerService.applyOffer(
                body.get("promoCode"),
                UUID.fromString(body.get("orderId")),
                userId,
                new BigDecimal(body.get("orderAmount"))
        );
        return ResponseEntity.ok(Map.of("message", "Offer applied successfully"));
    }
}
