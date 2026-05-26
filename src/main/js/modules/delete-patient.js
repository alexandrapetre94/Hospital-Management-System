export function attachDeleteListeners() {
    const deleteButtons = document.querySelectorAll(".delete-btn");

    if (deleteButtons.length === 0) {
        return;
    }

    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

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
                const headers = {
                    Accept: "application/json"
                };

                if (csrfToken && csrfHeader) {
                    headers[csrfHeader] = csrfToken;
                }

                const response = await fetch(`/api/patient/${id}`, {
                    method: "DELETE",
                    headers
                });

                if (!response.ok) {
                    console.error("Delete failed:", response.status);
                    alert("Delete failed.");
                    return;
                }

                const cardCol = btn.closest(".col-12");
                if (cardCol) {
                    cardCol.remove();
                }
            } catch (error) {
                console.error("Delete error:", error);
                alert("Something went wrong while deleting.");
            }
        });
    });
}