package be.kdg.programming5.project5.presentation.viewmodel;

import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Specialization;
import be.kdg.programming5.project5.validation.ValidImage;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class DoctorViewModel {

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Specialization is required")
    private Specialization specialization;

    @PositiveOrZero(message = "Experience must be 0 or more")
    private int experience;

    @DecimalMin(value = "0.0", inclusive = true, message = "Rating cannot be negative")
    @DecimalMax(value = "5.0", inclusive = true, message = "Rating cannot be higher than 5")
    private double rating;

    private boolean available;

    private String imageUrl;

    @ValidImage(message = "Doctor photo is required and must be a valid image")
    private MultipartFile imageFile;

    public Doctor toDoctor() {
        Doctor doctor = new Doctor();
        doctor.setName(name);
        doctor.setSpecialization(specialization);
        doctor.setExperience(experience);
        doctor.setRating(rating);
        doctor.setAvailable(available);
        doctor.setImageUrl(imageUrl);
        return doctor;
    }
}