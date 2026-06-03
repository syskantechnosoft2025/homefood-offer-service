package com.homefood.offer.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "offers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String promoCode;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private String offerType; // FLAT_DISCOUNT, PERCENTAGE, FREE_FOOD, FREE_DELIVERY

    private BigDecimal discountValue;     // flat amount or percentage
    private BigDecimal maxDiscountAmount; // cap for percentage offers
    private BigDecimal minOrderAmount;    // minimum order to apply

    private boolean isFreeFood;   // entire order free
    private boolean isActive;

    private LocalDateTime validFrom;
    private LocalDateTime validTo;

    private int usageLimit;          // total uses allowed
    private int currentUsageCount;
    private int usageLimitPerUser;   // per-user limit

    private UUID sellerId;            // null = platform-wide

    @CreationTimestamp
    private LocalDateTime createdAt;
}
