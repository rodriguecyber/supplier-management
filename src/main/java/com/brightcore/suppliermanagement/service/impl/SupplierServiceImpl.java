package com.brightcore.suppliermanagement.service.impl;

import com.brightcore.suppliermanagement.dto.SupplierDto;
import com.brightcore.suppliermanagement.entity.Supplier;
import com.brightcore.suppliermanagement.exception.DuplicateEmailException;
import com.brightcore.suppliermanagement.exception.SupplierNotFoundException;
import com.brightcore.suppliermanagement.kafka.SupplierEvent;
import com.brightcore.suppliermanagement.kafka.SupplierKafkaProducer;
import com.brightcore.suppliermanagement.repository.SupplierRepository;
import com.brightcore.suppliermanagement.service.SupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierKafkaProducer kafkaProducer;

    // Add Supplier

    @Override
    @Transactional
    public SupplierDto.Response addSupplier(SupplierDto.Request request) {
        log.info("Adding new supplier with email: {}", request.getEmail());

        if (supplierRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        Supplier supplier = Supplier.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .contactPerson(request.getContactPerson())
                .status(request.getStatus() != null ? request.getStatus() : Supplier.SupplierStatus.ACTIVE)
                .build();

        Supplier saved = supplierRepository.save(supplier);
        log.info("Supplier created with ID: {}", saved.getId());

        // Publish Kafka event
        kafkaProducer.publishEvent(SupplierEvent.builder()
                .eventType(SupplierEvent.EventType.SUPPLIER_CREATED)
                .supplierId(saved.getId())
                .supplierName(saved.getName())
                .supplierEmail(saved.getEmail())
                .performedBy(getCurrentUser())
                .timestamp(LocalDateTime.now())
                .message("New supplier '" + saved.getName() + "' was created successfully")
                .build());

        return SupplierDto.Response.fromEntity(saved);
    }

    // Update Supplier

    @Override
    @Transactional
    public SupplierDto.Response updateSupplier(Long id, SupplierDto.Request request) {
        log.info("Updating supplier with ID: {}", id);

        Supplier existing = supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));

        // If email is being changed, ensure it's not taken by another supplier
        if (!existing.getEmail().equalsIgnoreCase(request.getEmail())
                && supplierRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setPhone(request.getPhone());
        existing.setAddress(request.getAddress());
        existing.setContactPerson(request.getContactPerson());
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }

        Supplier updated = supplierRepository.save(existing);
        log.info("Supplier updated: ID={}", updated.getId());

        // Publish Kafka event
        kafkaProducer.publishEvent(SupplierEvent.builder()
                .eventType(SupplierEvent.EventType.SUPPLIER_UPDATED)
                .supplierId(updated.getId())
                .supplierName(updated.getName())
                .supplierEmail(updated.getEmail())
                .performedBy(getCurrentUser())
                .timestamp(LocalDateTime.now())
                .message("Supplier '" + updated.getName() + "' (ID: " + id + ") was updated")
                .build());

        return SupplierDto.Response.fromEntity(updated);
    }

    // Get Supplier

    @Override
    @Transactional(readOnly = true)
    public SupplierDto.Response getSupplierById(Long id) {
        log.info("Fetching supplier with ID: {}", id);

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));

        // Publish audit event
        kafkaProducer.publishEvent(SupplierEvent.builder()
                .eventType(SupplierEvent.EventType.SUPPLIER_FETCHED)
                .supplierId(supplier.getId())
                .supplierName(supplier.getName())
                .supplierEmail(supplier.getEmail())
                .performedBy(getCurrentUser())
                .timestamp(LocalDateTime.now())
                .message("Supplier '" + supplier.getName() + "' (ID: " + id + ") was retrieved")
                .build());

        return SupplierDto.Response.fromEntity(supplier);
    }

    // Delete Supplier

    @Override
    @Transactional
    public void deleteSupplier(Long id) {
        log.info("Deleting supplier with ID: {}", id);

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));

        supplierRepository.delete(supplier);
        log.info("Supplier deleted: ID={}", id);

        // Publish Kafka event
        kafkaProducer.publishEvent(SupplierEvent.builder()
                .eventType(SupplierEvent.EventType.SUPPLIER_DELETED)
                .supplierId(id)
                .supplierName(supplier.getName())
                .supplierEmail(supplier.getEmail())
                .performedBy(getCurrentUser())
                .timestamp(LocalDateTime.now())
                .message("Supplier '" + supplier.getName() + "' (ID: " + id + ") was deleted")
                .build());
    }

    // Helpers 
    private String getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.isAuthenticated()) ? auth.getName() : "system";
    }
}
