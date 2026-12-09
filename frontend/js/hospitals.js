
'use strict';

console.log("HOSPITALS.JS LOADED");


/*
 * hospitals.js
 * Loads hospitals from Spring Boot backend
 * and displays them on index.html.
 */


const HOSPITALS_URL = `${API_BASE}/api/hospitals`;


document.addEventListener('DOMContentLoaded', () => {

    console.log("Loading hospitals...");

    loadHospitals();

});


/* ============================================================
   LOAD HOSPITALS
   ============================================================ */

async function loadHospitals() {

    const hospitalList =
        document.getElementById('hospital-list');


    console.log("Hospital list:", hospitalList);


    if (!hospitalList) {

        console.log("hospital-list NOT FOUND");

        return;
    }


    /*
     * Call backend:
     *
     * GET http://localhost:8080/api/hospitals
     */

    const result = await apiGet(HOSPITALS_URL);


    console.log("Hospital API result:", result);


    /* ---------------------------------------------------------
       API ERROR
       --------------------------------------------------------- */

    if (!result.ok) {

        hospitalList.innerHTML = `

            <div
                class="card"
                style="
                    grid-column:1/-1;
                    text-align:center;
                "
            >

                <div style="font-size:3rem;">
                    ⚠️
                </div>

                <h3>
                    Unable to load hospitals
                </h3>

                <p class="text-muted">
                    ${escapeHtml(result.error)}
                </p>

            </div>

        `;

        return;
    }


    const hospitals = result.data;


    /* ---------------------------------------------------------
       NO HOSPITALS
       --------------------------------------------------------- */

    if (!Array.isArray(hospitals) || hospitals.length === 0) {

        hospitalList.innerHTML = `

            <div
                class="card"
                style="
                    grid-column:1/-1;
                    text-align:center;
                "
            >

                <div style="font-size:3rem;">
                    🏥
                </div>

                <h3>
                    No hospitals available
                </h3>

                <p class="text-muted">
                    No hospital information found.
                </p>

            </div>

        `;

        return;
    }


    /* ---------------------------------------------------------
       DISPLAY HOSPITALS
       --------------------------------------------------------- */

    hospitalList.innerHTML = hospitals
        .map(hospital => renderHospital(hospital))
        .join('');


}


/* ============================================================
   HOSPITAL CARD
   ============================================================ */

function renderHospital(hospital) {

    return `

        <div class="card">

            <!-- Hospital icon -->

            <div
                style="
                    font-size:3rem;
                    text-align:center;
                    margin-bottom:1rem;
                "
            >
                🏥
            </div>


            <!-- Hospital name -->

            <h3 style="text-align:center;">

                ${escapeHtml(hospital.name)}

            </h3>


            <!-- Address -->

            <p class="text-muted">

                📍
                ${escapeHtml(
                    hospital.address || 'Address not available'
                )}

            </p>


            <!-- Phone -->

            <p class="text-muted">

                📞
                ${escapeHtml(
                    hospital.phone || 'Phone not available'
                )}

            </p>


            <!-- View doctors -->

            <a
                href="doctors.html"
                class="btn btn-primary btn-full"
                style="margin-top:1rem;"
            >

                👨‍⚕️ View Doctors

            </a>

        </div>

    `;

}


/* ============================================================
   ESCAPE HTML
   ============================================================ */

function escapeHtml(value) {

    if (
        value === null ||
        value === undefined
    ) {

        return '';

    }


    return String(value)

        .replace(/&/g, '&amp;')

        .replace(/</g, '&lt;')

        .replace(/>/g, '&gt;')

        .replace(/"/g, '&quot;')

        .replace(/'/g, '&#039;');

}
