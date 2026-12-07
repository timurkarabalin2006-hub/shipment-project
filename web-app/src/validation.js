// Input validation for shipment requests
const STATUSES = ['PENDING', 'SHIPPED', 'IN_TRANSIT', 'DELIVERED', 'CANCELLED'];

/**
 * Validates request body.
 * partial = false -> all fields required (POST, PUT)
 * partial = true  -> only provided fields are checked (PATCH)
 * Returns { value, errors } where value contains cleaned fields.
 */
function validateShipment(body, partial = false) {
  const errors = [];
  const value = {};
  const has = (key) => body[key] !== undefined && body[key] !== null && body[key] !== '';

  const need = (key, label) => {
    if (!has(key)) {
      if (!partial) errors.push(`${label} is required`);
      return false;
    }
    return true;
  };

  if (need('orderId', 'orderId')) {
    const n = Number(body.orderId);
    if (!Number.isInteger(n) || n <= 0) errors.push('orderId must be a positive integer');
    else value.orderId = n;
  }

  for (const [key, max] of [['trackingNumber', 40], ['carrier', 60], ['destinationAddress', 255]]) {
    if (need(key, key)) {
      const s = String(body[key]).trim();
      if (s.length === 0) errors.push(`${key} must not be empty`);
      else if (s.length > max) errors.push(`${key} must be at most ${max} characters`);
      else value[key] = s;
    }
  }

  if (has('status')) {
    const s = String(body.status).trim().toUpperCase();
    if (!STATUSES.includes(s)) errors.push(`status must be one of ${STATUSES.join(', ')}`);
    else value.status = s;
  } else if (!partial) {
    value.status = 'PENDING';
  }

  if (need('weightKg', 'weightKg')) {
    const w = Number(body.weightKg);
    if (!Number.isFinite(w) || w <= 0) errors.push('weightKg must be a number greater than 0');
    else value.weightKg = w;
  }

  if (need('shippingDate', 'shippingDate')) {
    const d = String(body.shippingDate);
    if (!/^\d{4}-\d{2}-\d{2}$/.test(d) || Number.isNaN(Date.parse(d))) {
      errors.push('shippingDate must be a date in format YYYY-MM-DD');
    } else value.shippingDate = d;
  }

  return { value, errors };
}

module.exports = { validateShipment, STATUSES };
