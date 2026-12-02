package com.example.incident.Controller;

import com.example.incident.Model.Notification;
import com.example.incident.Service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;


    @GetMapping("/par-destinataire/{matricule}")
    public List<Notification> findByDestinataire(@PathVariable String matricule) {
        return notificationService.findByDestinataire(matricule);
    }


    @GetMapping("/non-lues/{matricule}")
    public List<Notification> findNonLues(@PathVariable String matricule) {
        return notificationService.findNonLues(matricule);
    }


    @GetMapping("/non-lues/{matricule}/count")
    public Map<String, Long> countNonLues(@PathVariable String matricule) {
        Map<String, Long> result = new HashMap<>();
        result.put("count", notificationService.countNonLues(matricule));
        return result;
    }


    @PutMapping("/{id}/lue")
    public Notification marquerCommeLue(@PathVariable String id) {
        return notificationService.marquerCommeLue(id);
    }
}
