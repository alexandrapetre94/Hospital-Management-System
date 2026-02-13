package be.kdg.programming5.project5.repository.jpa;

import be.kdg.programming5.project5.domain.Appointment;
import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Specialization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DoctorJpaRepository extends JpaRepository<Doctor, Integer> {
    List<Doctor> findBySpecialization(Specialization specialization);
    @Query("SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor WHERE a.doctor.id = :doctorId")
    List<Appointment> findAppointmentsByDoctorId(@Param("doctorId") int doctorId);

    List<Doctor> findByPatientId(int patientId);
}
