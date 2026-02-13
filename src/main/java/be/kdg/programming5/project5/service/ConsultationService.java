package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.Consultation;
import be.kdg.programming5.project5.repository.jpa.ConsultationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ConsultationService {
    
    private final ConsultationRepository consultationRepository;

    public void addConsultation(Consultation consultation) {
        consultationRepository.save(consultation);
    }
    
    public Consultation getConsultationById(Integer id) {
        return consultationRepository.findById(id).orElse(null);
    }
}
