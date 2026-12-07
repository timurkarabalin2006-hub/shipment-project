// Frontend logic: calls the REST API with fetch() and redraws the page without reloads
const API = '/items';
const FIELDS = ['orderId', 'trackingNumber', 'carrier', 'destinationAddress', 'weightKg', 'shippingDate', 'status'];

const form = document.getElementById('shipment-form');
const idInput = document.getElementById('shipment-id');
const formTitle = document.getElementById('form-title');
const submitBtn = document.getElementById('submit-btn');
const cancelBtn = document.getElementById('cancel-btn');
const tbody = document.getElementById('shipments-body');
const emptyMsg = document.getElementById('empty');
const countEl = document.getElementById('count');
const statusFilter = document.getElementById('status-filter');
const searchInput = document.getElementById('search-id');

let shipments = []; // last data loaded from the server

// ---------- API helper ----------
async function request(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (res.status === 204) return null;
  const data = await res.json();
  if (!res.ok) {
    const details = data.details ? ': ' + data.details.join('; ') : '';
    throw new Error((data.error || 'Request failed') + details);
  }
  return data;
}

// ---------- Rendering ----------
function render() {
  const filter = statusFilter.value;
  const visible = filter ? shipments.filter((s) => s.status === filter) : shipments;

  tbody.innerHTML = '';
  for (const s of visible) {
    const tr = document.createElement('tr');
    if (String(s.id) === idInput.value) tr.classList.add('editing');

    const cells = [
      s.id, s.orderId, s.trackingNumber, s.carrier, s.destinationAddress,
      s.weightKg.toFixed(2) + ' kg', s.shippingDate,
    ];
    cells.forEach((value, i) => {
      const td = document.createElement('td');
      td.textContent = value; // textContent = safe against HTML injection
      if (i === 4) td.className = 'address';
      tr.appendChild(td);
    });

    const statusTd = document.createElement('td');
    const badge = document.createElement('span');
    badge.className = 'badge ' + s.status;
    badge.textContent = s.status.charAt(0) + s.status.slice(1).toLowerCase().replace('_', ' ');
    statusTd.appendChild(badge);
    tr.appendChild(statusTd);

    const actions = document.createElement('td');
    actions.className = 'row-actions';
    actions.append(
      button('Edit', 'btn small', () => startEdit(s)),
      button('Delete', 'btn small danger', () => deleteShipment(s))
    );
    tr.appendChild(actions);
    tbody.appendChild(tr);
  }

  emptyMsg.hidden = visible.length > 0;
  countEl.textContent = `(${visible.length})`;
}

function button(text, className, onClick) {
  const b = document.createElement('button');
  b.type = 'button';
  b.textContent = text;
  b.className = className;
  b.addEventListener('click', onClick);
  return b;
}

// ---------- CRUD ----------
async function loadAll() {
  try {
    shipments = await request(API);
    render();
  } catch (err) {
    toast(err.message, true);
  }
}

async function findById() {
  const id = searchInput.value.trim();
  if (!id) return toast('Enter an ID to search', true);
  try {
    shipments = [await request(`${API}/${id}`)];
    statusFilter.value = '';
    render();
  } catch (err) {
    toast(err.message, true);
  }
}

async function saveShipment(event) {
  event.preventDefault();
  const data = readForm();
  if (!data) return;

  const id = idInput.value;
  try {
    if (id) {
      await request(`${API}/${id}`, { method: 'PUT', body: JSON.stringify(data) });
      toast(`Shipment #${id} updated`);
    } else {
      const created = await request(API, { method: 'POST', body: JSON.stringify(data) });
      toast(`Shipment #${created.id} created`);
    }
    resetForm();
    await loadAll();
  } catch (err) {
    toast(err.message, true);
  }
}

async function deleteShipment(s) {
  if (!confirm(`Delete shipment #${s.id} (${s.trackingNumber})?`)) return;
  try {
    await request(`${API}/${s.id}`, { method: 'DELETE' });
    if (idInput.value === String(s.id)) resetForm();
    toast(`Shipment #${s.id} deleted`);
    await loadAll();
  } catch (err) {
    toast(err.message, true);
  }
}

// ---------- Form ----------
function readForm() {
  const data = {};
  let ok = true;
  for (const f of FIELDS) {
    const el = document.getElementById(f);
    el.classList.remove('invalid');
    const v = el.value.trim();
    if (!v || (el.type === 'number' && Number(v) <= 0)) {
      el.classList.add('invalid');
      ok = false;
    }
    data[f] = el.type === 'number' ? Number(v) : v;
  }
  if (!ok) toast('Please fill in all fields correctly', true);
  return ok ? data : null;
}

function startEdit(s) {
  idInput.value = s.id;
  for (const f of FIELDS) document.getElementById(f).value = s[f];
  formTitle.textContent = `Edit shipment #${s.id}`;
  submitBtn.textContent = 'Save changes';
  cancelBtn.hidden = false;
  render();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function resetForm() {
  form.reset();
  idInput.value = '';
  const now = new Date();
  now.setMinutes(now.getMinutes() - now.getTimezoneOffset()); // local date, not UTC
  document.getElementById('shippingDate').value = now.toISOString().slice(0, 10);
  document.querySelectorAll('.invalid').forEach((el) => el.classList.remove('invalid'));
  formTitle.textContent = 'New shipment';
  submitBtn.textContent = 'Create';
  cancelBtn.hidden = true;
  render();
}

// ---------- Notifications ----------
let toastTimer;
function toast(message, isError = false) {
  const el = document.getElementById('toast');
  el.textContent = message;
  el.className = 'toast' + (isError ? ' error' : '');
  el.hidden = false;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => (el.hidden = true), 3500);
}

// ---------- Events ----------
form.addEventListener('submit', saveShipment);
cancelBtn.addEventListener('click', resetForm);
statusFilter.addEventListener('change', render);
document.getElementById('search-btn').addEventListener('click', findById);
searchInput.addEventListener('keydown', (e) => e.key === 'Enter' && findById());
document.getElementById('reload-btn').addEventListener('click', () => {
  searchInput.value = '';
  statusFilter.value = '';
  loadAll();
});

resetForm();
loadAll();
