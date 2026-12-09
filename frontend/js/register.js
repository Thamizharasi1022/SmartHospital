'use strict';
/* register.js — Patient registration */

document.addEventListener('DOMContentLoaded', () => {
  if (Session.get()) {
    window.location.href = 'patient-dashboard.html';
    return;
  }

  const form      = document.getElementById('register-form');
  const alertEl   = document.getElementById('alert');
  const submitBtn = document.getElementById('submit-btn');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    hideAlert(alertEl);
    clearErrors();

    const name     = document.getElementById('name').value.trim();
    const email    = document.getElementById('email').value.trim();
    const phone    = document.getElementById('phone').value.trim();
    const dob      = document.getElementById('dob').value;
    const gender   = document.getElementById('gender').value;
    const password = document.getElementById('password').value;
    const confirm  = document.getElementById('confirm-password').value;

    // Validation
    let valid = true;
    if (!name)  { setError('err-name', 'Full name is required.'); valid = false; }
    if (!email) { setError('err-email', 'Email is required.'); valid = false; }
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      setError('err-email', 'Enter a valid email address.'); valid = false;
    }
    if (!phone) { setError('err-phone', 'Phone number is required.'); valid = false; }
    else if (phone.replace(/\D/g, '').length < 7) {
      setError('err-phone', 'Enter a valid phone number.'); valid = false;
    }
    if (!password) { setError('err-password', 'Password is required.'); valid = false; }
    else if (password.length < 6) {
      setError('err-password', 'Password must be at least 6 characters.'); valid = false;
    }
    if (password !== confirm) {
      setError('err-confirm', 'Passwords do not match.'); valid = false;
    }
    if (!valid) return;

    submitBtn.disabled = true;
    submitBtn.textContent = 'Creating account…';

    /* ── Note ──────────────────────────────────────────────────────────
       The backend does not yet have a POST /api/patients registration
       endpoint. This call will fail until that endpoint is added.
       When ready, uncomment the apiPost call below and wire it up.
       For now we show an informative message.
       ─────────────────────────────────────────────────────────────────*/

    // Placeholder: attempt to call a patient registration endpoint
    const REGISTER_URL = `http://localhost:8080/api/patients`;
    const payload = {
      name, email, phone, password,
      dateOfBirth: dob || null,
      gender: gender || null,
    };

    const { ok, data, error, fieldErrors } = await apiPost(REGISTER_URL, payload);

    submitBtn.disabled = false;
    submitBtn.textContent = 'Create Account';

    if (!ok) {
      // If the backend returns per-field errors, display them
      if (fieldErrors && fieldErrors.length > 0) {
        fieldErrors.forEach(fe => {
          const fieldMap = {
            name:        'err-name',
            email:       'err-email',
            phone:       'err-phone',
            password:    'err-password',
          };
          const errId = fieldMap[fe.field];
          if (errId) setError(errId, fe.message);
        });
      } else {
        showAlert(alertEl,
          error || 'Registration failed. The patient registration endpoint may not be available yet.',
          'danger');
      }
      return;
    }

    // Success — save session using returned patient id
    Session.save({ id: data.id, email: data.email, name: data.name });
    showToast('Account created! Welcome to Smart Hospital.', 'success');
    window.location.href = 'patient-dashboard.html';
  });

  function setError(id, msg) {
    const el = document.getElementById(id);
    if (!el) return;
    el.textContent = msg;
    el.classList.add('visible');
    const prev = el.previousElementSibling;
    if (prev) prev.classList.add('error');
  }

  function clearErrors() {
    document.querySelectorAll('.field-error').forEach(el => {
      el.classList.remove('visible');
      el.textContent = '';
    });
    document.querySelectorAll('.form-control').forEach(el => el.classList.remove('error'));
  }
});
