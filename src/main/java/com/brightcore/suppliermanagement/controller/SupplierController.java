package com.brightcore.suppliermanagement.controller;

import com.brightcore.suppliermanagement.dto.SupplierDto;
import com.brightcore.suppliermanagement.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Supplier Management", description = "CRUD operations for suppliers with Kafka event publishing")
@SecurityRequirement(name = "basicAuth")
public class SupplierController {

    private final SupplierService supplierService;

    //  POST /api/v1/suppliers/add

    @Operation(
        summary = "Add a new supplier",
        description = "Creates a new supplier record and publishes a SUPPLIER_CREATED Kafka event"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Supplier created successfully"),
        @ApiResponse(responseCode = "400", description = "Validation failed",
                     content = @Content(schema = @Schema(implementation = SupplierDto.ApiResponse.class))),
        @ApiResponse(responseCode = "409", description = "Email already exists",
                     content = @Content(schema = @Schema(implementation = SupplierDto.ApiResponse.class)))
    })
    @PostMapping("/add")
    public ResponseEntity<SupplierDto.ApiResponse<SupplierDto.Response>> addSupplier(
            @Valid @RequestBody SupplierDto.Request request) {

        log.info("POST /api/v1/suppliers/add - name={}", request.getName());
        SupplierDto.Response created = supplierService.addSupplier(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SupplierDto.ApiResponse.success("Supplier created successfully", created));
    }

    //  PUT /api/v1/suppliers/update/{id} 

    @Operation(
        summary = "Update an existing supplier",
        description = "Updates the supplier with the given ID and publishes a SUPPLIER_UPDATED Kafka event"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Supplier updated successfully"),
        @ApiResponse(responseCode = "400", description = "Validation failed"),
        @ApiResponse(responseCode = "404", description = "Supplier not found"),
        @ApiResponse(responseCode = "409", description = "Email already in use by another supplier")
    })
    @PutMapping("/update/{id}")
    public ResponseEntity<SupplierDto.ApiResponse<SupplierDto.Response>> updateSupplier(
            @Parameter(description = "Supplier ID", required = true) @PathVariable Long id,
            @Valid @RequestBody SupplierDto.Request request) {

        log.info("PUT /api/v1/suppliers/update/{} - name={}", id, request.getName());
        SupplierDto.Response updated = supplierService.updateSupplier(id, request);

        return ResponseEntity.ok(
                SupplierDto.ApiResponse.success("Supplier updated successfully", updated));
    }

    //  GET /api/v1/suppliers/{id} 

    @Operation(
        summary = "Get a supplier by ID",
        description = "Retrieves supplier details and publishes a SUPPLIER_FETCHED Kafka audit event"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Supplier found"),
        @ApiResponse(responseCode = "404", description = "Supplier not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SupplierDto.ApiResponse<SupplierDto.Response>> getSupplier(
            @Parameter(description = "Supplier ID", required = true) @PathVariable Long id) {

        log.info("GET /api/v1/suppliers/{}", id);
        SupplierDto.Response supplier = supplierService.getSupplierById(id);

        return ResponseEntity.ok(
                SupplierDto.ApiResponse.success("Supplier retrieved successfully", supplier));
    }

    //  DELETE /api/v1/suppliers/delete/{id} 

    @Operation(
        summary = "Delete a supplier",
        description = "Permanently deletes the supplier and publishes a SUPPLIER_DELETED Kafka event"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Supplier deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Supplier not found")
    })
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<SupplierDto.ApiResponse<Void>> deleteSupplier(
            @Parameter(description = "Supplier ID", required = true) @PathVariable Long id) {

        log.info("DELETE /api/v1/suppliers/delete/{}", id);
        supplierService.deleteSupplier(id);

        return ResponseEntity.ok(
                SupplierDto.ApiResponse.success("Supplier deleted successfully", null));
    }
}
