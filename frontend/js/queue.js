'use strict';

document.addEventListener('DOMContentLoaded', async () => {

    const patient = Session.get();

    if (!patient) {
        window.location.href = 'login.html';
        return;
    }

    setupNavigation();

    await loadQueue(patient);
});


function setupNavigation() {

    const navLinks =
        document.getElementById('nav-links');

    navLinks.innerHTML = `
        <a href="index.html">Home</a>
        <a href="doctors.html">Doctors</a>
        <a href="appointments.html">My Appointments</a>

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

            window.location.href = 'login.html';
        });
}


async function loadQueue(patient) {

    const loading =
        document.getElementById('loading');

    const errorMessage =
        document.getElementById('error-message');

    const queueContainer =
        document.getElementById('queue-container');

    const emptyMessage =
        document.getElementById('empty-message');

    try {

        /*
         * Get all appointments of the patient
         */
        const appointmentResult =
            await apiGet(
                API.appointmentsByPatient(patient.id)
            );

        if (!appointmentResult.ok) {

            throw new Error(
                appointmentResult.error ||
                'Unable to load appointments.'
            );
        }

        const appointments =
            Array.isArray(appointmentResult.data)
                ? appointmentResult.data
                : [];

        console.log(
            'Patient appointments:',
            appointments
        );


        /*
         * Get BOOKED appointments only
         */
        const bookedAppointments =
            appointments
                .filter(a =>
                    a.status === 'BOOKED'
                )
                .sort((a, b) =>
                    new Date(
                        `${a.appointmentDate}T${a.appointmentTime || '00:00:00'}`
                    ) -
                    new Date(
                        `${b.appointmentDate}T${b.appointmentTime || '00:00:00'}`
                    )
                );


        /*
         * No booked appointment
         */
        if (bookedAppointments.length === 0) {

            loading.style.display = 'none';

            emptyMessage.style.display = 'block';

            return;
        }


        /*
         * Select the earliest BOOKED appointment
         */
        const appointment =
            bookedAppointments[0];

        console.log(
            'Selected appointment:',
            appointment
        );


        /*
         * Get queue for this doctor and date
         */
        const queueResult =
            await apiGet(
                API.queueByDoctorDate(
                    appointment.doctorId,
                    appointment.appointmentDate
                )
            );

        if (!queueResult.ok) {

            throw new Error(
                queueResult.error ||
                'Unable to load queue.'
            );
        }


        const queue =
            Array.isArray(queueResult.data)
                ? queueResult.data
                : [];

        console.log(
            'Queue data:',
            queue
        );


        /*
         * Find patient's token
         */
        const myToken =
            queue.find(token =>
                Number(token.patientId) ===
                Number(patient.id)
            );


        /*
         * Token not found
         */
        if (!myToken) {

            loading.style.display = 'none';

            emptyMessage.style.display = 'block';

            return;
        }


        /*
         * Display queue information
         */
        displayQueue(
            myToken,
            queue
        );


        loading.style.display = 'none';

        queueContainer.style.display = 'block';

    } catch (error) {

        console.error(
            'Queue error:',
            error
        );

        loading.style.display = 'none';

        errorMessage.textContent =
            error.message ||
            'Unable to load queue.';

        errorMessage.style.display = 'block';
    }
}


/*
 * Display patient's queue information
 */
function displayQueue(
    myToken,
    queue
) {

    /*
     * Token number
     */
    document.getElementById(
        'token-number'
    ).textContent =
        myToken.tokenNumber;


    /*
     * Token status
     */
    document.getElementById(
        'token-status'
    ).textContent =
        myToken.tokenStatus || 'WAITING';


    /*
     * Doctor
     */
    document.getElementById(
        'doctor-name'
    ).textContent =
        myToken.doctorName || '-';


    /*
     * Patient
     */
    document.getElementById(
        'patient-name'
    ).textContent =
        myToken.patientName || '-';


    /*
     * Queue date
     */
    document.getElementById(
        'queue-date'
    ).textContent =
        formatDate(
            myToken.queueDate
        );


    /*
     * Doctor/session start time
     */
    document.getElementById(
        'appointment-time'
    ).textContent =
        formatTime(
            myToken.appointmentTime
        );


    /*
     * Find patients from the SAME SESSION.
     *
     * Morning and evening sessions
     * should be calculated separately.
     */
    const sameSessionQueue =
        queue.filter(token =>
            token.appointmentTime ===
            myToken.appointmentTime
        );


    /*
     * Count WAITING patients
     * before this patient's token.
     */
    const patientsBefore =
        sameSessionQueue.filter(token =>
            Number(token.tokenNumber) <
            Number(myToken.tokenNumber) &&
            token.tokenStatus === 'WAITING'
        ).length;


    /*
     * Show patients before
     */
    document.getElementById(
        'patients-before'
    ).textContent =
        patientsBefore;


    /*
     * 10 minutes per patient
     */
    const waitingMinutes =
        patientsBefore * 10;


    /*
     * Show approximate waiting time
     */
    document.getElementById(
        'waiting-time'
    ).textContent =
        formatWaitingTime(
            waitingMinutes
        );


    /*
     * Calculate approximate visit time
     */
    const expectedTime =
        calculateExpectedTime(
            myToken.appointmentTime,
            waitingMinutes
        );


    /*
     * Show expected time
     */
    document.getElementById(
        'expected-time'
    ).textContent =
        expectedTime;
}


/*
 * Format waiting time
 *
 * Example:
 * 0  -> Your turn is next
 * 20 -> 20 minutes
 * 60 -> 1 hour
 * 90 -> 1 hour 30 minutes
 */
function formatWaitingTime(minutes) {

    if (minutes === 0) {

        return 'Your turn is next';
    }


    if (minutes < 60) {

        return `${minutes} minutes`;
    }


    const hours =
        Math.floor(minutes / 60);

    const remaining =
        minutes % 60;


    if (remaining === 0) {

        return `${hours} hour${hours > 1 ? 's' : ''}`;
    }


    return `${hours} hour${hours > 1 ? 's' : ''} ${remaining} minutes`;
}


/*
 * Calculate approximate visit time
 *
 * Example:
 *
 * 10:00 + 20 minutes
 * = 10:20 AM
 */
function calculateExpectedTime(
    appointmentTime,
    waitingMinutes
) {

    if (!appointmentTime) {

        return '-';
    }


    const parts =
        appointmentTime.split(':');


    let hours =
        Number(parts[0]);

    let minutes =
        Number(parts[1]);


    /*
     * Add waiting time
     */
    minutes += waitingMinutes;


    /*
     * Convert extra minutes into hours
     */
    hours +=
        Math.floor(minutes / 60);


    minutes =
        minutes % 60;


    /*
     * Keep hours within 24-hour format
     */
    hours =
        hours % 24;


    /*
     * AM / PM
     */
    const suffix =
        hours >= 12
            ? 'PM'
            : 'AM';


    /*
     * Convert 24-hour to 12-hour
     */
    let displayHour =
        hours % 12;


    if (displayHour === 0) {

        displayHour = 12;
    }


    return `${displayHour}:${String(minutes).padStart(2, '0')} ${suffix}`;
}


/*
 * Convert:
 *
 * 10:00:00
 * →
 * 10:00 AM
 */
function formatTime(time) {

    if (!time) {

        return '-';
    }


    const parts =
        time.split(':');


    let hours =
        Number(parts[0]);

    const minutes =
        parts[1];


    const suffix =
        hours >= 12
            ? 'PM'
            : 'AM';


    hours =
        hours % 12;


    if (hours === 0) {

        hours = 12;
    }


    return `${hours}:${minutes} ${suffix}`;
}


/*
 * Convert:
 *
 * 2026-09-30
 * →
 * 30-09-2026
 */
function formatDate(date) {

    if (!date) {

        return '-';
    }


    const parts =
        date.split('-');


    if (parts.length !== 3) {

        return date;
    }


    return `${parts[2]}-${parts[1]}-${parts[0]}`;
}