package be.kdg.programming5.project5.repository.jpa;

import be.kdg.programming5.project5.domain.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface ConsultationRepository extends JpaRepository<Consultation, Integer> {

    @Modifying
    @Transactional
    @Query("DELETE FROM Consultation c WHERE c.patient.id = :patientId")
    void deleteByPatientId(Integer patientId);
}