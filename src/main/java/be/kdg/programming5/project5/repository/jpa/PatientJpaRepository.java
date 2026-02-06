package be.kdg.programming5.project5.repository.jpa;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientJpaRepository extends JpaRepository<Patient, Integer> {

    List<Patient> findByBloodType(BloodType bloodType);

    List<Patient> findAllByOrderByIdAsc();

    @Query("""
        SELECT p
        FROM Patient p
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    List<Patient> findPatientsByLastNameLike(@Param("name") String name);
}