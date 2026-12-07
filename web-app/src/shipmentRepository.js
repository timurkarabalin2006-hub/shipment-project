// Data-access layer: all SQL for the shipments table lives here.
// Queries are parameterized ($1, $2, ...) to prevent SQL injection.
const { pool } = require('./db');

const SELECT = `
  SELECT id, order_id, tracking_number, carrier, destination_address,
         status, weight_kg, to_char(shipping_date, 'YYYY-MM-DD') AS shipping_date
  FROM shipments`;

// Converts a DB row (snake_case) into the JSON shape used by the API (camelCase)
function toApi(row) {
  return {
    id: Number(row.id),
    orderId: Number(row.order_id),
    trackingNumber: row.tracking_number,
    carrier: row.carrier,
    destinationAddress: row.destination_address,
    status: row.status,
    weightKg: Number(row.weight_kg),
    shippingDate: row.shipping_date,
  };
}

async function findAll() {
  const { rows } = await pool.query(`${SELECT} ORDER BY id`);
  return rows.map(toApi);
}

async function findById(id) {
  const { rows } = await pool.query(`${SELECT} WHERE id = $1`, [id]);
  return rows[0] ? toApi(rows[0]) : null;
}

async function create(s) {
  const { rows } = await pool.query(
    `INSERT INTO shipments (order_id, tracking_number, carrier, destination_address,
                            status, weight_kg, shipping_date)
     VALUES ($1, $2, $3, $4, $5, $6, $7) RETURNING id`,
    [s.orderId, s.trackingNumber, s.carrier, s.destinationAddress, s.status, s.weightKg, s.shippingDate]
  );
  return findById(rows[0].id);
}

// Updates only the fields present in 'fields' (works for both PUT and PATCH)
async function update(id, fields) {
  const columns = {
    orderId: 'order_id',
    trackingNumber: 'tracking_number',
    carrier: 'carrier',
    destinationAddress: 'destination_address',
    status: 'status',
    weightKg: 'weight_kg',
    shippingDate: 'shipping_date',
  };
  const sets = [];
  const values = [];
  for (const [key, column] of Object.entries(columns)) {
    if (fields[key] !== undefined) {
      values.push(fields[key]);
      sets.push(`${column} = $${values.length}`);
    }
  }
  if (sets.length === 0) return findById(id);

  values.push(id);
  const result = await pool.query(
    `UPDATE shipments SET ${sets.join(', ')} WHERE id = $${values.length}`,
    values
  );
  return result.rowCount > 0 ? findById(id) : null;
}

async function remove(id) {
  const result = await pool.query('DELETE FROM shipments WHERE id = $1', [id]);
  return result.rowCount > 0;
}

module.exports = { findAll, findById, create, update, remove };
