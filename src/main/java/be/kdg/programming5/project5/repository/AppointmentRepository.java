package be.kdg.programming5.project5.repository;

import be.kdg.programming5.project5.domain.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    List<Appointment> findByDoctorId(int doctorId);

    List<Appointment> findByPatientId(int patientId);
}
