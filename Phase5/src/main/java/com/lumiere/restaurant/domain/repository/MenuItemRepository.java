package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.Category;
import com.lumiere.restaurant.domain.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link MenuItem} entities.
 */
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, UUID> {

    List<MenuItem> findByAvailableTrue();

    List<MenuItem> findByCategory(Category category);

    List<MenuItem> findByCategoryAndAvailableTrue(Category category);

    @Query("SELECT m FROM MenuItem m WHERE m.available = true AND " +
           "(LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<MenuItem> searchAvailableByKeyword(@Param("keyword") String keyword);

    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<MenuItem> searchByName(@Param("keyword") String keyword);

    long countByAvailableTrue();
}
