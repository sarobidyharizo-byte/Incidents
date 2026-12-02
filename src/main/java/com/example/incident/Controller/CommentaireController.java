package com.example.incident.Controller;

import com.example.incident.DTO.CommentaireDTO;
import com.example.incident.Model.Commentaire;
import com.example.incident.Service.CommentaireService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidents/{idIncident}/commentaires")
@CrossOrigin(origins = "*")
public class CommentaireController {

    @Autowired
    private CommentaireService commentaireService;


    @GetMapping
    public List<Commentaire> findByIncident(@PathVariable String idIncident) {
        return commentaireService.findByIncident(idIncident);
    }


    @GetMapping("/publics")
    public List<Commentaire> findPublics(@PathVariable String idIncident) {
        return commentaireService.findPublicsByIncident(idIncident);
    }

    @PostMapping
    public ResponseEntity<Commentaire> ajouter(@PathVariable String idIncident,
                                                @RequestBody CommentaireDTO dto) {
        Commentaire commentaire = commentaireService.ajouter(idIncident, dto);
        return new ResponseEntity<>(commentaire, HttpStatus.CREATED);
    }
}
