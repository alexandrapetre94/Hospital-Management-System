const insuredCheckbox = document.getElementById("insured");
const insuranceDiv = document.getElementById("insuranceNumberDiv");

if (insuredCheckbox && insuranceDiv) {
    insuredCheckbox.addEventListener("change", () => {
        insuranceDiv.style.display = insuredCheckbox.checked ? "block" : "none";
    });
}