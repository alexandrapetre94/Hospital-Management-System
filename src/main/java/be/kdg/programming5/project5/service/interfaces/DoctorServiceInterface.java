package be.kdg.programming5.project5.service.interfaces;

import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.domain.Specialization;

import java.util.List;

public interface DoctorServiceInterface {
    List<Doctor> getAllDoctors();
    List<Doctor> getDoctorsBySpecialization(Specialization specialization);
    void addDoctor(Doctor doctor);
    Doctor getDoctorById(int id);
    Doctor getDoctorWithRelations(int id);
    List<?> getAppointmentsForDoctor(int doctorId);
    void deleteDoctor(int id);
    List<Patient> searchPatientsByLastName(String name);
}
