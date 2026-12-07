package kz.nku.shipment.repository;

import kz.nku.shipment.config.AppConfig;

/**
 * Factory: the ONLY place that knows about concrete repository classes.
 * Switching the database = changing "db.type" in application.properties
 * (or choosing it in the start menu). No business code changes.
 */
public final class RepositoryFactory {

    private RepositoryFactory() {
    }

    public static ShipmentRepository create(String type, AppConfig config) {
        return switch (type.trim().toLowerCase()) {
            case "postgres", "postgresql" -> new PostgresShipmentRepository(
                    config.get("postgres.url"),
                    config.get("postgres.user"),
                    config.get("postgres.password"));
            case "mongo", "mongodb" -> new MongoShipmentRepository(
                    config.get("mongo.uri"),
                    config.get("mongo.database"));
            default -> throw new IllegalArgumentException(
                    "Unknown db.type '" + type + "'. Use 'postgres' or 'mongo'.");
        };
    }
}
