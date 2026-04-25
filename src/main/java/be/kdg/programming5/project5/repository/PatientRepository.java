package be.kdg.programming5.project5.repository;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Integer> {

    List<Patient> findByBloodType(BloodType bloodType);

    List<Patient> findAllByOrderByIdAsc();

    @Query("""
        SELECT p
        FROM Patient p
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    List<Patient> findPatientsByLastNameLike(@Param("name") String name);

    @Query("""
        SELECT DISTINCT p
        FROM Patient p
        LEFT JOIN FETCH p.familyDoctor
        LEFT JOIN FETCH p.doctors
        ORDER BY p.id
    """)
    List<Patient> findAllWithRelations();

    @Query("""
        SELECT p
        FROM Patient p
        LEFT JOIN FETCH p.familyDoctor
        WHERE p.id = :id
    """)
    Optional<Patient> findByIdWithRelations(@Param("id") Integer id);

    @Query("""
        SELECT DISTINCT p
        FROM Patient p
        LEFT JOIN FETCH p.doctors d
        LEFT JOIN FETCH p.familyDoctor fd
        WHERE p.id = :id
    """)
    Optional<Patient> findByIdWithDoctors(@Param("id") Integer id);

    @Query("""
        SELECT p
        FROM Patient p
        LEFT JOIN FETCH p.owner
        WHERE p.id = :id
    """)
    Optional<Patient> findByIdWithOwner(@Param("id") Integer id);

    @Query("""
        SELECT DISTINCT p
        FROM Patient p
        LEFT JOIN FETCH p.owner
        LEFT JOIN FETCH p.familyDoctor
        LEFT JOIN FETCH p.doctors
        ORDER BY p.id
    """)
    List<Patient> findAllWithRelationsAndOwner();

    @Query("""
        SELECT DISTINCT p
        FROM Patient p
        LEFT JOIN FETCH p.owner
        LEFT JOIN FETCH p.familyDoctor
        LEFT JOIN FETCH p.doctors
        WHERE p.id = :id
    """)
    Optional<Patient> findByIdWithRelationsAndOwner(@Param("id") Integer id);
}