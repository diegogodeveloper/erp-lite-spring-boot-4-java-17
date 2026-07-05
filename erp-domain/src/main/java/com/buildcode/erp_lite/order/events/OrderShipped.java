package com.buildcode.erp_lite.order.events;

import com.buildcode.erp_lite.common.DomainEvent;
import com.buildcode.erp_lite.order.OrderId;

import java.time.Instant;

/**
 * Emitted when order transitions CONFIRMED -> SHIPPED.
 *
 * @param orderId   the order identifier
 * @param timestamp the event timestamp
 */
public record OrderShipped(
        OrderId orderId,
        Instant timestamp
) implements DomainEvent {
}
