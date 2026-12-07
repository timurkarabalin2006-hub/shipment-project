package kz.nku.shipment.repository;

import kz.nku.shipment.model.Shipment;
import kz.nku.shipment.model.ShipmentStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ShipmentRepository implementation that stores data in PostgreSQL via JDBC.
 * Uses PreparedStatement everywhere to prevent SQL injection.
 */
public class PostgresShipmentRepository implements ShipmentRepository {

    private static final String COLUMNS =
            "id, order_id, tracking_number, carrier, destination_address, status, weight_kg, shipping_date";

    private final String url;
    private final String user;
    private final String password;

    public PostgresShipmentRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        createTableIfMissing();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private void createTableIfMissing() {
        String sql = """
                CREATE TABLE IF NOT EXISTS shipments (
                    id                  BIGSERIAL PRIMARY KEY,
                    order_id            BIGINT        NOT NULL,
                    tracking_number     VARCHAR(40)   NOT NULL UNIQUE,
                    carrier             VARCHAR(60)   NOT NULL,
                    destination_address VARCHAR(255)  NOT NULL,
                    status              VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
                    weight_kg           NUMERIC(8,2)  NOT NULL CHECK (weight_kg > 0),
                    shipping_date       DATE          NOT NULL
                )""";
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RepositoryException("Cannot connect to PostgreSQL: " + e.getMessage(), e);
        }
    }

    @Override
    public Shipment create(Shipment s) {
        String sql = "INSERT INTO shipments (order_id, tracking_number, carrier, destination_address, "
                + "status, weight_kg, shipping_date) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            fillParameters(ps, s);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setId(rs.getLong("id"));
            }
            return s;
        } catch (SQLException e) {
            throw new RepositoryException("Insert failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Shipment> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM shipments WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Select failed: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Shipment> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM shipments ORDER BY id";
        List<Shipment> result = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("Select failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Shipment s) {
        String sql = "UPDATE shipments SET order_id = ?, tracking_number = ?, carrier = ?, "
                + "destination_address = ?, status = ?, weight_kg = ?, shipping_date = ? WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            fillParameters(ps, s);
            ps.setLong(8, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Update failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM shipments WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Delete failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String storageName() {
        return "PostgreSQL";
    }

    /** Sets parameters 1..7 in the column order used by INSERT and UPDATE. */
    private void fillParameters(PreparedStatement ps, Shipment s) throws SQLException {
        ps.setLong(1, s.getOrderId());
        ps.setString(2, s.getTrackingNumber());
        ps.setString(3, s.getCarrier());
        ps.setString(4, s.getDestinationAddress());
        ps.setString(5, s.getStatus().name());
        ps.setDouble(6, s.getWeightKg());
        ps.setDate(7, Date.valueOf(s.getShippingDate()));
    }

    private Shipment mapRow(ResultSet rs) throws SQLException {
        return new Shipment(
                rs.getLong("id"),
                rs.getLong("order_id"),
                rs.getString("tracking_number"),
                rs.getString("carrier"),
                rs.getString("destination_address"),
                ShipmentStatus.fromString(rs.getString("status")),
                rs.getDouble("weight_kg"),
                rs.getDate("shipping_date").toLocalDate());
    }
}
