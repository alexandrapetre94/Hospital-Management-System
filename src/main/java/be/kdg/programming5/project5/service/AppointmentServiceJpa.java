package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.Appointment;
import be.kdg.programming5.project5.repository.AppointmentRepository;
import be.kdg.programming5.project5.service.interfaces.AppointmentServiceInterface;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentServiceJpa implements AppointmentServiceInterface {

    private final AppointmentRepository repo;

    public AppointmentServiceJpa(AppointmentRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        return repo.findAllWithDoctorAndPatient();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Appointment> getAppointmentById(int id) {
        return repo.findByIdWithDoctorAndPatient(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByDoctorId(int doctorId) {
        return repo.findByDoctorIdWithPatient(doctorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByPatientId(int patientId) {
        return repo.findByPatientIdWithDoctor(patientId);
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