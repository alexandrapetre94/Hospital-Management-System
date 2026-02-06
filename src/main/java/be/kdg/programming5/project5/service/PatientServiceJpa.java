package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.repository.jpa.PatientJpaRepository;
import be.kdg.programming5.project5.service.interfaces.PatientServiceInterface;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientServiceJpa implements PatientServiceInterface {

    private final PatientJpaRepository patientRepository;

    public PatientServiceJpa(PatientJpaRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    @Transactional
    public List<Patient> getAllPatients() {
        List<Patient> patients = patientRepository.findAllByOrderByIdAsc();
        patients.forEach(p -> {
            p.getDoctors().size();
            p.getAppointments().size();
        });
        return patients;
    }

    @Override
    @Transactional
    public List<Patient> getPatientsByBloodType(BloodType bloodType) {
        return patientRepository.findByBloodType(bloodType);
    }

    @Transactional
    public List<Patient> getAllPatientsOrdered() {
        return patientRepository.findAllByOrderByIdAsc();
    }

    @Transactional
    public List<Patient> searchPatientsByLastName(String name) {
        return patientRepository.findPatientsByLastNameLike(name);
    }

    @Override
    @Transactional
    public void addPatient(Patient patient) {
        patient.setId(null);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public Patient getPatientById(int id) {
        return patientRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Patient getPatientWithRelations(int id) {
        Patient patient = patientRepository.findById(id).orElse(null);
        if (patient != null) {
            patient.getAppointments().size();
            patient.getDoctors().size();
        }
        return patient;
    }

    @Override
    @Transactional
    public void deletePatient(int id) {
        patientRepository.deleteById(id);
    }
}