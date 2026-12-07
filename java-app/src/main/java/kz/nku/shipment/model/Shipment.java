package kz.nku.shipment.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Domain entity: one shipment (delivery) of a customer order.
 * The class knows nothing about databases - persistence is handled by repositories.
 */
public class Shipment {

    private Long id;
    private Long orderId;
    private String trackingNumber;
    private String carrier;
    private String destinationAddress;
    private ShipmentStatus status;
    private double weightKg;
    private LocalDate shippingDate;

    public Shipment() {
    }

    public Shipment(Long id, Long orderId, String trackingNumber, String carrier,
                    String destinationAddress, ShipmentStatus status,
                    double weightKg, LocalDate shippingDate) {
        this.id = id;
        this.orderId = orderId;
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
        this.destinationAddress = destinationAddress;
        this.status = status;
        this.weightKg = weightKg;
        this.shippingDate = shippingDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }

    public String getCarrier() { return carrier; }
    public void setCarrier(String carrier) { this.carrier = carrier; }

    public String getDestinationAddress() { return destinationAddress; }
    public void setDestinationAddress(String destinationAddress) { this.destinationAddress = destinationAddress; }

    public ShipmentStatus getStatus() { return status; }
    public void setStatus(ShipmentStatus status) { this.status = status; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public LocalDate getShippingDate() { return shippingDate; }
    public void setShippingDate(LocalDate shippingDate) { this.shippingDate = shippingDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Shipment other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("#%-4d order=%-6d %-14s %-10s %-11s %6.2f kg  %s  -> %s",
                id, orderId, trackingNumber, carrier, status, weightKg,
                shippingDate, destinationAddress);
    }
}
