package com.lumiere.restaurant.domain.dao.impl;

import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.repository.QrSessionRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO implementation for {@link QrSession} — delegates to {@link QrSessionRepository}.
 */
@Component
public class QrSessionDaoImpl implements QrSessionDao {

    private final QrSessionRepository qrSessionRepository;

    public QrSessionDaoImpl(QrSessionRepository qrSessionRepository) {
        this.qrSessionRepository = qrSessionRepository;
    }

    @Override
    public QrSession save(QrSession session) {
        return qrSessionRepository.save(session);
    }

    @Override
    public Optional<QrSession> findById(UUID id) {
        return qrSessionRepository.findById(id);
    }

    @Override
    public Optional<QrSession> findByToken(String token) {
        return qrSessionRepository.findBySessionToken(token);
    }

    @Override
    public Optional<QrSession> findActiveByToken(String token) {
        return qrSessionRepository.findBySessionTokenAndActiveTrue(token);
    }

    @Override
    public List<QrSession> findActiveByTable(RestaurantTable table) {
        return qrSessionRepository.findByTableAndActiveTrue(table);
    }

    @Override
    public List<QrSession> findByTable(RestaurantTable table) {
        return qrSessionRepository.findByTable(table);
    }

    @Override
    public void delete(UUID id) {
        qrSessionRepository.deleteById(id);
    }
}
