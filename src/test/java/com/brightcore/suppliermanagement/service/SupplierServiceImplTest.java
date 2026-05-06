package com.brightcore.suppliermanagement.service;

import com.brightcore.suppliermanagement.dto.SupplierDto;
import com.brightcore.suppliermanagement.entity.Supplier;
import com.brightcore.suppliermanagement.exception.DuplicateEmailException;
import com.brightcore.suppliermanagement.exception.SupplierNotFoundException;
import com.brightcore.suppliermanagement.kafka.SupplierEvent;
import com.brightcore.suppliermanagement.kafka.SupplierKafkaProducer;
import com.brightcore.suppliermanagement.repository.SupplierRepository;
import com.brightcore.suppliermanagement.service.impl.SupplierServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierServiceImplTest {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private SupplierKafkaProducer kafkaProducer;

    @InjectMocks
    private SupplierServiceImpl supplierService;

    private Supplier supplier;
    private SupplierDto.Request request;

    @BeforeEach
    void setUp() {
        supplier = Supplier.builder()
                .id(1L)
                .name("Acme Corp")
                .email("acme@example.com")
                .phone("+250780000001")
                .address("KG 123 St, Kigali")
                .contactPerson("Alice")
                .status(Supplier.SupplierStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        request = SupplierDto.Request.builder()
                .name("Acme Corp")
                .email("acme@example.com")
                .phone("+250780000001")
                .address("KG 123 St, Kigali")
                .contactPerson("Alice")
                .status(Supplier.SupplierStatus.ACTIVE)
                .build();
    }

    //  addSupplier 

    @Test
    @DisplayName("addSupplier: should create supplier and publish SUPPLIER_CREATED event")
    void addSupplier_success() {
        when(supplierRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(supplierRepository.save(any(Supplier.class))).thenReturn(supplier);

        SupplierDto.Response response = supplierService.addSupplier(request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Acme Corp");
        assertThat(response.getEmail()).isEqualTo("acme@example.com");

        // Verify Kafka event published with correct type
        ArgumentCaptor<SupplierEvent> eventCaptor = ArgumentCaptor.forClass(SupplierEvent.class);
        verify(kafkaProducer).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getEventType()).isEqualTo(SupplierEvent.EventType.SUPPLIER_CREATED);
    }

    @Test
    @DisplayName("addSupplier: should throw DuplicateEmailException when email exists")
    void addSupplier_duplicateEmail_throwsException() {
        when(supplierRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> supplierService.addSupplier(request))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("acme@example.com");

        verify(supplierRepository, never()).save(any());
        verify(kafkaProducer, never()).publishEvent(any());
    }

    //  updateSupplier  

    @Test
    @DisplayName("updateSupplier: should update supplier and publish SUPPLIER_UPDATED event")
    void updateSupplier_success() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(supplierRepository.save(any(Supplier.class))).thenReturn(supplier);

        SupplierDto.Response response = supplierService.updateSupplier(1L, request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);

        ArgumentCaptor<SupplierEvent> eventCaptor = ArgumentCaptor.forClass(SupplierEvent.class);
        verify(kafkaProducer).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getEventType()).isEqualTo(SupplierEvent.EventType.SUPPLIER_UPDATED);
    }

    @Test
    @DisplayName("updateSupplier: should throw SupplierNotFoundException when supplier not found")
    void updateSupplier_notFound_throwsException() {
        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> supplierService.updateSupplier(99L, request))
                .isInstanceOf(SupplierNotFoundException.class)
                .hasMessageContaining("99");

        verify(kafkaProducer, never()).publishEvent(any());
    }

    // getSupplierById 

    @Test
    @DisplayName("getSupplierById: should return supplier and publish SUPPLIER_FETCHED event")
    void getSupplierById_success() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        SupplierDto.Response response = supplierService.getSupplierById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("acme@example.com");

        ArgumentCaptor<SupplierEvent> eventCaptor = ArgumentCaptor.forClass(SupplierEvent.class);
        verify(kafkaProducer).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getEventType()).isEqualTo(SupplierEvent.EventType.SUPPLIER_FETCHED);
    }

    @Test
    @DisplayName("getSupplierById: should throw SupplierNotFoundException when not found")
    void getSupplierById_notFound_throwsException() {
        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> supplierService.getSupplierById(99L))
                .isInstanceOf(SupplierNotFoundException.class);
    }

    // deleteSupplier

    @Test
    @DisplayName("deleteSupplier: should delete supplier and publish SUPPLIER_DELETED event")
    void deleteSupplier_success() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        doNothing().when(supplierRepository).delete(supplier);

        supplierService.deleteSupplier(1L);

        verify(supplierRepository).delete(supplier);

        ArgumentCaptor<SupplierEvent> eventCaptor = ArgumentCaptor.forClass(SupplierEvent.class);
        verify(kafkaProducer).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getEventType()).isEqualTo(SupplierEvent.EventType.SUPPLIER_DELETED);
    }

    @Test
    @DisplayName("deleteSupplier: should throw SupplierNotFoundException when not found")
    void deleteSupplier_notFound_throwsException() {
        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> supplierService.deleteSupplier(99L))
                .isInstanceOf(SupplierNotFoundException.class);

        verify(supplierRepository, never()).delete(any());
        verify(kafkaProducer, never()).publishEvent(any());
    }
}
