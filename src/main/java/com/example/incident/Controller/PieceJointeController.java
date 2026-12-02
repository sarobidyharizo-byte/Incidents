package com.example.incident.Controller;

import com.example.incident.Model.PieceJointe;
import com.example.incident.Service.PieceJointeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/incidents/{idIncident}/pieces-jointes")
@CrossOrigin(origins = "*")
public class PieceJointeController {

    @Autowired
    private PieceJointeService pieceJointeService;

    @GetMapping
    public List<PieceJointe> findByIncident(@PathVariable String idIncident) {
        return pieceJointeService.findByIncident(idIncident);
    }

    @PostMapping
    public ResponseEntity<PieceJointe> upload(@PathVariable String idIncident,
                                               @RequestParam("fichier") MultipartFile file,
                                               @RequestParam String auteurMatricule) throws IOException {
        PieceJointe pj = pieceJointeService.upload(idIncident, file, auteurMatricule);
        return new ResponseEntity<>(pj, HttpStatus.CREATED);
    }


    @GetMapping("/{idPieceJointe}/download")
    public ResponseEntity<byte[]> download(@PathVariable String idIncident,
                                            @PathVariable String idPieceJointe) {
        PieceJointe pj = pieceJointeService.findById(idPieceJointe);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                pj.getTypeMime() != null ? pj.getTypeMime() : "application/octet-stream"));
        headers.setContentDisposition(ContentDisposition.builder("attachment")
                .filename(pj.getNomFichier()).build());
        headers.setContentLength(pj.getTaille() != null ? pj.getTaille() : pj.getContenu().length);

        return new ResponseEntity<>(pj.getContenu(), headers, HttpStatus.OK);
    }

    @DeleteMapping("/{idPieceJointe}")
    public ResponseEntity<Void> supprimer(@PathVariable String idIncident,
                                           @PathVariable String idPieceJointe,
                                           @RequestParam String matricule) {
        pieceJointeService.supprimer(idPieceJointe, matricule);
        return ResponseEntity.noContent().build();
    }
}
