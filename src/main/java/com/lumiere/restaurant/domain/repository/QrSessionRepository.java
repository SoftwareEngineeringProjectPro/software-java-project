package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link QrSession} entities.
 */
@Repository
public interface QrSessionRepository extends JpaRepository<QrSession, UUID> {

    Optional<QrSession> findBySessionToken(String sessionToken);

    Optional<QrSession> findBySessionTokenAndActiveTrue(String sessionToken);

    List<QrSession> findByTableAndActiveTrue(RestaurantTable table);

    List<QrSession> findByTable(RestaurantTable table);

    @Modifying
    @Query("UPDATE QrSession s SET s.active = false WHERE s.table = :table")
    void deactivateByTable(@Param("table") RestaurantTable table);
}
