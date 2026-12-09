'use strict';
/* appointments.js — My Appointments page */

let allAppointments = [];

document.addEventListener('DOMContentLoaded', async () => {
  const patient = Session.require();
  if (!patient) return;

  document.getElementById('logout-btn').addEventListener('click', () => {
    Session.clear();
    window.location.href = 'index.html';
  });

  document.getElementById('filter-status').addEventListener('change', renderFiltered);
  document.getElementById('refresh-btn').addEventListener('click', () => loadAppointments(patient));

  await loadAppointments(patient);
});

async function loadAppointments(patient) {
  const spinner   = document.getElementById('spinner');
  const tableCard = document.getElementById('table-card');
  const emptyEl   = document.getElementById('empty-state');
  const alertEl   = document.getElementById('alert');

  spinner.style.display = 'flex';
  tableCard.style.display = 'none';
  emptyEl.style.display = 'none';
  hideAlert(alertEl);

  const { ok, data, error } = await apiGet(API.appointmentsByPatient(patient.id));
  spinner.style.display = 'none';

  if (!ok) {
    showAlert(alertEl, error || 'Failed to load appointments.', 'danger');
    return;
  }

  allAppointments = Array.isArray(data) ? data : [];
  renderFiltered();
}

function renderFiltered() {
  const status    = document.getElementById('filter-status').value;
  const tableCard = document.getElementById('table-card');
  const emptyEl   = document.getElementById('empty-state');
  const tbody     = document.getElementById('appt-tbody');
  const countEl   = document.getElementById('appt-count');

  const filtered = status
    ? allAppointments.filter(a => a.status === status)
    : allAppointments;

  // Sort: upcoming first (by date desc), then by time
  filtered.sort((a, b) => {
    const dateCompare = new Date(b.appointmentDate) - new Date(a.appointmentDate);
    if (dateCompare !== 0) return dateCompare;
    return (a.appointmentTime || '').localeCompare(b.appointmentTime || '');
  });

  if (filtered.length === 0) {
    tableCard.style.display = 'none';
    emptyEl.style.display   = 'block';
    return;
  }

  tableCard.style.display = 'block';
  emptyEl.style.display   = 'none';
  countEl.textContent = `${filtered.length} appointment${filtered.length !== 1 ? 's' : ''}`;

  tbody.innerHTML = filtered.map((a, i) => `
    <tr>
      <td><strong>${i + 1}</strong></td>

      <td>${formatDate(a.appointmentDate)}</td>

      <td>${formatTime(a.appointmentTime)}</td>

      <td>
        <strong>${esc(a.doctorName || '—')}</strong>
      </td>

      <td>
        <span class="text-muted">
          ${esc(a.doctorSpecialization || '—')}
        </span>
      </td>

      <td>
        ${a.reason
          ? esc(a.reason).substring(0, 40) +
            (a.reason.length > 40 ? '…' : '')
          : '—'}
      </td>

      <td>
        ${statusBadge(a.status)}
      </td>

      <td>
        ${a.status === 'BOOKED'
          ? `<button
               class="btn btn-danger btn-sm"
               onclick="cancelAppointment(${a.appointmentId})">
               Cancel
             </button>`
          : '—'}
      </td>
    </tr>
  `).join('');
}


// ---------------------------------------------------------------
// Cancel Appointment
// ---------------------------------------------------------------

async function cancelAppointment(appointmentId) {

  const confirmCancel = confirm(
    'Are you sure you want to cancel this appointment?'
  );

  if (!confirmCancel) {
    return;
  }

  const result = await apiPut(
    `${API.bookAppointment}/${appointmentId}/cancel`,
    {}
  );

  if (!result.ok) {
    showAlert(
      document.getElementById('alert'),
      result.error || 'Failed to cancel appointment.',
      'danger'
    );
    return;
  }

  showToast('Appointment cancelled successfully.', 'success');

  const patient = Session.get();

  if (patient) {
    await loadAppointments(patient);
  }
}


function esc(s) {
  return String(s || '')
    .replace(/&/g,'&amp;')
    .replace(/</g,'&lt;')
    .replace(/>/g,'&gt;');
}