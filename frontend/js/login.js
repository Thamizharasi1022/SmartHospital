'use strict';

/* login.js — Patient login using backend authentication */

document.addEventListener('DOMContentLoaded', () => {

// Redirect if already logged in
if (Session.get()) {
    window.location.href = 'patient-dashboard.html';
    return;
}

const form = document.getElementById('login-form');
const alertEl = document.getElementById('alert');
const submitBtn = document.getElementById('submit-btn');

form.addEventListener('submit', async (e) => {

    e.preventDefault();

    hideAlert(alertEl);
    clearErrors();

    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value;

    // Client-side validation
    let valid = true;

    if (!email) {
        setError('err-email', 'Email is required.');
        valid = false;
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        setError('err-email', 'Enter a valid email address.');
        valid = false;
    }

    if (!password) {
        setError('err-password', 'Password is required.');
        valid = false;
    }

    if (!valid) return;

    submitBtn.disabled = true;
    submitBtn.textContent = 'Signing in…';

    // Send login request to Spring Boot backend
    const result = await apiPost(
        `${API_BASE}/api/auth/login`,
        {
            email: email,
            password: password
        }
    );

    submitBtn.disabled = false;
    submitBtn.textContent = 'Sign In';

    // Login failed
    if (!result.ok) {
        showAlert(
            alertEl,
            result.error || 'Invalid email or password.',
            'danger'
        );
        return;
    }

    // Login successful
    const patient = result.data;

    // Store actual patient information
    Session.save({
        id: patient.id,
        name: patient.name,
        email: patient.email,
        phone: patient.phone
    });

    showToast('Signed in successfully!', 'success');

    // Go to patient dashboard
    window.location.href = 'patient-dashboard.html';
});

function setError(id, msg) {

    const el = document.getElementById(id);

    if (!el) return;

    el.textContent = msg;
    el.classList.add('visible');

    const input = el.previousElementSibling;

    if (input) {
        input.classList.add('error');
    }
}

function clearErrors() {

    document.querySelectorAll('.field-error').forEach(el => {
        el.classList.remove('visible');
        el.textContent = '';
    });

    document.querySelectorAll('.form-control').forEach(el => {
        el.classList.remove('error');
    });
}


});
