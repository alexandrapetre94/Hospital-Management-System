const insuredCheckbox = document.getElementById('insured');
const insuranceDiv = document.getElementById('insuranceNumberDiv');

insuredCheckbox.addEventListener('change', () => {
    if (insuredCheckbox.checked) {
        insuranceDiv.style.display = 'block';
    } else {
        insuranceDiv.style.display = 'none';
    }
});