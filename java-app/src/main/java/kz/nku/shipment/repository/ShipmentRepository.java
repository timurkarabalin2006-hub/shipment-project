package kz.nku.shipment.repository;

import kz.nku.shipment.model.Shipment;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for Shipment persistence.
 *
 * Business logic depends only on this interface, so the storage
 * (PostgreSQL, MongoDB, ...) can be swapped without changing client code.
 */
public interface ShipmentRepository {

    /** Inserts a new shipment and returns it with the generated id. */
    Shipment create(Shipment shipment);

    Optional<Shipment> findById(long id);

    List<Shipment> findAll();

    /** Updates an existing shipment. Returns false if no record has this id. */
    boolean update(Shipment shipment);

    /** Deletes a shipment. Returns false if no record has this id. */
    boolean deleteById(long id);

    /** Human-readable name of the storage, shown in the UI. */
    String storageName();
}
