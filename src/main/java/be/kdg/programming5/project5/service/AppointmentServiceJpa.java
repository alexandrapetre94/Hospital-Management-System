package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.Appointment;
import be.kdg.programming5.project5.repository.jpa.AppointmentJpaRepository;
import be.kdg.programming5.project5.service.interfaces.AppointmentServiceInterface;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentServiceJpa implements AppointmentServiceInterface {

    private final AppointmentJpaRepository repo;

    public AppointmentServiceJpa(AppointmentJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional
    public List<Appointment> getAllAppointments() {
        return repo.findAll();
    }

    @Override
    @Transactional
    public Optional<Appointment> getAppointmentById(int id) {
        return repo.findById(id);
    }

    @Override
    @Transactional
    public List<Appointment> getAppointmentsByDoctorId(int doctorId) {
        return repo.findByDoctorId(doctorId);
    }

    @Override
    @Transactional
    public List<Appointment> getAppointmentsByPatientId(int patientId) {
        return repo.findByPatientId(patientId);
    }

    @Override
    @Transactional
    public void addAppointment(Appointment appointment) {
        appointment.setId(null);
        repo.save(appointment);
    }

    @Override
    @Transactional
    public void deleteAppointment(int id) {
        repo.deleteById(id);
    }
}
