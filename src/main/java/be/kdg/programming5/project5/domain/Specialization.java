package be.kdg.programming5.project5.domain;

public enum Specialization {
    NEPHROLOGY("Nephrology"),
    ONCOLOGY("Oncology"),
    ENDOCRINOLOGY("Endocrinology"),
    NEUROLOGY("Neurology"),
    IMMUNOLOGY("Immunology"),
    CARDIOLOGY("Cardiology"),
    PEDIATRICS("Pediatrics");

    private String displaySpecialization;

    Specialization(String displaySpecialization) {
        this.displaySpecialization = displaySpecialization;
    }

    public String getDisplayName() {
        return displaySpecialization;
    }
}
