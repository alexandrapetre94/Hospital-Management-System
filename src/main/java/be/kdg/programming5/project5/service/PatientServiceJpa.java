package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.repository.jpa.PatientJpaRepository;
import be.kdg.programming5.project5.repository.jpa.DoctorJpaRepository;
import be.kdg.programming5.project5.repository.jpa.AppointmentJpaRepository;
import be.kdg.programming5.project5.repository.jpa.ConsultationRepository;
import be.kdg.programming5.project5.service.interfaces.PatientServiceInterface;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientServiceJpa implements PatientServiceInterface {

    private final PatientJpaRepository patientRepository;
    private final DoctorJpaRepository doctorRepository;
    private final AppointmentJpaRepository appointmentRepository;
    private final ConsultationRepository consultationRepository;

    public PatientServiceJpa(PatientJpaRepository patientRepository,
                             DoctorJpaRepository doctorRepository,
                             AppointmentJpaRepository appointmentRepository,
                             ConsultationRepository consultationRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.consultationRepository = consultationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Patient> getAllPatients() {
        return patientRepository.findAllWithRelations();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Patient> getPatientsByBloodType(BloodType bloodType) {
        return patientRepository.findByBloodType(bloodType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Patient> getAllPatientsOrdered() {
        return patientRepository.findAllByOrderByIdAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Patient> searchPatientsByLastName(String name) {
        return patientRepository.findPatientsByLastNameLike(name);
    }

    @Override
    @Transactional
    public void addPatient(Patient patient) {
        patient.setId(null); // force INSERT for new patients
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void updatePatient(Patient patient) {
        patientRepository.save(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public Patient getPatientById(int id) {
        return patientRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Patient getPatientWithRelations(Integer id) {
        Patient patient = patientRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + id));
        patient.getDoctors().size();
        patient.getAppointments().size();
        return patient;
    }

    @Override
    @Transactional
    public void deletePatient(int id) {
        consultationRepository.deleteByPatientId(id);
        patientRepository.deleteById(id);
    }
}
