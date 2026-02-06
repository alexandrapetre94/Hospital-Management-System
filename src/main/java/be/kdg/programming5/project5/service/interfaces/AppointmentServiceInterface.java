package be.kdg.programming5.project5.service.interfaces;

import be.kdg.programming5.project5.domain.Appointment;

import java.util.List;
import java.util.Optional;

public interface AppointmentServiceInterface {
    List<Appointment> getAllAppointments();
    Optional<Appointment> getAppointmentById(int id);
    List<Appointment> getAppointmentsByDoctorId(int doctorId);
    List<Appointment> getAppointmentsByPatientId(int patientId);
    void addAppointment(Appointment appointment);
    void deleteAppointment(int id);
}