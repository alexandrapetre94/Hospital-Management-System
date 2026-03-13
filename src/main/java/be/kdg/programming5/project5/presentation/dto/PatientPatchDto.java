package be.kdg.programming5.project5.presentation.dto;

import be.kdg.programming5.project5.domain.BloodType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class PatientPatchDto {

    @Size(max = 100)
    private String name;

    @Min(0)
    private Integer age;

    private BloodType bloodType;

    private Boolean insured;

    @Size(max = 50)
    private String insuranceNumber;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public BloodType getBloodType() {
        return bloodType;
    }

    public void setBloodType(BloodType bloodType) {
        this.bloodType = bloodType;
    }

    public Boolean getInsured() {
        return insured;
    }

    public void setInsured(Boolean insured) {
        this.insured = insured;
    }

    public String getInsuranceNumber() {
        return insuranceNumber;
    }

    public void setInsuranceNumber(String insuranceNumber) {
        this.insuranceNumber = insuranceNumber;
    }
}
