package com.lumiere.restaurant.domain.dao;

import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.domain.entity.RestaurantTable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO interface for {@link QrSession} data access operations.
 */
public interface QrSessionDao {

    QrSession save(QrSession session);

    Optional<QrSession> findById(UUID id);

    Optional<QrSession> findByToken(String token);

    Optional<QrSession> findActiveByToken(String token);

    List<QrSession> findActiveByTable(RestaurantTable table);

    List<QrSession> findByTable(RestaurantTable table);

    void delete(UUID id);
}
