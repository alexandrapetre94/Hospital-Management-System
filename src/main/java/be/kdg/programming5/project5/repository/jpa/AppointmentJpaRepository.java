package be.kdg.programming5.project5.repository.jpa;

import be.kdg.programming5.project5.domain.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentJpaRepository extends JpaRepository<Appointment, Integer> {

    List<Appointment> findByDoctorId(int doctorId);

    List<Appointment> findByPatientId(int patientId);
}
