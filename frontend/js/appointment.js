'use strict';

document.addEventListener('DOMContentLoaded', () => {

    const patient = Session.get();

    if (!patient) {
        window.location.href = 'login.html';
        return;
    }

    setupNavigation();

    displayPatient(patient);

    loadDoctorFromUrl();

    setupDate();

    setupForm();

    setupBookAnother();
});


// --------------------------------------------------
// NAVIGATION
// --------------------------------------------------

function setupNavigation() {

    const logoutBtn =
        document.getElementById('logout-btn');

    if (logoutBtn) {

        logoutBtn.addEventListener('click', () => {

            Session.clear();

            window.location.href =
                'login.html';
        });
    }
}


// --------------------------------------------------
// PATIENT INFORMATION
// --------------------------------------------------

function displayPatient(patient) {

    const patientInfo =
        document.getElementById('patient-info');

    const patientName =
        document.getElementById(
            'patient-name-display'
        );

    const patientId =
        document.getElementById(
            'patient-id-display'
        );

    if (!patient) {
        return;
    }

    patientName.textContent =
        patient.name || '-';

    patientId.textContent =
        patient.id || '-';

    patientInfo.style.display =
        'block';
}


// --------------------------------------------------
// GET DOCTOR FROM URL
// --------------------------------------------------

function loadDoctorFromUrl() {

    const params =
        new URLSearchParams(
            window.location.search
        );

    const doctorId =
        params.get('doctorId');

    const doctorName =
        params.get('doctorName');

    const doctorIdInput =
        document.getElementById(
            'doctor-id'
        );

    const doctorNameDisplay =
        document.getElementById(
            'doctor-name-display'
        );

    const doctorSpecializationDisplay =
        document.getElementById(
            'doctor-specialization-display'
        );

    const alertEl =
        document.getElementById('alert');


    // Doctor ID is missing
    if (!doctorId) {

        doctorNameDisplay.textContent =
            'Doctor not selected';

        doctorSpecializationDisplay.textContent =
            'Please go back to the Doctors page and select a doctor.';

        doctorIdInput.value = '';

        showAlert(
            alertEl,
            'No doctor was selected. Please select a doctor from the Doctors page.',
            'danger'
        );

        return;
    }


    // Store doctor ID automatically
    doctorIdInput.value =
        doctorId;


    // Display doctor name
    doctorNameDisplay.textContent =
        doctorName
            ? doctorName
            : `Doctor #${doctorId}`;


    doctorSpecializationDisplay.textContent =
        'Doctor ID: ' + doctorId;
}


// --------------------------------------------------
// DATE SETUP
// --------------------------------------------------

function setupDate() {

    const dateInput =
        document.getElementById(
            'appt-date'
        );

    if (!dateInput) {
        return;
    }


    // Get today's date
    const today =
        new Date();


    const year =
        today.getFullYear();

    const month =
        String(
            today.getMonth() + 1
        ).padStart(2, '0');

    const day =
        String(
            today.getDate()
        ).padStart(2, '0');


    const todayString =
        `${year}-${month}-${day}`;


    // Do not allow past dates
    dateInput.min =
        todayString;


    // When date changes,
    // load doctor's schedule
    dateInput.addEventListener(
        'change',
        loadDoctorSchedule
    );
}


// --------------------------------------------------
// LOAD DOCTOR SCHEDULE
// --------------------------------------------------

async function loadDoctorSchedule() {

    const doctorId =
        document.getElementById(
            'doctor-id'
        ).value;


    const date =
        document.getElementById(
            'appt-date'
        ).value;


    const scheduleContainer =
        document.getElementById(
            'doctor-schedule'
        );


    const sessionInput =
        document.getElementById(
            'session'
        );


    const errorEl =
        document.getElementById(
            'err-session'
        );


    sessionInput.value = '';

    errorEl.textContent = '';


    if (!doctorId || !date) {

        scheduleContainer.innerHTML = `
            <div
                style="
                    padding:1rem;
                    border:1px solid #ddd;
                    border-radius:10px;
                    text-align:center;
                    color:#666;
                "
            >
                Select a date to view available sessions.
            </div>
        `;

        return;
    }


    // Convert date to day of week
    const selectedDate =
        new Date(
            date + 'T00:00:00'
        );


    const dayNames = [
        'SUNDAY',
        'MONDAY',
        'TUESDAY',
        'WEDNESDAY',
        'THURSDAY',
        'FRIDAY',
        'SATURDAY'
    ];


    const dayOfWeek =
        dayNames[
            selectedDate.getDay()
        ];


    scheduleContainer.innerHTML = `
        <div
            style="
                padding:1rem;
                border:1px solid #ddd;
                border-radius:10px;
                text-align:center;
                color:#666;
            "
        >
            Loading doctor's schedule...
        </div>
    `;


    try {

        const url =
            `http://localhost:8080/api/doctor-schedules/doctor/${doctorId}/day/${dayOfWeek}`;


        console.log(
            'Schedule URL:',
            url
        );


        const result =
            await apiGet(url);


        console.log(
            'Schedule response:',
            result
        );


        if (!result.ok) {

            throw new Error(
                result.error ||
                'Unable to load doctor schedule.'
            );
        }


        const schedules =
            Array.isArray(result.data)
                ? result.data
                : [];


        if (schedules.length === 0) {

            scheduleContainer.innerHTML = `
                <div
                    style="
                        padding:1rem;
                        border:1px solid #f5c2c7;
                        border-radius:10px;
                        text-align:center;
                        color:#842029;
                        background:#f8d7da;
                    "
                >
                    ❌ Doctor is not available on ${dayOfWeek}.
                </div>
            `;

            return;
        }


        /*
         * Sort schedules by start time.
         */
        schedules.sort(
            (a, b) =>
                timeToMinutes(a.startTime) -
                timeToMinutes(b.startTime)
        );


        scheduleContainer.innerHTML =
            schedules
                .map(
                    (schedule, index) => {

                        const sessionName =
                            getSessionName(
                                schedule.startTime
                            );


                        const startTime =
                            formatTime(
                                schedule.startTime
                            );


                        const endTime =
                            formatTime(
                                schedule.endTime
                            );


                        return `
                            <button
                                type="button"
                                class="session-option"
                                data-session="${sessionName}"
                                data-schedule-id="${schedule.id}"
                                style="
                                    width:100%;
                                    padding:1rem;
                                    border:1px solid #ddd;
                                    border-radius:10px;
                                    background:#fff;
                                    text-align:left;
                                    cursor:pointer;
                                "
                            >

                                <div
                                    style="
                                        display:flex;
                                        justify-content:space-between;
                                        align-items:center;
                                        gap:1rem;
                                    "
                                >

                                    <div>

                                        <div
                                            style="
                                                font-weight:600;
                                                font-size:1rem;
                                            "
                                        >
                                            ${sessionName}
                                        </div>

                                        <div
                                            class="text-muted text-sm"
                                            style="
                                                margin-top:.3rem;
                                            "
                                        >
                                            🕐 ${startTime} - ${endTime}
                                        </div>

                                    </div>

                                    <div
                                        style="
                                            font-size:1.3rem;
                                        "
                                    >
                                        ○
                                    </div>

                                </div>

                            </button>
                        `;
                    }
                )
                .join('');


        setupSessionButtons();


    } catch (error) {

        console.error(
            'Schedule error:',
            error
        );


        scheduleContainer.innerHTML = `
            <div
                style="
                    padding:1rem;
                    border:1px solid #f5c2c7;
                    border-radius:10px;
                    text-align:center;
                    color:#842029;
                    background:#f8d7da;
                "
            >
                ❌ ${escapeHtml(
                    error.message ||
                    'Unable to load doctor schedule.'
                )}
            </div>
        `;
    }
}


// --------------------------------------------------
// SESSION BUTTONS
// --------------------------------------------------

function setupSessionButtons() {

    const buttons =
        document.querySelectorAll(
            '.session-option'
        );


    const sessionInput =
        document.getElementById(
            'session'
        );


    buttons.forEach(button => {

        button.addEventListener(
            'click',
            () => {

                // Remove selection from all buttons
                buttons.forEach(
                    otherButton => {

                        otherButton.style.border =
                            '1px solid #ddd';

                        otherButton.style.background =
                            '#fff';

                        const icon =
                            otherButton.querySelector(
                                'div:last-child'
                            );

                        if (icon) {
                            icon.textContent = '○';
                        }
                    }
                );


                // Select clicked button
                button.style.border =
                    '2px solid #0d6efd';

                button.style.background =
                    '#eef5ff';


                const icon =
                    button.querySelector(
                        'div:last-child'
                    );

                if (icon) {
                    icon.textContent = '✓';
                }


                // Save selected session
                sessionInput.value =
                    button.dataset.session;


                console.log(
                    'Selected session:',
                    sessionInput.value
                );
            }
        );
    });
}


// --------------------------------------------------
// FORM
// --------------------------------------------------

function setupForm() {

    const form =
        document.getElementById(
            'booking-form'
        );


    form.addEventListener(
        'submit',
        async event => {

            event.preventDefault();


            clearErrors();


            const patient =
                Session.get();


            if (!patient) {

                window.location.href =
                    'login.html';

                return;
            }


            const doctorId =
                document.getElementById(
                    'doctor-id'
                ).value;


            const appointmentDate =
                document.getElementById(
                    'appt-date'
                ).value;


            const session =
                document.getElementById(
                    'session'
                ).value;


            const reason =
                document.getElementById(
                    'reason'
                ).value.trim();


            // ------------------------------------------
            // VALIDATION
            // ------------------------------------------

            let valid = true;


            if (!doctorId) {

                showFieldError(
                    'err-doctor',
                    'Doctor was not selected.'
                );

                valid = false;
            }


            if (!appointmentDate) {

                showFieldError(
                    'err-date',
                    'Please select an appointment date.'
                );

                valid = false;
            }


            if (!session) {

                showFieldError(
                    'err-session',
                    'Please select a doctor session.'
                );

                valid = false;
            }


            if (!valid) {
                return;
            }


            const submitButton =
                document.getElementById(
                    'submit-btn'
                );


            submitButton.disabled =
                true;

            submitButton.textContent =
                'Booking...';


            // ------------------------------------------
            // REQUEST
            // ------------------------------------------

            const body = {

                patientId:
                    Number(patient.id),

                doctorId:
                    Number(doctorId),

                appointmentDate:
                    appointmentDate,

                session:
                    session,

                appointmentTime:
                    null,

                reason:
                    reason || null
            };


            console.log(
                'Booking request:',
                body
            );


            try {

                const result =
                    await apiPost(
                        API.bookAppointment,
                        body
                    );


                console.log(
                    'Booking response:',
                    result
                );


                if (!result.ok) {

                    throw new Error(
                        result.error ||
                        'Unable to book appointment.'
                    );
                }


                showBookingSuccess(
                    result.data
                );


            } catch (error) {

                console.error(
                    'Booking error:',
                    error
                );


                showAlert(
                    document.getElementById(
                        'alert'
                    ),
                    error.message ||
                    'Unable to book appointment.',
                    'danger'
                );


                submitButton.disabled =
                    false;

                submitButton.textContent =
                    '📅 Confirm Appointment';
            }
        }
    );
}


// --------------------------------------------------
// BOOKING SUCCESS
// --------------------------------------------------

function showBookingSuccess(data) {

    const formCard =
        document.getElementById(
            'form-card'
        );


    const tokenResult =
        document.getElementById(
            'token-result'
        );


    const tokenNumber =
        document.getElementById(
            'token-number'
        );


    const summary =
        document.getElementById(
            'booking-summary'
        );


    formCard.style.display =
        'none';


    tokenResult.style.display =
        'block';


    tokenNumber.textContent =
        data.tokenNumber || '-';


    const doctorName =
        data.doctorName ||
        document.getElementById(
            'doctor-name-display'
        ).textContent;


    summary.innerHTML = `

        <div>
            <strong>Doctor:</strong>
            ${escapeHtml(doctorName)}
        </div>

        <div style="margin-top:.4rem;">
            <strong>Date:</strong>
            ${escapeHtml(
                formatDate(
                    data.appointmentDate
                )
            )}
        </div>

        <div style="margin-top:.4rem;">
            <strong>Doctor Time:</strong>
            ${escapeHtml(
                formatTime(
                    data.appointmentTime
                )
            )}
        </div>

        <div style="margin-top:.4rem;">
            <strong>Session:</strong>
            ${escapeHtml(
                data.appointmentTime &&
                timeToMinutes(
                    data.appointmentTime
                ) < 720
                    ? 'MORNING'
                    : 'EVENING'
            )}
        </div>

        <div style="margin-top:.4rem;">
            <strong>Status:</strong>
            ${escapeHtml(
                data.status || 'BOOKED'
            )}
        </div>

    `;
}


// --------------------------------------------------
// BOOK ANOTHER
// --------------------------------------------------

function setupBookAnother() {

    const button =
        document.getElementById(
            'book-another-btn'
        );


    if (!button) {
        return;
    }


    button.addEventListener(
        'click',
        () => {

            window.location.href =
                'doctors.html';
        }
    );
}


// --------------------------------------------------
// HELPERS
// --------------------------------------------------

function getSessionName(startTime) {

    const minutes =
        timeToMinutes(startTime);


    if (minutes < 720) {
        return 'MORNING';
    }


    return 'EVENING';
}


function timeToMinutes(time) {

    if (!time) {
        return 0;
    }


    const parts =
        String(time).split(':');


    const hours =
        Number(parts[0]);


    const minutes =
        Number(parts[1]);


    return (
        hours * 60 +
        minutes
    );
}


function formatTime(time) {

    if (!time) {
        return '-';
    }


    const parts =
        String(time).split(':');


    let hours =
        Number(parts[0]);


    const minutes =
        parts[1] || '00';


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


function formatDate(date) {

    if (!date) {
        return '-';
    }


    const parts =
        String(date).split('-');


    if (parts.length !== 3) {
        return date;
    }


    return `${parts[2]}-${parts[1]}-${parts[0]}`;
}


function clearErrors() {

    document.querySelectorAll(
        '.field-error'
    ).forEach(element => {

        element.textContent = '';
    });


    hideAlert(
        document.getElementById(
            'alert'
        )
    );
}


function showFieldError(
    id,
    message
) {

    const element =
        document.getElementById(id);


    if (element) {
        element.textContent =
            message;
    }
}


function showAlert(
    element,
    message,
    type
) {

    if (!element) {
        return;
    }


    element.textContent =
        message;


    element.className =
        `alert alert-${type}`;


    element.classList.remove(
        'hidden'
    );
}


function hideAlert(element) {

    if (!element) {
        return;
    }


    element.classList.add(
        'hidden'
    );
}


function escapeHtml(value) {

    if (value === null ||
        value === undefined) {
        return '';
    }


    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}