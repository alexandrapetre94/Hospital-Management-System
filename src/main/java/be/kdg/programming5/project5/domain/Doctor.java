package be.kdg.programming5.project5.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Specialization specialization;

    private int experience;
    private double rating;
    private boolean available;

    @ManyToMany(mappedBy = "doctors")
    private List<Patient> patients = new ArrayList<>();

    @OneToMany
    @JoinColumn(name = "doctor_id")
    private List<Appointment> appointments = new ArrayList<>();

    private String imageUrl;

    public Doctor() {
    }

    public Doctor(String name, Specialization specialization, int experience,
                  double rating, boolean available, String imageUrl) {
        this.name = name;
        this.specialization = specialization;
        this.experience = experience;
        this.rating = rating;
        this.available = available;
        this.imageUrl = imageUrl;
    }

    public Doctor(Integer id, String name, Specialization specialization,
                  int experience, double rating, boolean available, String imageUrl) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.experience = experience;
        this.rating = rating;
        this.available = available;
        this.imageUrl = imageUrl;
    }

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

    public Specialization getSpecialization() {
        return specialization;
    }
    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }

    public int getExperience() {
        return experience;
    }
    public void setExperience(int experience) {
        this.experience = experience;
    }

    public double getRating() {
        return rating;
    }
    public void setRating(double rating) {
        this.rating = rating;
    }

    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }

    public List<Patient> getPatients() {
        return patients;
    }
    public void setPatients(List<Patient> patients) {
        this.patients = patients;
    }
    public void addPatient(Patient patient) {
        if (!patients.contains(patient)) {
            patients.add(patient);
            patient.addDoctor(this);
        }
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
    public void setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
    }
    public void addAppointment(Appointment appointment) {
        if (!appointments.contains(appointment)) {
            appointments.add(appointment);
        }
    }

    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Override
    public String toString() {
        return "id: " + id +
                ", name: '" + name + '\'' +
                ", specialization: " + specialization +
                ", experience: " + experience +
                ", rating: " + rating +
                ", available: " + available +
                ", imageUrl: " + imageUrl;
    }
}
