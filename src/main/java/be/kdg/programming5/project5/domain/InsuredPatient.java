package be.kdg.programming5.project5.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("INSURED")
public class InsuredPatient extends Patient {

    public InsuredPatient() {
        super();
        this.setInsured(true);
    }

    public InsuredPatient(String name, int age, BloodType bloodType, String imageUrl, String insuranceNumber) {
        super(name, age, bloodType, imageUrl, true);
        this.setInsuranceNumber(insuranceNumber);
    }

    @Override
    public boolean isInsured() { return true; }
}