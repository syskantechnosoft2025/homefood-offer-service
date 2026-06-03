package com.homefood.offer.repository;

import com.homefood.offer.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OfferRepository extends JpaRepository<Offer, UUID> {

    Optional<Offer> findByPromoCodeAndIsActiveTrueAndValidFromBeforeAndValidToAfter(
            String promoCode, LocalDateTime now1, LocalDateTime now2);

    List<Offer> findByIsActiveTrueAndValidFromBeforeAndValidToAfter(LocalDateTime now1, LocalDateTime now2);

    @Modifying
    @Query("UPDATE Offer o SET o.currentUsageCount = o.currentUsageCount + 1 WHERE o.id = :id")
    void incrementUsage(@Param("id") UUID id);
}
