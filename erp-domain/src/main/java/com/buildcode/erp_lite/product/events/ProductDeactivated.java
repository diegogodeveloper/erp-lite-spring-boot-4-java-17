package com.buildcode.erp_lite.product.events;


import com.buildcode.erp_lite.common.DomainEvent;
import com.buildcode.erp_lite.product.ProductId;

import java.time.Instant;

/**
 * Emitted when product is deactivated.
 * TRIGGERS sync to MongoDB.
 *
 * @param productId the product identifier
 * @param timestamp the event timestamp
 */
public record ProductDeactivated(
        ProductId productId,
        Instant timestamp
) implements DomainEvent {
}
