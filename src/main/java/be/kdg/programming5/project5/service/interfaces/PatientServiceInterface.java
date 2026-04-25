package be.kdg.programming5.project5.service.interfaces;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;

import java.util.List;

public interface PatientServiceInterface {
    void addPatient(Patient patient);
    void updatePatient(Patient patient);
    List<Patient> getAllPatients();
    List<Patient> getPatientsByBloodType(BloodType bloodType);
    Patient getPatientById(int id);
    Patient getPatientWithRelations(Integer id);
    void deletePatient(int id);
    List<Patient> getAllPatientsOrdered();
    List<Patient> searchPatientsByLastName(String name);
    Patient getPatientWithOwner(int id);
}