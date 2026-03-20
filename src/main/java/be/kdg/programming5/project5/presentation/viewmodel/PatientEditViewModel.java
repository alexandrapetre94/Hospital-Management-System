package be.kdg.programming5.project5.presentation.viewmodel;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Patient;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class PatientEditViewModel {

    @NotBlank(message = "Name is required")
    private String name;

    @Min(value = 0, message = "Age must be 0 or greater")
    private int age;

    @NotNull(message = "Blood type is required")
    private BloodType bloodType;

    private String imageUrl;

    private MultipartFile imageFile;

    private boolean insured;
    private String insuranceNumber;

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

    public static PatientEditViewModel fromPatient(Patient patient) {
        PatientEditViewModel vm = new PatientEditViewModel();
        vm.setName(patient.getName());
        vm.setAge(patient.getAge());
        vm.setBloodType(patient.getBloodType());
        vm.setImageUrl(patient.getImageUrl());
        vm.setInsured(patient instanceof be.kdg.programming5.project5.domain.InsuredPatient);
        if (patient instanceof be.kdg.programming5.project5.domain.InsuredPatient ip) {
            vm.setInsuranceNumber(ip.getInsuranceNumber());
        }
        return vm;
    }

}
