// REST API: /items  (an "item" here is one Shipment)
const express = require('express');
const repo = require('./shipmentRepository');
const { validateShipment } = require('./validation');

const router = express.Router();

// Reads :id from the URL and rejects anything that is not a positive integer
function parseId(req, res) {
  const id = Number(req.params.id);
  if (!Number.isInteger(id) || id <= 0) {
    res.status(400).json({ error: 'id must be a positive integer' });
    return null;
  }
  return id;
}

// Turns DB errors into clear HTTP answers
function handleDbError(err, res, next) {
  if (err.code === '23505') {
    return res.status(409).json({ error: 'A shipment with this tracking number already exists' });
  }
  return next(err);
}

// GET /items - list all shipments
router.get('/', async (req, res, next) => {
  try {
    res.json(await repo.findAll());
  } catch (err) {
    next(err);
  }
});

// GET /items/:id - one shipment
router.get('/:id', async (req, res, next) => {
  const id = parseId(req, res);
  if (id === null) return;
  try {
    const shipment = await repo.findById(id);
    if (!shipment) return res.status(404).json({ error: `Shipment #${id} not found` });
    res.json(shipment);
  } catch (err) {
    next(err);
  }
});

// POST /items - create
router.post('/', async (req, res, next) => {
  const { value, errors } = validateShipment(req.body || {});
  if (errors.length) return res.status(400).json({ error: 'Validation failed', details: errors });
  try {
    const created = await repo.create(value);
    res.status(201).location(`/items/${created.id}`).json(created);
  } catch (err) {
    handleDbError(err, res, next);
  }
});

// PUT /items/:id - full update, PATCH /items/:id - partial update
async function updateHandler(req, res, next, partial) {
  const id = parseId(req, res);
  if (id === null) return;
  const { value, errors } = validateShipment(req.body || {}, partial);
  if (errors.length) return res.status(400).json({ error: 'Validation failed', details: errors });
  try {
    const updated = await repo.update(id, value);
    if (!updated) return res.status(404).json({ error: `Shipment #${id} not found` });
    res.json(updated);
  } catch (err) {
    handleDbError(err, res, next);
  }
}
router.put('/:id', (req, res, next) => updateHandler(req, res, next, false));
router.patch('/:id', (req, res, next) => updateHandler(req, res, next, true));

// DELETE /items/:id
router.delete('/:id', async (req, res, next) => {
  const id = parseId(req, res);
  if (id === null) return;
  try {
    const deleted = await repo.remove(id);
    if (!deleted) return res.status(404).json({ error: `Shipment #${id} not found` });
    res.status(204).end();
  } catch (err) {
    next(err);
  }
});

module.exports = router;
