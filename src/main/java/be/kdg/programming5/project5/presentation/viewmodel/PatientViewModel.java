package be.kdg.programming5.project5.presentation.viewmodel;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.InsuredPatient;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.validation.ValidImage;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class PatientViewModel {

    @NotBlank(message = "Name is required")
    private String name;

    @Min(value = 0, message = "Age must be 0 or greater")
    private int age;

    @NotNull(message = "Blood type is required")
    private BloodType bloodType;

    private String imageUrl;

    @ValidImage(message = "Patient photo is required and must be a valid image")
    private MultipartFile imageFile;

    private boolean insured;
    private String insuranceNumber;

    private Doctor familyDoctor;

    public Patient toPatient() {
        Patient patient;
        if (insured) {
            patient = new InsuredPatient(name, age, bloodType, imageUrl, insuranceNumber);
        } else {
            patient = new Patient(name, age, bloodType, imageUrl, insured);
        }
        if (this.familyDoctor != null) {
            patient.setFamilyDoctor(this.familyDoctor);
        }
        return patient;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public BloodType getBloodType() { return bloodType; }
    public void setBloodType(BloodType bloodType) { this.bloodType = bloodType; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public MultipartFile getImageFile() { return imageFile; }
    public void setImageFile(MultipartFile imageFile) { this.imageFile = imageFile; }

    public boolean isInsured() { return insured; }
    public void setInsured(boolean insured) { this.insured = insured; }

    public String getInsuranceNumber() { return insuranceNumber; }
    public void setInsuranceNumber(String insuranceNumber) { this.insuranceNumber = insuranceNumber; }

    public Doctor getFamilyDoctor() { return familyDoctor; }
    public void setFamilyDoctor(Doctor familyDoctor) { this.familyDoctor = familyDoctor; }
}
