/* ============================================================
   api.js — Central API configuration and fetch helpers
   All backend URLs live here. Never hard-code them elsewhere.
   ============================================================ */

const API_BASE = 'http://localhost:8080';

const API = {

  // ── Appointments ──────────────────────────────────────────
  bookAppointment: `${API_BASE}/api/appointments`,

  appointmentsByPatient: (id) =>
    `${API_BASE}/api/appointments/patient/${id}`,

  appointmentsByDoctorDate: (doctorId, date) =>
    `${API_BASE}/api/appointments/doctor/${doctorId}/date/${date}`,

  // Hospitals
  hospitals: `${API_BASE}/api/hospitals`,

  doctorsByHospital: (hospitalId) =>
    `${API_BASE}/api/hospitals/${hospitalId}/doctors`,

  // ── Queue ─────────────────────────────────────────────────
  queueByDoctorDate: (doctorId, date) =>
    `${API_BASE}/api/queue/doctor/${doctorId}/date/${date}`,

  queueCurrentToken: (doctorId) =>
    `${API_BASE}/api/queue/doctor/${doctorId}/current`,
};


// ── Session helpers ─────────────────────────────────────────

const Session = {

  save(patient) {
    sessionStorage.setItem(
      'smh_patient',
      JSON.stringify(patient)
    );
  },

  get() {
    try {
      return JSON.parse(
        sessionStorage.getItem('smh_patient')
      );
    } catch {
      return null;
    }
  },

  clear() {
    sessionStorage.removeItem('smh_patient');
  },

  require() {
    const patient = Session.get();

    if (!patient) {
      window.location.href = 'login.html';
      return null;
    }

    return patient;
  }
};


// ── GET request ──────────────────────────────────────────────

async function apiGet(url) {

  try {

    const res = await fetch(url, {
      headers: {
        'Content-Type': 'application/json'
      }
    });

    if (res.status === 204) {
      return {
        ok: true,
        data: null,
        error: null
      };
    }

    const data = await res.json();

    if (!res.ok) {
      return {
        ok: false,
        data: null,
        error: data.message || `Error ${res.status}`
      };
    }

    return {
      ok: true,
      data: data,
      error: null
    };

  } catch (e) {

    console.error('GET error:', e);

    return {
      ok: false,
      data: null,
      error: 'Cannot reach the server. Make sure the backend is running.'
    };
  }
}


// ── POST request ─────────────────────────────────────────────

async function apiPost(url, body) {

  try {

    console.log('POST URL:', url);
    console.log('POST BODY:', body);

    const res = await fetch(url, {
      method: 'POST',

      headers: {
        'Content-Type': 'application/json'
      },

      body: JSON.stringify(body)
    });

    const data = await res.json().catch(() => ({}));

    console.log('SERVER RESPONSE:', res.status, data);

    if (!res.ok) {

      return {
        ok: false,
        data: null,
        error: data.message || `Error ${res.status}`,
        fieldErrors: data.fieldErrors || null
      };
    }

    return {
      ok: true,
      data: data,
      error: null,
      fieldErrors: null
    };

  } catch (e) {

    console.error('POST error:', e);

    return {
      ok: false,
      data: null,
      error: 'Cannot reach the server. Make sure the backend is running.',
      fieldErrors: null
    };
  }
}


// ── PUT request ──────────────────────────────────────────────
// Used for cancelling an appointment

async function apiPut(url, body) {

  try {

    console.log('PUT URL:', url);
    console.log('PUT BODY:', body);

    const res = await fetch(url, {
      method: 'PUT',

      headers: {
        'Content-Type': 'application/json'
      },

      body: JSON.stringify(body)
    });

    const data = await res.json().catch(() => ({}));

    console.log('SERVER RESPONSE:', res.status, data);

    if (!res.ok) {

      return {
        ok: false,
        data: null,
        error: data.message || `Error ${res.status}`
      };
    }

    return {
      ok: true,
      data: data,
      error: null
    };

  } catch (e) {

    console.error('PUT error:', e);

    return {
      ok: false,
      data: null,
      error: 'Cannot reach the server. Make sure the backend is running.'
    };
  }
}


// ── Toast notifications ─────────────────────────────────────

function showToast(message, type = 'info') {

  let container =
    document.getElementById('toast-container');

  if (!container) {

    container = document.createElement('div');

    container.id = 'toast-container';

    document.body.appendChild(container);
  }

  const toast = document.createElement('div');

  toast.className = `toast toast-${type}`;

  toast.textContent = message;

  container.appendChild(toast);

  setTimeout(() => {

    toast.style.opacity = '0';

    toast.style.transition = 'opacity .3s';

    setTimeout(() => toast.remove(), 350);

  }, 3500);
}


// ── Inline alert helper ─────────────────────────────────────

function showAlert(el, message, type = 'danger') {

  if (!el) return;

  el.className = `alert alert-${type}`;

  el.textContent = message;

  el.classList.remove('hidden');
}


function hideAlert(el) {

  if (!el) return;

  el.classList.add('hidden');
}


// ── Date helpers ─────────────────────────────────────────────

function today() {

  return new Date()
    .toISOString()
    .split('T')[0];
}


function formatDate(str) {

  if (!str) return '—';

  const d = new Date(str + 'T00:00:00');

  return d.toLocaleDateString('en-GB', {
    day: '2-digit',
    month: 'short',
    year: 'numeric'
  });
}


function formatTime(str) {

  if (!str) return '—';

  return str.slice(0, 5);
}


// ── Status badge helper ─────────────────────────────────────

function statusBadge(status) {

  const map = {

    BOOKED: 'badge-primary',

    COMPLETED: 'badge-success',

    CANCELLED: 'badge-danger',

    WAITING: 'badge-warning',

    CALLED: 'badge-info',

    IN_PROGRESS: 'badge-primary'
  };

  const cls = map[status] || 'badge-secondary';

  return `<span class="badge ${cls}">${status}</span>`;
}


// ── Navbar active link highlighter ──────────────────────────

function highlightNav() {

  const page =
    location.pathname.split('/').pop() || 'index.html';

  document
    .querySelectorAll('.nav-links a')
    .forEach(a => {

      if (a.getAttribute('href') === page) {
        a.classList.add('active');
      }

    });
}


// ── Mobile hamburger ─────────────────────────────────────────

function initHamburger() {

  const toggle =
    document.querySelector('.nav-toggle');

  const links =
    document.querySelector('.nav-links');

  if (toggle && links) {

    toggle.addEventListener('click', () => {

      links.classList.toggle('open');

    });
  }
}


// ── Page initialization ──────────────────────────────────────

document.addEventListener('DOMContentLoaded', () => {

  highlightNav();

  initHamburger();

});