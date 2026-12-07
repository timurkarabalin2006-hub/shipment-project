// PostgreSQL connection pool + table creation
const { Pool } = require('pg');

const pool = new Pool({
  host: process.env.PGHOST || 'localhost',
  port: Number(process.env.PGPORT) || 5432,
  user: process.env.PGUSER || 'postgres',
  password: process.env.PGPASSWORD || 'postgres',
  database: process.env.PGDATABASE || 'shipment_db',
});

async function initDatabase() {
  await pool.query(`
    CREATE TABLE IF NOT EXISTS shipments (
      id                  BIGSERIAL PRIMARY KEY,
      order_id            BIGINT        NOT NULL,
      tracking_number     VARCHAR(40)   NOT NULL UNIQUE,
      carrier             VARCHAR(60)   NOT NULL,
      destination_address VARCHAR(255)  NOT NULL,
      status              VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
      weight_kg           NUMERIC(8,2)  NOT NULL CHECK (weight_kg > 0),
      shipping_date       DATE          NOT NULL
    )`);
}

module.exports = { pool, initDatabase };
