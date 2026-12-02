package com.example.incident.Service;

import com.example.incident.DTO.SolutionDTO;
import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Incident;
import com.example.incident.Model.Solution;
import com.example.incident.Repository.IncidentRepository;
import com.example.incident.Repository.SolutionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * RG05 : Un incident ne peut être clôturé sans renseignement de la solution.
 */
@org.springframework.stereotype.Service
public class SolutionService {

    @Autowired
    private SolutionRepository solutionRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private HistoriqueService historiqueService;

    public Optional<Solution> findByIncident(String idIncident) {
        return solutionRepository.findByIncidentIdIncident(idIncident);
    }

    /**
     * Enregistre la solution d'un incident (Étape 7).
     */
    @Transactional
    public Solution creer(String idIncident, SolutionDTO dto) {
        Incident incident = incidentRepository.findById(idIncident)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", idIncident));

        // Vérifier qu'il n'y a pas déjà une solution
        Optional<Solution> existante = solutionRepository.findByIncidentIdIncident(idIncident);
        if (existante.isPresent()) {
            // Mettre à jour la solution existante
            return mettreAJour(existante.get(), dto, idIncident);
        }

        Long seq = solutionRepository.getNextSequenceValue();

        Solution solution = new Solution();
        solution.setIdSolution("SOLUTION_" + String.format("%06d", seq));
        solution.setIncident(incident);
        solution.setDiagnostic(dto.getDiagnostic());
        solution.setActionEffectuee(dto.getActionEffectuee());
        solution.setDescription(dto.getDescription());
        solution.setResultatTest(dto.getResultatTest());
        solution.setCommentaireTechnique(dto.getCommentaireTechnique());
        solution.setAgentMatricule(dto.getAgentMatricule());

        Solution saved = solutionRepository.save(solution);

        // RG06 : Historiser
        historiqueService.enregistrer(idIncident, dto.getAgentMatricule(),
                "SOLUTION", null, null, "Solution renseignée");

        return saved;
    }

    /**
     * Met à jour une solution existante.
     */
    @Transactional
    public Solution mettreAJour(Solution existing, SolutionDTO dto, String idIncident) {
        existing.setDiagnostic(dto.getDiagnostic());
        existing.setActionEffectuee(dto.getActionEffectuee());
        existing.setDescription(dto.getDescription());
        existing.setResultatTest(dto.getResultatTest());
        existing.setCommentaireTechnique(dto.getCommentaireTechnique());
        existing.setAgentMatricule(dto.getAgentMatricule());

        Solution saved = solutionRepository.save(existing);

        // RG06 : Historiser
        historiqueService.enregistrer(idIncident, dto.getAgentMatricule(),
                "SOLUTION", null, null, "Solution modifiée");

        return saved;
    }
}
