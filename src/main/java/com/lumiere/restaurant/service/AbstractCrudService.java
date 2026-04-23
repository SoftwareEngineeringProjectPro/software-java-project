package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.entity.BaseEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Abstract base class for all CRUD service classes in the Lumière system.
 *
 * <p>Applies the <b>Template Method</b> pattern — common CRUD contracts are defined here,
 * concrete services implement the abstract methods using their specific DAOs.
 * This eliminates duplicate method signatures across UserService, MenuService, etc.
 *
 * @param <T> the entity type extending {@link BaseEntity}
 */
public abstract class AbstractCrudService<T extends BaseEntity> {

    /**
     * Persists or updates the given entity.
     *
     * @param entity the entity to save
     * @return the saved entity (may have generated id/timestamps)
     */
    public abstract T save(T entity);

    /**
     * Finds an entity by its UUID primary key.
     *
     * @param id the entity id
     * @return an Optional containing the entity, or empty if not found
     */
    public abstract Optional<T> findById(UUID id);

    /**
     * Returns all entities of this type.
     *
     * @return list of all entities
     */
    public abstract List<T> findAll();

    /**
     * Deletes the entity with the given id.
     *
     * @param id the entity id to delete
     */
    public abstract void delete(UUID id);

    /**
     * Convenience method: finds by id or throws {@link jakarta.persistence.EntityNotFoundException}.
     *
     * @param id the entity id
     * @return the entity
     * @throws jakarta.persistence.EntityNotFoundException if not found
     */
    public T findByIdOrThrow(UUID id) {
        return findById(id).orElseThrow(() ->
                new jakarta.persistence.EntityNotFoundException(
                        getClass().getSimpleName().replace("Service", "") + " not found: " + id));
    }
}
