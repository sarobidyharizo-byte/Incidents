package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Incident;
import com.example.incident.Model.PieceJointe;
import com.example.incident.Repository.IncidentRepository;
import com.example.incident.Repository.PieceJointeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@org.springframework.stereotype.Service
public class PieceJointeService {

    @Autowired
    private PieceJointeRepository pieceJointeRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private HistoriqueService historiqueService;

    public List<PieceJointe> findByIncident(String idIncident) {
        return pieceJointeRepository.findByIncidentIdIncident(idIncident);
    }

    public PieceJointe findById(String idPieceJointe) {
        return pieceJointeRepository.findById(idPieceJointe)
                .orElseThrow(() -> new ResourceNotFoundException("PieceJointe", idPieceJointe));
    }

    @Transactional
    public PieceJointe upload(String idIncident, MultipartFile file, String auteurMatricule)
            throws IOException {
        Incident incident = incidentRepository.findById(idIncident)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", idIncident));

        Long seq = pieceJointeRepository.getNextSequenceValue();

        PieceJointe pj = new PieceJointe();
        pj.setIdPieceJointe("PIECE_JOINTE_" + String.format("%06d", seq));
        pj.setIncident(incident);
        pj.setNomFichier(file.getOriginalFilename());
        pj.setTypeMime(file.getContentType());
        pj.setTaille(file.getSize());
        pj.setContenu(file.getBytes());
        pj.setAuteurMatricule(auteurMatricule);

        PieceJointe saved = pieceJointeRepository.save(pj);

        // RG06 : Historiser
        historiqueService.enregistrer(idIncident, auteurMatricule,
                "PIECE_JOINTE", null, null,
                "Pièce jointe ajoutée : " + file.getOriginalFilename());

        return saved;
    }

    @Transactional
    public void supprimer(String idPieceJointe, String matricule) {
        PieceJointe pj = findById(idPieceJointe);
        String idIncident = pj.getIncident().getIdIncident();
        String nomFichier = pj.getNomFichier();

        pieceJointeRepository.delete(pj);

        // RG06 : Historiser
        historiqueService.enregistrer(idIncident, matricule,
                "PIECE_JOINTE", null, nomFichier, "Pièce jointe supprimée");
    }
}
