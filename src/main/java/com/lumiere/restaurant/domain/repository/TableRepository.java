package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link RestaurantTable} entities.
 */
@Repository
public interface TableRepository extends JpaRepository<RestaurantTable, UUID> {

    Optional<RestaurantTable> findByTableNumber(Integer tableNumber);

    List<RestaurantTable> findByStatus(TableStatus status);

    List<RestaurantTable> findAllByOrderByTableNumberAsc();

    long countByStatus(TableStatus status);
}
