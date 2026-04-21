package com.lumiere.restaurant.domain.interfaces;

import java.util.Map;

/**
 * Marks an entity that can generate a structured report of its data.
 *
 * <p>Implemented by {@code Order} to support revenue reporting
 * and audit trails required by the academic project specification.
 */
public interface Reportable {

    /**
     * Generates a key-value map of report fields for this entity.
     * Keys are human-readable labels; values are formatted strings.
     *
     * @return an ordered map of report fields
     */
    Map<String, Object> generateReport();
}
