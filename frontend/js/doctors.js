'use strict';

/* ============================================================
   doctors.js
   Fetch doctors and filter by:

   1. Doctor Name
   2. Area
   3. Hospital Name
   4. Availability
   ============================================================ */

const DOCTORS_URL = 'http://localhost:8080/api/doctors';

let allDoctors = [];


// ============================================================
// PAGE LOAD
// ============================================================

document.addEventListener('DOMContentLoaded', async () => {

  const patient = Session.get();

  const navLinks =
    document.getElementById('nav-links');


  // Logged-in user
  if (patient) {

    navLinks.innerHTML += `
      <button
        class="btn btn-sm btn-outline"
        id="logout-btn">
        Logout
      </button>
    `;

    document
      .getElementById('logout-btn')
      ?.addEventListener('click', () => {

        Session.clear();

        window.location.href = 'index.html';

      });

  }

  // Not logged in
  else {

    navLinks.innerHTML = `
      <a href="index.html">Home</a>
      <a href="doctors.html">Doctors</a>
      <a href="login.html">Login</a>
      <a href="register.html">Register</a>
    `;

  }


  // Load doctors from backend
  await loadDoctors();


  // Doctor name search
  document
    .getElementById('search-input')
    .addEventListener('input', renderFiltered);


  // Area search
  document
    .getElementById('area-input')
    .addEventListener('input', renderFiltered);


  // Hospital search
  document
    .getElementById('hospital-input')
    .addEventListener('input', renderFiltered);


  // Availability filter
  document
    .getElementById('filter-available')
    .addEventListener('change', renderFiltered);


  // Clear all filters
  document
    .getElementById('clear-filters')
    .addEventListener('click', clearFilters);

});


// ============================================================
// LOAD DOCTORS
// ============================================================

async function loadDoctors() {

  const spinner =
    document.getElementById('spinner');

  const alertEl =
    document.getElementById('alert');

  const { ok, data, error } =
    await apiGet(DOCTORS_URL);


  spinner.style.display = 'none';


  if (!ok || !Array.isArray(data)) {

    showAlert(
      alertEl,
      error || 'Unable to load doctors.',
      'danger'
    );

    allDoctors = [];

    renderFiltered();

    return;
  }


  // Store backend doctors
  allDoctors = data;

  hideAlert(alertEl);

  renderFiltered();

}


// ============================================================
// FILTER DOCTORS
// ============================================================

function renderFiltered() {

  const query =
    document
      .getElementById('search-input')
      .value
      .trim()
      .toLowerCase();


  const area =
    document
      .getElementById('area-input')
      .value
      .trim()
      .toLowerCase();


  const hospital =
    document
      .getElementById('hospital-input')
      .value
      .trim()
      .toLowerCase();


  const avail =
    document
      .getElementById('filter-available')
      .value;


  const grid =
    document.getElementById('doctors-grid');


  const countEl =
    document.getElementById('doctor-count');


  // ==========================================================
  // IMPORTANT:
  // ALL filters must match
  // ==========================================================

  const filtered =
    allDoctors.filter(d => {


      // ------------------------------------------------------
      // Doctor Name / Specialization
      // ------------------------------------------------------

      const matchDoctor =
        !query ||

        (d.name || '')
          .toLowerCase()
          .includes(query) ||

        (d.specialization || '')
          .toLowerCase()
          .includes(query);


      // ------------------------------------------------------
      // Area
      // Backend field:
      // hospitalAddress
      // Example:
      // Chennai, Tamil Nadu
      // ------------------------------------------------------

      const matchArea =
        !area ||

        (d.hospitalAddress || '')
          .toLowerCase()
          .includes(area);


      // ------------------------------------------------------
      // Hospital Name
      // ------------------------------------------------------

      const matchHospital =
        !hospital ||

        (d.hospitalName || '')
          .toLowerCase()
          .includes(hospital);


      // ------------------------------------------------------
      // Availability
      // ------------------------------------------------------

      const matchAvailable =
        !avail ||

        String(d.available) === avail;


      // ------------------------------------------------------
      // ALL conditions must be true
      // ------------------------------------------------------

      return (
        matchDoctor &&
        matchArea &&
        matchHospital &&
        matchAvailable
      );

    });


  // ==========================================================
  // COUNT
  // ==========================================================

  countEl.style.display = 'block';

  countEl.textContent =
    `Showing ${filtered.length} of ${allDoctors.length} doctors`;


  // ==========================================================
  // NO RESULT
  // ==========================================================

  if (filtered.length === 0) {

    grid.innerHTML = `
      <div
        class="empty-state"
        style="grid-column:1/-1;">

        <div class="empty-icon">
          🔍
        </div>

        <p>
          No doctors match all selected filters.
        </p>

      </div>
    `;

    return;
  }


  // ==========================================================
  // DISPLAY DOCTORS
  // ==========================================================

  grid.innerHTML = filtered
    .map(d => `

      <div class="doctor-card">

        <!-- Doctor heading -->

        <div
          style="
            display:flex;
            align-items:center;
            gap:.9rem;
          ">

          <div class="doctor-avatar">
            👨‍⚕️
          </div>

          <div>

            <div class="doctor-name">
              ${esc(d.name)}
            </div>

            <div class="doctor-spec">
              ${esc(d.specialization)}
            </div>

          </div>

        </div>


        <!-- Hospital -->

        <div
          class="doctor-dept"
          style="margin-top:.7rem;">

          🏥
          ${esc(d.hospitalName || 'Hospital')}

        </div>


        <!-- Area -->

        <div
          class="text-muted text-sm"
          style="margin-top:.3rem;">

          📍
          ${esc(d.hospitalAddress || 'Location not available')}

        </div>


        <!-- Phone -->

        ${
          d.phone
            ? `
              <div
                class="text-muted text-sm"
                style="margin-top:.3rem;">

                📞 ${esc(d.phone)}

              </div>
            `
            : ''
        }


        <!-- Availability -->

        <div
          style="
            display:flex;
            align-items:center;
            justify-content:space-between;
            margin-top:.7rem;
          ">

          ${
            d.available

              ? `
                <span class="badge badge-success">
                  ✓ Available
                </span>
              `

              : `
                <span class="badge badge-danger">
                  ✗ Unavailable
                </span>
              `
          }

        </div>


        <!-- Book appointment -->

        ${
          d.available

            ? `
              <a
                href="
                  book-appointment.html
                  ?doctorId=${d.id}
                  &doctorName=${encodeURIComponent(d.name)}
                ">

                <button
                  class="btn btn-primary btn-full btn-sm"
                  style="margin-top:.7rem;">

                  📅 Book Appointment

                </button>

              </a>
            `

            : `
              <button
                class="btn btn-full btn-sm"
                disabled
                style="
                  margin-top:.7rem;
                  background:#e9ecef;
                  color:#6c757d;
                ">

                Not Available

              </button>
            `
        }

      </div>

    `)
    .join('');

}


// ============================================================
// CLEAR FILTERS
// ============================================================

function clearFilters() {

  document
    .getElementById('search-input')
    .value = '';


  document
    .getElementById('area-input')
    .value = '';


  document
    .getElementById('hospital-input')
    .value = '';


  document
    .getElementById('filter-available')
    .value = '';


  renderFiltered();

}


// ============================================================
// ESCAPE HTML
// ============================================================

function esc(value) {

  if (!value) {
    return '';
  }

  return String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');

}