package com.lumiere.restaurant.domain.entity;

import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.domain.interfaces.Reportable;
import com.lumiere.restaurant.domain.interfaces.StatusManageable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a customer order placed at a table.
 *
 * <p>Implements both {@link StatusManageable} (enforcing PENDING→PREPARING→READY→SERVED flow)
 * and {@link Reportable} (generating order report maps for admin reporting).
 *
 * <p>An order belongs to a {@link QrSession} and a {@link RestaurantTable}.
 * It contains one or more {@link OrderItem}s.
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order extends BaseEntity
        implements StatusManageable<OrderStatus>, Reportable {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private QrSession session;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> items = new ArrayList<>();

    public Order(RestaurantTable table, QrSession session) {
        this.table = table;
        this.session = session;
        this.status = OrderStatus.PENDING;
    }

    /**
     * Validates whether this order can transition to {@code target}.
     * Delegates to the {@link OrderStatus#canTransitionTo(OrderStatus)} enum method.
     */
    @Override
    public boolean canTransitionTo(OrderStatus target) {
        return this.status.canTransitionTo(target);
    }

    /**
     * Generates a report map for this order — used by admin reporting screens.
     *
     * @return ordered key-value pairs describing this order
     */
    @Override
    public Map<String, Object> generateReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("Order ID", getId() != null ? getId().toString().substring(0, 8) + "..." : "N/A");
        report.put("Table", table != null ? "Table #" + table.getTableNumber() : "N/A");
        report.put("Status", status.getDisplayName());
        report.put("Total Amount", totalAmount != null ? "$" + totalAmount : "$0.00");
        report.put("Item Count", items.size());
        report.put("Notes", notes != null ? notes : "-");
        report.put("Created At", getCreatedAt() != null ? getCreatedAt().toString() : "N/A");
        return report;
    }

    /**
     * Convenience method to add an item to this order.
     */
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }
}
