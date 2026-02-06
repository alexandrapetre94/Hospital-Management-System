package be.kdg.programming5.project5.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDate date;

    private double cost;

    @Column(name = "doctor_id")
    private Integer doctorId;

    @Column(name = "patient_id")
    private Integer patientId;

    @ManyToOne
    @JoinColumn(name = "doctor_id", insertable = false, updatable = false)
    private Doctor doctor;

    @ManyToOne
    @JoinColumn(name = "patient_id", insertable = false, updatable = false)
    private Patient patient;

    public Appointment() {}

    public Appointment(Integer id, LocalDate date, double cost, Integer doctorId, Integer patientId) {
        this.id = id;
        this.date = date;
        this.cost = cost;
        this.doctorId = doctorId;
        this.patientId = patientId;
    }

    public Appointment(LocalDate date, double cost, Integer doctorId, Integer patientId) {
        this(null, date, cost, doctorId, patientId);
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }

    public double getCost() {
        return cost;
    }
    public void setCost(double cost) {
        this.cost = cost;
    }

    public Integer getDoctorId() {
        return doctorId;
    }
    public void setDoctorId(Integer doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getPatientId() {
        return patientId;
    }
    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public Doctor getDoctor() {
        return doctor;
    }
    public Patient getPatient() {
        return patient;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + id +
                ", date=" + date +
                ", cost=" + cost +
                ", doctorId=" + doctorId +
                ", patientId=" + patientId +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appointment that)) return false;

        if (this.id != null && that.id != null) return this.id.equals(that.id);

        return Double.compare(that.cost, cost) == 0 &&
                Objects.equals(doctorId, that.doctorId) &&
                Objects.equals(patientId, that.patientId) &&
                Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        if (id != null) return id.hashCode();
        return Objects.hash(date, cost, doctorId, patientId);
    }
}
