// MongoDB collection for the Shipment entity
// Run:  mongosh database/mongo-init.js

const db = connect("mongodb://localhost:27017/shipment_db");

db.shipments.createIndex({ trackingNumber: 1 }, { unique: true });

if (db.shipments.countDocuments() === 0) {
  db.shipments.insertMany([
    { _id: NumberLong(1), orderId: NumberLong(1001), trackingNumber: "KZP-000001", carrier: "Kazpost",
      destinationAddress: "Petropavl, Abay St 12, apt 5", status: "DELIVERED", weightKg: 1.2, shippingDate: "2026-12-01" },
    { _id: NumberLong(2), orderId: NumberLong(1002), trackingNumber: "CDK-000002", carrier: "CDEK",
      destinationAddress: "Astana, Mangilik El Ave 55", status: "IN_TRANSIT", weightKg: 3.75, shippingDate: "2026-12-03" },
    { _id: NumberLong(3), orderId: NumberLong(1003), trackingNumber: "DHL-000003", carrier: "DHL",
      destinationAddress: "Almaty, Al-Farabi Ave 77", status: "SHIPPED", weightKg: 0.85, shippingDate: "2026-12-04" },
    { _id: NumberLong(4), orderId: NumberLong(1004), trackingNumber: "KZP-000004", carrier: "Kazpost",
      destinationAddress: "Kokshetau, Auezov St 140", status: "PENDING", weightKg: 5.1, shippingDate: "2026-12-05" },
  ]);
  // id counter used by the Java MongoShipmentRepository
  db.counters.updateOne({ _id: "shipments" }, { $set: { seq: NumberLong(4) } }, { upsert: true });
}

print("shipments in MongoDB: " + db.shipments.countDocuments());
