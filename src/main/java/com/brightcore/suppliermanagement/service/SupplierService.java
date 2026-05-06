package com.brightcore.suppliermanagement.service;

import com.brightcore.suppliermanagement.dto.SupplierDto;

public interface SupplierService {

    /**
     * Add a new supplier.
     *
     * @param request DTO containing supplier details
     * @return the created supplier as a response DTO
     */
    SupplierDto.Response addSupplier(SupplierDto.Request request);

    /**
     * Update an existing supplier by ID.
     *
     * @param id      the supplier's primary key
     * @param request DTO with updated fields
     * @return the updated supplier as a response DTO
     */
    SupplierDto.Response updateSupplier(Long id, SupplierDto.Request request);

    /**
     * Retrieve a supplier by ID.
     *
     * @param id the supplier's primary key
     * @return the supplier as a response DTO
     */
    SupplierDto.Response getSupplierById(Long id);

    /**
     * Delete a supplier by ID.
     *
     * @param id the supplier's primary key
     */
    void deleteSupplier(Long id);
}
