function attachDeleteListeners() {
    document.querySelectorAll(".delete-btn").forEach(btn => {
        btn.addEventListener("click", (event) => {
            event.preventDefault();
            event.stopPropagation();

            const id = btn.dataset.patientId;
            console.log("Clicked delete for id:", id);

            if (!id) {
                console.error("No patient id");
                return;
            }

            if (!confirm("Delete this patient?")) {
                return;
            }

            fetch(`/api/patient/${id}`, {
                method: "DELETE",
                headers: {
                    "Accept": "application/json"
                }
            })
                .then(res => {
                    console.log("Delete response status:", res.status);
                    if (res.ok) {
                        const cardCol = btn.closest(".col-12");
                        if (cardCol) {
                            cardCol.remove();
                        }
                    } else {
                        console.error("Delete failed:", res.status);
                    }
                })
                .catch(err => console.error("Delete error:", err));
        });
    });
}

document.addEventListener("DOMContentLoaded", () => {
    console.log("DOMContentLoaded fired in delete-patient.js");
    attachDeleteListeners();
});
