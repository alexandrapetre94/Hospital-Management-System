import { attachDeleteListeners } from "./delete-patient.js";

export function initSearchPatient() {
    const searchBtn = document.getElementById("searchBtn");
    const searchInput = document.getElementById("searchInput");
    const patientList = document.getElementById("patientList");
    const totalPatients = document.getElementById("totalPatients");
    const isAdmin = document.getElementById("userRole")?.dataset.admin === "true";

    if (!searchBtn || !searchInput || !patientList || !totalPatients) {
        return;
    }

    const renderNoPatients = () => {
        patientList.innerHTML = "<p class='text-center text-danger'>No patients found.</p>";
        totalPatients.textContent = "";
    };

    const createPatientCard = (patient) => {
        const imageUrl = patient.imageUrl
            ? patient.imageUrl.startsWith("/uploads/")
                ? patient.imageUrl
                : `/uploads/${patient.imageUrl}`
            : "/images/default.png";

        const deleteButton = isAdmin
            ? `
                <button type="button"
                        class="btn btn-danger w-100 mt-2 delete-btn"
                        data-patient-id="${patient.id}">
                    <i class="bi bi-trash"></i>
                    Delete Patient
                </button>
            `
            : "";

        return `
            <div class="col-12 col-md-4">
                <div class="card h-100 shadow-sm">
                    <img src="${imageUrl}" class="card-img-top" alt="Patient Photo">
                    <div class="card-body text-center">
                        <h5 class="card-title">${patient.name}</h5>
                        <p class="card-text text-dark-emphasis">Age: ${patient.age}</p>
                        <p class="card-text text-dark-emphasis">${patient.patientTypeDisplay}</p>
                        <a href="/patient/${patient.id}" class="btn btn-dark w-100 mt-2">View Details</a>
                        ${deleteButton}
                    </div>
                </div>
            </div>
        `;
    };

    const searchPatients = async () => {
        const name = searchInput.value.trim();
        if (!name) {
            return;
        }

        try {
            const response = await fetch(`/api/patient/search?name=${encodeURIComponent(name)}`, {
                method: "GET",
                headers: {
                    Accept: "application/json"
                }
            });

            if (!response.ok) {
                renderNoPatients();
                return;
            }

            const patients = await response.json();

            if (patients.length === 0) {
                renderNoPatients();
                return;
            }

            patientList.innerHTML = patients.map(createPatientCard).join("");
            totalPatients.textContent = `Total: ${patients.length}`;
            attachDeleteListeners();
        } catch (error) {
            console.error("Search error:", error);
            renderNoPatients();
        }
    };

    searchBtn.addEventListener("click", searchPatients);

    searchInput.addEventListener("keydown", (event) => {
        if (event.key === "Enter") {
            searchPatients();
        }
    });
}