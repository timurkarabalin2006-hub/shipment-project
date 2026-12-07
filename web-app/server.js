// Entry point: Express server for the Shipment CRUD web application
require('dotenv').config();
const path = require('path');
const express = require('express');
const { initDatabase } = require('./src/db');
const itemsRouter = require('./src/itemsRouter');

const app = express();
const PORT = Number(process.env.PORT) || 3000;

app.use(express.json());
app.use(express.static(path.join(__dirname, 'public'))); // HTML / CSS / JS frontend
app.use('/items', itemsRouter);                           // REST API

// Unknown API route
app.use((req, res) => res.status(404).json({ error: 'Not found' }));

// Central error handler (bad JSON, DB down, ...)
app.use((err, req, res, next) => {
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ error: 'Request body is not valid JSON' });
  }
  console.error(err);
  res.status(500).json({ error: 'Internal server error' });
});

initDatabase()
  .then(() => {
    app.listen(PORT, () => console.log(`Shipment app running at http://localhost:${PORT}`));
  })
  .catch((err) => {
    console.error('Cannot connect to PostgreSQL:', err.message);
    console.error('Check that PostgreSQL is running and the settings in .env are correct.');
    process.exit(1);
  });
