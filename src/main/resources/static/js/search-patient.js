document.addEventListener("DOMContentLoaded", () => {
    const searchBtn = document.getElementById("searchBtn");
    const searchInput = document.getElementById("searchInput");
    const patientList = document.getElementById("patientList");
    const totalPatients = document.getElementById("totalPatients");

    const isAdmin = document.getElementById("userRole")?.dataset.admin === "true";

    searchBtn.addEventListener("click", () => {
        const name = searchInput.value.trim();
        if (!name) return;

        fetch(`/api/patient/search?name=${encodeURIComponent(name)}`, {
            method: "GET",
            headers: { "Accept": "application/json" }
        })
            .then(res => {
                if (!res.ok) {
                    patientList.innerHTML = "<p class='text-center text-danger'>No patients found.</p>";
                    totalPatients.innerHTML = "";
                    return null;
                }
                return res.json();
            })
            .then(patients => {
                if (!patients) return;

                if (patients.length === 0) {
                    patientList.innerHTML = "<p class='text-center text-danger'>No patients found.</p>";
                    totalPatients.innerHTML = "";
                    return;
                }

                patientList.innerHTML = patients.map(p => {
                    const imageUrl = p.imageUrl
                        ? (p.imageUrl.startsWith('/uploads/') ? p.imageUrl : '/uploads/' + p.imageUrl)
                        : '/images/default.png';

                    const deleteBtn = isAdmin ? `
                        <button type="button"
                                class="btn btn-danger w-100 mt-2 delete-btn"
                                data-patient-id="${p.id}">
                            <i class="bi bi-trash"></i>
                            Delete Patient
                        </button>` : '';

                    return `
                        <div class="col-12 col-md-4">
                            <div class="card h-100 shadow-sm">
                                <img src="${imageUrl}" class="card-img-top" alt="Patient Photo">
                                <div class="card-body text-center">
                                    <h5 class="card-title">${p.name}</h5>
                                    <p class="card-text text-dark-emphasis">Age: ${p.age}</p>
                                    <p class="card-text text-dark-emphasis">${p.patientTypeDisplay}</p>
                                    <a href="/patient/${p.id}" class="btn btn-dark w-100 mt-2">View Details</a>
                                    ${deleteBtn}
                                </div>
                            </div>
                        </div>
                    `;
                }).join("");

                totalPatients.innerHTML = `Total: ${patients.length}`;

                attachDeleteListeners();
            })
            .catch(err => console.error("Search error:", err));
    });

    searchInput.addEventListener("keydown", (e) => {
        if (e.key === "Enter") searchBtn.click();
    });
});
