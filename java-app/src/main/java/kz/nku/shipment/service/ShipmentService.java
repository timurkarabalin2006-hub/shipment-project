package kz.nku.shipment.service;

import kz.nku.shipment.model.Shipment;
import kz.nku.shipment.model.ShipmentStatus;
import kz.nku.shipment.repository.ShipmentRepository;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Business logic for shipments.
 *
 * Depends ONLY on the ShipmentRepository interface (Dependency Inversion).
 * The same code works with PostgreSQL or MongoDB - which one is decided
 * by the object passed to the constructor (polymorphism).
 */
public class ShipmentService {

    private final ShipmentRepository repository;

    public ShipmentService(ShipmentRepository repository) {
        this.repository = repository;
    }

    public Shipment create(Shipment shipment) {
        validate(shipment);
        if (shipment.getStatus() == null) {
            shipment.setStatus(ShipmentStatus.PENDING);
        }
        return repository.create(shipment);
    }

    public Shipment getById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Shipment #" + id + " not found"));
    }

    public List<Shipment> getAll() {
        return repository.findAll();
    }

    public Shipment update(Shipment shipment) {
        validate(shipment);
        Shipment current = getById(shipment.getId());
        checkTransition(current.getStatus(), shipment.getStatus());
        repository.update(shipment);
        return shipment;
    }

    /** Convenience operation used by couriers: change only the status. */
    public Shipment changeStatus(long id, ShipmentStatus newStatus) {
        Shipment shipment = getById(id);
        checkTransition(shipment.getStatus(), newStatus);
        shipment.setStatus(newStatus);
        repository.update(shipment);
        return shipment;
    }

    public void delete(long id) {
        if (!repository.deleteById(id)) {
            throw new NoSuchElementException("Shipment #" + id + " not found");
        }
    }

    public String storageName() {
        return repository.storageName();
    }

    private void validate(Shipment s) {
        if (s.getOrderId() == null || s.getOrderId() <= 0) {
            throw new IllegalArgumentException("Order id must be a positive number");
        }
        if (isBlank(s.getTrackingNumber())) {
            throw new IllegalArgumentException("Tracking number is required");
        }
        if (isBlank(s.getCarrier())) {
            throw new IllegalArgumentException("Carrier is required");
        }
        if (isBlank(s.getDestinationAddress())) {
            throw new IllegalArgumentException("Destination address is required");
        }
        if (s.getWeightKg() <= 0) {
            throw new IllegalArgumentException("Weight must be greater than 0");
        }
        if (s.getShippingDate() == null) {
            throw new IllegalArgumentException("Shipping date is required");
        }
    }

    /** A delivered or cancelled shipment is final and cannot change status. */
    private void checkTransition(ShipmentStatus from, ShipmentStatus to) {
        boolean finalState = from == ShipmentStatus.DELIVERED || from == ShipmentStatus.CANCELLED;
        if (finalState && from != to) {
            throw new IllegalStateException("Shipment is already " + from + " and cannot become " + to);
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
