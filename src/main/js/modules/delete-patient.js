export function attachDeleteListeners() {
    const deleteButtons = document.querySelectorAll(".delete-btn");

    if (deleteButtons.length === 0) {
        return;
    }

    deleteButtons.forEach((btn) => {
        btn.addEventListener("click", async (event) => {
            event.preventDefault();
            event.stopPropagation();

            const id = btn.dataset.patientId;
            if (!id) {
                console.error("No patient id found for delete button.");
                return;
            }

            const confirmed = confirm("Delete this patient?");
            if (!confirmed) {
                return;
            }

            try {
                const response = await fetch(`/api/patient/${id}`, {
                    method: "DELETE",
                    headers: {
                        Accept: "application/json"
                    }
                });

                if (!response.ok) {
                    console.error("Delete failed:", response.status);
                    return;
                }

                const cardCol = btn.closest(".col-12");
                if (cardCol) {
                    cardCol.remove();
                }
            } catch (error) {
                console.error("Delete error:", error);
            }
        });
    });
}