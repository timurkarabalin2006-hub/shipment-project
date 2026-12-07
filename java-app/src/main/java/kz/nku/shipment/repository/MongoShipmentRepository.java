package kz.nku.shipment.repository;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import kz.nku.shipment.model.Shipment;
import kz.nku.shipment.model.ShipmentStatus;
import org.bson.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

/**
 * ShipmentRepository implementation that stores data in a MongoDB collection.
 *
 * MongoDB has no auto-increment, so numeric ids come from a "counters"
 * collection. This keeps ids identical in format to the PostgreSQL version.
 */
public class MongoShipmentRepository implements ShipmentRepository {

    private static final String COUNTER_ID = "shipments";

    private final MongoCollection<Document> shipments;
    private final MongoCollection<Document> counters;

    public MongoShipmentRepository(String connectionString, String databaseName) {
        try {
            MongoClient client = MongoClients.create(connectionString);
            MongoDatabase db = client.getDatabase(databaseName);
            this.shipments = db.getCollection("shipments");
            this.counters = db.getCollection("counters");
            // Same rule as the UNIQUE constraint in PostgreSQL
            shipments.createIndex(Indexes.ascending("trackingNumber"), new IndexOptions().unique(true));
        } catch (MongoException e) {
            throw new RepositoryException("Cannot connect to MongoDB: " + e.getMessage(), e);
        }
    }

    private long nextId() {
        Document counter = counters.findOneAndUpdate(
                eq("_id", COUNTER_ID),
                Updates.inc("seq", 1L),
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
        return ((Number) counter.get("seq")).longValue();
    }

    @Override
    public Shipment create(Shipment s) {
        try {
            s.setId(nextId());
            shipments.insertOne(toDocument(s));
            return s;
        } catch (MongoException e) {
            throw new RepositoryException("Insert failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Shipment> findById(long id) {
        try {
            Document doc = shipments.find(eq("_id", id)).first();
            return Optional.ofNullable(doc).map(this::fromDocument);
        } catch (MongoException e) {
            throw new RepositoryException("Find failed: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Shipment> findAll() {
        try {
            List<Shipment> result = new ArrayList<>();
            for (Document doc : shipments.find().sort(Sorts.ascending("_id"))) {
                result.add(fromDocument(doc));
            }
            return result;
        } catch (MongoException e) {
            throw new RepositoryException("Find failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Shipment s) {
        try {
            return shipments.replaceOne(eq("_id", s.getId()), toDocument(s)).getMatchedCount() > 0;
        } catch (MongoException e) {
            throw new RepositoryException("Update failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        try {
            return shipments.deleteOne(eq("_id", id)).getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new RepositoryException("Delete failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String storageName() {
        return "MongoDB";
    }

    private Document toDocument(Shipment s) {
        return new Document("_id", s.getId())
                .append("orderId", s.getOrderId())
                .append("trackingNumber", s.getTrackingNumber())
                .append("carrier", s.getCarrier())
                .append("destinationAddress", s.getDestinationAddress())
                .append("status", s.getStatus().name())
                .append("weightKg", s.getWeightKg())
                .append("shippingDate", s.getShippingDate().toString()); // ISO yyyy-MM-dd
    }

    private Shipment fromDocument(Document d) {
        return new Shipment(
                ((Number) d.get("_id")).longValue(),
                ((Number) d.get("orderId")).longValue(),
                d.getString("trackingNumber"),
                d.getString("carrier"),
                d.getString("destinationAddress"),
                ShipmentStatus.fromString(d.getString("status")),
                ((Number) d.get("weightKg")).doubleValue(),
                LocalDate.parse(d.getString("shippingDate")));
    }
}
