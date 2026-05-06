package com.brightcore.suppliermanagement.dto;

import com.brightcore.suppliermanagement.entity.Supplier;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

public class SupplierDto {

    //  Request DTO (used for POST and PUT) 
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {

        @NotBlank(message = "Supplier name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        private String phone;

        @Size(max = 255, message = "Address must not exceed 255 characters")
        private String address;

        @Size(max = 100, message = "Contact person must not exceed 100 characters")
        private String contactPerson;

        private Supplier.SupplierStatus status;
    }

    //  Response DTO (used for GET responses) 
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {

        private Long id;
        private String name;
        private String email;
        private String phone;
        private String address;
        private String contactPerson;
        private Supplier.SupplierStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        // Static factory - maps Entity → Response DTO
        public static Response fromEntity(Supplier supplier) {
            return Response.builder()
                    .id(supplier.getId())
                    .name(supplier.getName())
                    .email(supplier.getEmail())
                    .phone(supplier.getPhone())
                    .address(supplier.getAddress())
                    .contactPerson(supplier.getContactPerson())
                    .status(supplier.getStatus())
                    .createdAt(supplier.getCreatedAt())
                    .updatedAt(supplier.getUpdatedAt())
                    .build();
        }
    }

    //  API Wrapper (standard envelope for all responses) 
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ApiResponse<T> {

        private boolean success;
        private String message;
        private T data;

        public static <T> ApiResponse<T> success(String message, T data) {
            return ApiResponse.<T>builder()
                    .success(true)
                    .message(message)
                    .data(data)
                    .build();
        }

        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder()
                    .success(false)
                    .message(message)
                    .data(null)
                    .build();
        }
    }
}
