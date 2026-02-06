package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.Appointment;
import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.domain.Specialization;
import be.kdg.programming5.project5.repository.jpa.DoctorJpaRepository;
import be.kdg.programming5.project5.service.interfaces.DoctorServiceInterface;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DoctorServiceJpa implements DoctorServiceInterface {

    private final DoctorJpaRepository doctorRepository;

    public DoctorServiceJpa(DoctorJpaRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    @Transactional
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Override
    @Transactional
    public List<Doctor> getDoctorsBySpecialization(Specialization specialization) {
        return doctorRepository.findBySpecialization(specialization);
    }

    @Override
    @Transactional
    public void addDoctor(Doctor doctor) {
        doctor.setId(null);
        doctorRepository.save(doctor);
    }

    @Override
    @Transactional
    public Doctor getDoctorById(int id) {
        return doctorRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Doctor getDoctorWithRelations(int id) {
        Doctor doctor = doctorRepository.findById(id).orElse(null);
        if (doctor != null) {
            doctor.getPatients().size();
            doctor.getAppointments().size();
        }
        return doctor;
    }

    @Override
    @Transactional
    public List<Appointment> getAppointmentsForDoctor(int doctorId) {
        return doctorRepository.findAppointmentsByDoctorId(doctorId);
    }

    @Override
    @Transactional
    public void deleteDoctor(int id) {
        doctorRepository.deleteById(id);
    }

    @Override
    public List<Patient> searchPatientsByLastName(String name) {
        return List.of();
    }
}