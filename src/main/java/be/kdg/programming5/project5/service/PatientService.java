package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.service.interfaces.PatientServiceInterface;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private final PatientServiceInterface delegate;

    public PatientService(PatientServiceInterface delegate) {
        this.delegate = delegate;
    }

    @CacheEvict(value = "patientSearch", allEntries = true)
    public void addPatient(Patient patient) {
        delegate.addPatient(patient);
    }

    public List<Patient> getAllPatients() {
        return delegate.getAllPatients();
    }

    public List<Patient> getPatientsByBloodType(BloodType bloodType) {
        return delegate.getPatientsByBloodType(bloodType);
    }

    public Patient getPatientById(int id) {
        return delegate.getPatientById(id);
    }

    public Patient getPatientWithRelations(int id) {
        return delegate.getPatientWithRelations(id);
    }

    public Patient getPatientWithOwner(int id) {
        return delegate.getPatientWithOwner(id);
    }

    @CacheEvict(value = "patientSearch", allEntries = true)
    public void deletePatient(int id) {
        delegate.deletePatient(id);
    }

    public List<Patient> getAllPatientsOrdered() {
        return delegate.getAllPatientsOrdered();
    }

    @Cacheable("patientSearch")
    public List<Patient> searchPatientsByLastName(String name) {
        return delegate.searchPatientsByLastName(name);
    }

    @Cacheable("patientSearch")
    public List<Patient> getPatientsByLastName(String name) {
        List<Patient> patients = delegate.searchPatientsByLastName(name);
        if (patients.isEmpty()) {
            throw new RuntimeException("No patients found with last name containing '" + name + "'");
        }
        return patients;
    }

    public List<Patient> findAll() {
        return getAllPatients();
    }

    public Optional<Patient> findById(Long id) {
        Patient patient = delegate.getPatientById(id.intValue());
        return Optional.ofNullable(patient);
    }

    public boolean existsById(Long id) {
        return delegate.getPatientById(id.intValue()) != null;
    }

    @CacheEvict(value = "patientSearch", allEntries = true)
    public void deleteById(Long id) {
        delegate.deletePatient(id.intValue());
    }

    @CacheEvict(value = "patientSearch", allEntries = true)
    public void updatePatient(Patient patient) {
        delegate.updatePatient(patient);
    }
}