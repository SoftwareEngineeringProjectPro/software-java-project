package com.lumiere.restaurant.domain.dao.impl;

import com.lumiere.restaurant.domain.dao.UserDao;
import com.lumiere.restaurant.domain.entity.User;
import com.lumiere.restaurant.domain.enums.UserRole;
import com.lumiere.restaurant.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO implementation for {@link User} — delegates all calls to {@link UserRepository}.
 *
 * <p>This class is the only point that directly depends on the JPA repository.
 * All service classes depend on the {@link UserDao} interface, not this class directly,
 * applying the Dependency Inversion Principle.
 */
@Component
public class UserDaoImpl implements UserDao {

    private final UserRepository userRepository;

    public UserDaoImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public List<User> findByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    @Override
    public List<User> findActiveUsers() {
        return userRepository.findByActiveTrue();
    }

    @Override
    public void delete(UUID id) {
        userRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
