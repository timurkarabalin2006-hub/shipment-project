package kz.nku.shipment.model;

/**
 * Lifecycle states of a shipment in the e-commerce system.
 */
public enum ShipmentStatus {
    PENDING,
    SHIPPED,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED;

    /** Parses a status case-insensitively, e.g. "in_transit" -> IN_TRANSIT. */
    public static ShipmentStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Status must not be empty");
        }
        try {
            return ShipmentStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown status: " + value);
        }
    }
}
