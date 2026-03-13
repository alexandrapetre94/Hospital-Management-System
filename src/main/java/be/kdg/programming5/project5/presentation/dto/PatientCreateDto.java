package be.kdg.programming5.project5.presentation.dto;

import be.kdg.programming5.project5.domain.BloodType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PatientCreateDto {

    private Integer id;

    @NotBlank
    @Size(max = 100)
    private String name;

    @Min(0)
    private int age;

    @NotNull
    private BloodType bloodType;

    private boolean insured;

    @Size(max = 50)
    private String insuranceNumber;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public BloodType getBloodType() {
        return bloodType;
    }

    public void setBloodType(BloodType bloodType) {
        this.bloodType = bloodType;
    }

    public boolean isInsured() {
        return insured;
    }

    public void setInsured(boolean insured) {
        this.insured = insured;
    }

    public String getInsuranceNumber() {
        return insuranceNumber;
    }

    public void setInsuranceNumber(String insuranceNumber) {
        this.insuranceNumber = insuranceNumber;
    }

    private String imageUrl;
    private String patientTypeDisplay;

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getPatientTypeDisplay() {
        return patientTypeDisplay;
    }

    public void setPatientTypeDisplay(String patientTypeDisplay) {
        this.patientTypeDisplay = patientTypeDisplay;
    }
}
