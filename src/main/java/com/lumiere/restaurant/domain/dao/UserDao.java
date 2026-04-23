package com.lumiere.restaurant.domain.dao;

import com.lumiere.restaurant.domain.entity.User;
import com.lumiere.restaurant.domain.enums.UserRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO interface for {@link User} data access operations.
 *
 * <p>Services depend on this interface (not the JPA repository directly),
 * applying the Dependency Inversion Principle. The implementation
 * ({@code UserDaoImpl}) delegates to {@code UserRepository}.
 */
public interface UserDao {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    List<User> findByRole(UserRole role);

    List<User> findActiveUsers();

    void delete(UUID id);

    boolean existsByEmail(String email);
}
