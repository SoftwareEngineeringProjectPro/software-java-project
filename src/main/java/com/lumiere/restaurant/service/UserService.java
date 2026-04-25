package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.UserDao;
import com.lumiere.restaurant.domain.entity.User;
import com.lumiere.restaurant.domain.enums.UserRole;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Business service for {@link User} management.
 *
 * <p>Extends {@link AbstractCrudService} for common CRUD operations.
 * Handles password encoding and role assignment.
 */
@Service
@Transactional(readOnly = true)
public class UserService extends AbstractCrudService<User> {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User save(User user) {
        return userDao.save(user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userDao.findById(id);
    }

    @Override
    public List<User> findAll() {
        return userDao.findAll();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        userDao.delete(id);
    }

    /**
     * Creates a new staff user with a BCrypt-encoded password.
     *
     * @param name     display name
     * @param email    login email (must be unique)
     * @param password plain-text password (will be encoded)
     * @param role     assigned role
     * @return the saved user
     * @throws IllegalArgumentException if email already exists
     */
    @Transactional
    public User createUser(String name, String email, String password, UserRole role) {
        if (userDao.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }
        User user = new User(name, email, passwordEncoder.encode(password), role);
        return userDao.save(user);
    }

    /**
     * Updates the password for an existing user.
     *
     * @param userId      the user's UUID
     * @param newPassword plain-text new password
     */
    @Transactional
    public void changePassword(UUID userId, String newPassword) {
        User user = findByIdOrThrow(userId);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userDao.save(user);
    }

    /**
     * Soft-deactivates a user (sets active = false).
     */
    @Transactional
    public void deactivate(UUID userId) {
        User user = findByIdOrThrow(userId);
        user.setActive(false);
        userDao.save(user);
    }

    public List<User> findByRole(UserRole role) {
        return userDao.findByRole(role);
    }

    public Optional<User> findByEmail(String email) {
        return userDao.findByEmail(email);
    }

    /**
     * Updates a staff user's profile. Optionally resets the password if {@code newPassword} is non-blank.
     */
    @Transactional
    public User updateUser(UUID userId, String name, String email, UserRole role, String newPassword) {
        User user = findByIdOrThrow(userId);
        if (!user.getEmail().equalsIgnoreCase(email) && userDao.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use: " + email);
        }
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        if (newPassword != null && !newPassword.isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(newPassword));
        }
        return userDao.save(user);
    }

    /** Toggles the active flag for a user. */
    @Transactional
    public User toggleActive(UUID userId) {
        User user = findByIdOrThrow(userId);
        user.setActive(!user.isActive());
        return userDao.save(user);
    }
}
