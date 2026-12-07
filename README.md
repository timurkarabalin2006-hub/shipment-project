# Shipment in an E-Commerce System

Creative exam project, discipline **Information and Communication Technologies**
Student: **Karabalin Timur Maratovich** · NpLC «Manash Kozybayev North Kazakhstan University»

The project manages **shipments** (deliveries of customer orders) and has two parts:

| Part | Technology | What it shows |
|---|---|---|
| `java-app/` | Java 17, Maven, JDBC, MongoDB Java Driver | OOP + **Repository Pattern**: one interface, two implementations (PostgreSQL and MongoDB), switchable without changing business logic |
| `web-app/` | Node.js, Express, PostgreSQL, HTML/CSS/JS | REST API `/items` + web interface for CRUD |

## Entity: Shipment

| Field | Type | Description |
|---|---|---|
| `id` | long | Unique identifier (generated) |
| `orderId` | long | Order this shipment belongs to |
| `trackingNumber` | string, unique | Carrier tracking code, e.g. `KZP-000001` |
| `carrier` | string | Delivery company (Kazpost, CDEK, DHL …) |
| `destinationAddress` | string | Delivery address |
| `status` | enum | `PENDING`, `SHIPPED`, `IN_TRANSIT`, `DELIVERED`, `CANCELLED` |
| `weightKg` | decimal > 0 | Parcel weight |
| `shippingDate` | date | Date the parcel was sent |

## Project structure

```
shipment-project/
├── java-app/                      Java console application (Maven)
│   ├── pom.xml
│   └── src/main/java/kz/nku/shipment/
│       ├── Main.java                         console menu (client)
│       ├── model/Shipment.java               entity
│       ├── model/ShipmentStatus.java         enum
│       ├── repository/ShipmentRepository.java       «interface»
│       ├── repository/PostgresShipmentRepository.java
│       ├── repository/MongoShipmentRepository.java
│       ├── repository/RepositoryFactory.java        picks the implementation
│       ├── repository/RepositoryException.java
│       ├── service/ShipmentService.java      business logic (uses only the interface)
│       └── config/AppConfig.java             reads application.properties
├── web-app/                       Node.js web application
│   ├── server.js                  Express server
│   ├── src/db.js                  PostgreSQL pool
│   ├── src/shipmentRepository.js  SQL queries
│   ├── src/validation.js          input validation
│   ├── src/itemsRouter.js         REST endpoints /items
│   └── public/                    index.html, style.css, app.js
├── database/
│   ├── postgres-init.sql          table + sample data
│   └── mongo-init.js              collection + sample data
├── docs/                          UML diagrams, screenshots
└── docker-compose.yml             optional: both databases in Docker
```

## 1. Install (once)

- **Java JDK 17+** and **Maven** (or IntelliJ IDEA, which has Maven built in)
- **Node.js 20+**
- **PostgreSQL 16** (user `postgres`, password `postgres`)
- **MongoDB 7** (Community Server) + **mongosh**
- Or instead of installing both databases: **Docker Desktop** → `docker compose up -d`

## 2. Create the databases

PostgreSQL:
```bash
psql -U postgres -c "CREATE DATABASE shipment_db;"
psql -U postgres -d shipment_db -f database/postgres-init.sql
```

MongoDB:
```bash
mongosh database/mongo-init.js
```

If your PostgreSQL password is not `postgres`, change it in
`java-app/src/main/resources/application.properties` and in `web-app/.env`.

## 3. Run the Java application

```bash
cd java-app
mvn compile exec:java
```

At start-up the app asks: `Storage [postgres/mongo]`. Type `postgres` or `mongo`.
Menu item **7** switches the database while the program is running — the same
`ShipmentService` code works with both, because it only knows the `ShipmentRepository` interface.

In IntelliJ IDEA: *Open* → `java-app/pom.xml` → run `Main`.

## 4. Run the web application

```bash
cd web-app
cp .env.example .env      # Windows: copy .env.example .env
npm install
npm start
```

Open **http://localhost:3000**

### REST API

| Method | URL | Description | Success |
|---|---|---|---|
| GET | `/items` | all shipments | 200 |
| GET | `/items/:id` | one shipment | 200 / 404 |
| POST | `/items` | create (JSON body) | 201 |
| PUT | `/items/:id` | full update | 200 / 404 |
| PATCH | `/items/:id` | partial update, e.g. `{"status":"DELIVERED"}` | 200 / 404 |
| DELETE | `/items/:id` | delete | 204 / 404 |

Errors: `400` validation, `409` duplicate tracking number, `500` server error.

Example:
```bash
curl -X POST http://localhost:3000/items -H "Content-Type: application/json" \
  -d '{"orderId":1005,"trackingNumber":"KZP-000005","carrier":"Kazpost","destinationAddress":"Petropavl, Abay St 1","weightKg":2.5,"shippingDate":"2026-12-06"}'
```

## How the Repository Pattern is applied

```
Main ──► ShipmentService ──► «interface» ShipmentRepository
                                   ▲                ▲
                    PostgresShipmentRepository   MongoShipmentRepository
```

- `ShipmentService` receives a `ShipmentRepository` in its constructor (dependency injection).
- `RepositoryFactory` is the only class that knows the concrete classes.
- To switch the database you change `db.type` in `application.properties`
  (or choose it in the menu). **No business-logic code changes.**
- Database errors are wrapped in `RepositoryException`, so the service never sees
  `SQLException` or `MongoException`.
