package be.kdg.programming5.project5.repository;

import be.kdg.programming5.project5.domain.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    @Query("""
           select a
           from Appointment a
           join fetch a.patient
           where a.doctor.id = :doctorId
           """)
    List<Appointment> findByDoctorIdWithPatient(int doctorId);

    @Query("""
           select a
           from Appointment a
           join fetch a.doctor
           where a.patient.id = :patientId
           """)
    List<Appointment> findByPatientIdWithDoctor(int patientId);

    @Query("""
           select a
           from Appointment a
           join fetch a.doctor
           join fetch a.patient
           """)
    List<Appointment> findAllWithDoctorAndPatient();

    @Query("""
           select a
           from Appointment a
           join fetch a.doctor
           join fetch a.patient
           where a.id = :id
           """)
    Optional<Appointment> findByIdWithDoctorAndPatient(Integer id);

    @Query("""
    select a
    from Appointment a
    join fetch a.doctor
    join fetch a.patient p
    left join fetch p.owner
""")
    List<Appointment> findAllWithRelations();

    @Query("""
    select a
    from Appointment a
    join fetch a.doctor
    join fetch a.patient p
    left join fetch p.owner
    where p.id = :patientId
""")
    List<Appointment> findByPatientIdWithRelations(@Param("patientId") Integer patientId);
}