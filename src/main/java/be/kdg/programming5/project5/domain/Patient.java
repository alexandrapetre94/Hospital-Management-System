package be.kdg.programming5.project5.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "patients")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "patient_type")
@DiscriminatorValue("NOT INSURED")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    private int age;

    @Enumerated(EnumType.STRING)
    private BloodType bloodType;

    @JsonIgnore
    @OneToMany(mappedBy = "patient", fetch = FetchType.LAZY)
    private List<Doctor> doctors = new ArrayList<>();

    @JsonIgnore
    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private List<Appointment> appointments = new ArrayList<>();

    private String imageUrl;

    @Column(nullable = false)
    private boolean insured;

    @Column(name = "insurance_number")
    private String insuranceNumber;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "family_doctor_id")
    private Doctor familyDoctor;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id")
    private UserAccount owner;

    public Patient() {}

    public Patient(String name, int age, BloodType bloodType, String imageUrl, boolean insured) {
        this.name = name;
        this.age = age;
        this.bloodType = bloodType;
        this.imageUrl = imageUrl;
        this.insured = insured;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public BloodType getBloodType() { return bloodType; }
    public void setBloodType(BloodType bloodType) { this.bloodType = bloodType; }

    public List<Doctor> getDoctors() { return doctors; }
    public void setDoctors(List<Doctor> doctors) { this.doctors = doctors; }

    public List<Appointment> getAppointments() { return appointments; }
    public void setAppointments(List<Appointment> appointments) { this.appointments = appointments; }

    public void addAppointment(Appointment appointment) {
        if (!appointments.contains(appointment)) appointments.add(appointment);
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isInsured() { return insured; }
    public void setInsured(boolean insured) { this.insured = insured; }

    public String getInsuranceNumber() { return insuranceNumber; }
    public void setInsuranceNumber(String insuranceNumber) { this.insuranceNumber = insuranceNumber; }

    public Doctor getFamilyDoctor() { return familyDoctor; }
    public void setFamilyDoctor(Doctor familyDoctor) { this.familyDoctor = familyDoctor; }

    public UserAccount getOwner() { return owner; }
    public void setOwner(UserAccount owner) { this.owner = owner; }

    @Transient
    public String getPatientTypeDisplay() {
        return this.insured ? "INSURED" : "NOT INSURED";
    }
}
