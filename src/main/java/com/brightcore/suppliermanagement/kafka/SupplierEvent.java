package com.brightcore.suppliermanagement.kafka;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierEvent {

    public enum EventType {
        SUPPLIER_CREATED,
        SUPPLIER_UPDATED,
        SUPPLIER_DELETED,
        SUPPLIER_FETCHED
    }

    private String eventId;
    private EventType eventType;
    private Long supplierId;
    private String supplierName;
    private String supplierEmail;
    private String performedBy;
    private LocalDateTime timestamp;
    private String message;
}
