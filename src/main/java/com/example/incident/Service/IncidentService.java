package com.example.incident.Service;

import com.example.incident.DTO.*;
import com.example.incident.Exception.*;
import com.example.incident.Model.*;
import com.example.incident.Model.Module;
import com.example.incident.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.*;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;    



@org.springframework.stereotype.Service
public class IncidentService {


    private static final Map<String, Set<String>> TRANSITIONS = new HashMap<>();
    static {
        TRANSITIONS.put("NOUVEAU",  new HashSet<>(Arrays.asList("AFFECTE")));
        TRANSITIONS.put("AFFECTE",  new HashSet<>(Arrays.asList("EN_COURS")));
        TRANSITIONS.put("EN_COURS", new HashSet<>(Arrays.asList("RESOLU", "RATTACHE")));
        TRANSITIONS.put("RATTACHE", new HashSet<>(Arrays.asList("RESOLU")));
        TRANSITIONS.put("RESOLU",   new HashSet<>(Arrays.asList("CLOTURE")));
        TRANSITIONS.put("CLOTURE",  new HashSet<>(Arrays.asList("REOUVERT")));
        TRANSITIONS.put("REOUVERT", new HashSet<>(Arrays.asList("EN_COURS")));
    }

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired private IncidentRepository incidentRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private ModuleRepository moduleRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private PrioriteRepository prioriteRepository;
    @Autowired private StatutRepository statutRepository;
    @Autowired private CauseRepository causeRepository;
    @Autowired private ServiceEntityRepository serviceEntityRepository;
    @Autowired private SolutionRepository solutionRepository;
    @Autowired private ProfilAgentRepository profilAgentRepository;
    @Autowired private ConnaissanceRepository connaissanceRepository;
   
    @Autowired private ResponsableApplicationRepository responsableApplicationRepository;
    @Autowired private HistoriqueService historiqueService;
    @Autowired private NotificationService notificationService;


    @Transactional
    public Incident creer(IncidentCreateDTO dto) {


        List<String> manquants = new ArrayList<>();
        if (isBlank(dto.getObjet()))              manquants.add("Objet");
        if (isBlank(dto.getDescription()))        manquants.add("Description");
        if (dto.getDateSurvenance() == null)      manquants.add("Date de survenance");
        if (isBlank(dto.getDeclarantMatricule())) manquants.add("Déclarant");
        if (isBlank(dto.getServiceCode()))        manquants.add("Service");
        if (isBlank(dto.getUrgenceDeclarant()))   manquants.add("Urgence");
        if (isBlank(dto.getIdApplication()))      manquants.add("Application");
        if (isBlank(dto.getIdSection()))        manquants.add("Catégorie");
        if (isBlank(dto.getIdPriorite()))         manquants.add("Priorité");
        if (!manquants.isEmpty()) {
            throw new ChampsObligatoiresException(manquants);
        }

   
        Application app = applicationRepository.findById(dto.getIdApplication())
                .orElseThrow(() -> new ResourceNotFoundException("Application", dto.getIdApplication()));

        ServiceEntity service = serviceEntityRepository.findById(dto.getServiceCode())
                .orElseThrow(() -> new ResourceNotFoundException("Service", dto.getServiceCode()));

        Section section = sectionRepository.findById(dto.getIdSection())
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie", dto.getIdSection()));

        Priorite priorite = prioriteRepository.findById(dto.getIdPriorite())
                .orElseThrow(() -> new ResourceNotFoundException("Priorité", dto.getIdPriorite()));

        Statut statutNouveau = statutRepository.findById("NOUVEAU")
                .orElseThrow(() -> new ResourceNotFoundException("Statut", "NOUVEAU"));


        Module module = null;
        if (!isBlank(dto.getIdModule())) {
            module = moduleRepository.findById(dto.getIdModule())
                    .orElseThrow(() -> new ResourceNotFoundException("Module", dto.getIdModule()));
        }


        Long seqId  = incidentRepository.getNextIdSequence();
        Long seqNum = incidentRepository.getNextNumeroSequence();
        String idIncident     = "INCIDENT_" + String.format("%06d", seqId);
        String numeroIncident = "INC-" + new SimpleDateFormat("yyyy").format(new Date())
                                + "-" + String.format("%06d", seqNum);


        Incident incident = new Incident();
        incident.setIdIncident(idIncident);
        incident.setNumeroIncident(numeroIncident);
        incident.setObjet(dto.getObjet());
        incident.setDescription(dto.getDescription());
        incident.setDateSurvenance(dto.getDateSurvenance());
        incident.setDeclarantMatricule(dto.getDeclarantMatricule());
        incident.setService(service);
        incident.setUrgenceDeclarant(dto.getUrgenceDeclarant());
        incident.setApplication(app);
        incident.setModule(module);
        incident.setSection(section);
        incident.setPriorite(priorite);
        incident.setStatut(statutNouveau);
        incident.setUserInsert(dto.getDeclarantMatricule());

        Incident saved = incidentRepository.save(incident);


        historiqueService.enregistrer(idIncident, dto.getDeclarantMatricule(),
                "CREATION", null, null, "NOUVEAU");


        List<ProfilAgent> supports = profilAgentRepository.findByProfilAndActif("S", "O");
        for (ProfilAgent sup : supports) {
            notificationService.creerNotification(idIncident, sup.getMatricule(),
                    "DECLARATION",
                    "Nouvel incident déclaré : " + numeroIncident + " – " + dto.getObjet());
        }

        Set<String> dejaPrevenus = new HashSet<>();
        for (ProfilAgent sup : supports) {
            dejaPrevenus.add(sup.getMatricule());
        }
        for (ResponsableApplication responsable
                : responsableApplicationRepository.findByApplicationIdApplication(saved.getApplication().getIdApplication())) {
            if (responsable.getDateFin() == null
                    && responsable.getMatricule() != null
                    && dejaPrevenus.add(responsable.getMatricule())) {
                notificationService.creerNotification(idIncident, responsable.getMatricule(),
                        "DECLARATION",
                        "Nouvel incident sur votre application " + saved.getApplication().getNom()
                                + " : " + numeroIncident + " – " + dto.getObjet());
            }
        }

        return saved;
    }


    public List<Incident> findAll() {
        return incidentRepository.findAll();
    }

    public Incident findById(String id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(id));
    }

    public Incident findByNumero(String numero) {
        return incidentRepository.findByNumeroIncident(numero)
                .orElseThrow(() -> new IncidentNotFoundException(numero));
    }

public List<Incident> rechercher(IncidentRechercheDTO criteres) {
        StringBuilder jpql = new StringBuilder("SELECT i FROM Incident i WHERE 1 = 1");
        Map<String, Object> parametres = new HashMap<>();
 
        if (!isBlank(criteres.getNumero())) {
            jpql.append(" AND UPPER(i.numeroIncident) LIKE :numero");
            parametres.put("numero", "%" + criteres.getNumero().trim().toUpperCase() + "%");
        }
        if (!isBlank(criteres.getCodeStatut())) {
            jpql.append(" AND i.statut.codeStatut = :codeStatut");
            parametres.put("codeStatut", criteres.getCodeStatut().trim());
        }
        if (!isBlank(criteres.getIdApplication())) {
            jpql.append(" AND i.application.idApplication = :idApplication");
            parametres.put("idApplication", criteres.getIdApplication().trim());
        }
        if (!isBlank(criteres.getDeclarantMatricule())) {
            jpql.append(" AND i.declarantMatricule = :declarant");
            parametres.put("declarant", criteres.getDeclarantMatricule().trim());
        }
        if (!isBlank(criteres.getServiceCode())) {
            jpql.append(" AND i.service.codeService = :serviceCode");
            parametres.put("serviceCode", criteres.getServiceCode().trim());
        }
        if (criteres.getDateDebut() != null) {
            jpql.append(" AND i.dateCreation >= :dateDebut");
            parametres.put("dateDebut", criteres.getDateDebut());
        }
        if (criteres.getDateFin() != null) {
            jpql.append(" AND i.dateCreation <= :dateFin");
            parametres.put("dateFin", criteres.getDateFin());
        }
        jpql.append(" ORDER BY i.dateCreation DESC");
 
        TypedQuery<Incident> requete = entityManager.createQuery(jpql.toString(), Incident.class);
        for (Map.Entry<String, Object> parametre : parametres.entrySet()) {
            requete.setParameter(parametre.getKey(), parametre.getValue());
        }
        return requete.getResultList();
    }


    public List<Incident> findByProfil(String matricule) {
        ProfilAgent profil = profilAgentRepository.findById(matricule).orElse(null);
        if (profil == null) {
            return Collections.emptyList();
        }
        switch (profil.getProfil()) {
            case "D": 
                return incidentRepository.findByDeclarantMatricule(matricule);
            case "S": 
                return incidentRepository.findByAgentTraitement(matricule);
            case "R":
                return incidentRepository.findAll();
            default:
                return Collections.emptyList();
        }
    }



    @Transactional
    public Incident mettreAJour(String id, IncidentUpdateDTO dto) {
        Incident incident = findById(id);

        ProfilAgent profil = profilAgentRepository.findById(dto.getUserMaj()).orElse(null);
        if (profil != null && "D".equals(profil.getProfil()) && !"NOUVEAU".equals(incident.getStatut().getCodeStatut())) {
            throw new AccesNonAutoriseException("Un déclarant ne peut modifier un incident qu'avant sa prise en charge.");
        }

        if (dto.getObjet() != null) {
            historiqueService.enregistrer(id, dto.getUserMaj(), "MODIFICATION",
                    "OBJET", incident.getObjet(), dto.getObjet());
            incident.setObjet(dto.getObjet());
        }
        if (dto.getDescription() != null) {
            incident.setDescription(dto.getDescription());
        }
        if (dto.getDateSurvenance() != null) {
            incident.setDateSurvenance(dto.getDateSurvenance());
        }
        if (dto.getUrgenceDeclarant() != null) {
            incident.setUrgenceDeclarant(dto.getUrgenceDeclarant());
        }


        if (dto.getIdApplication() != null &&
                !dto.getIdApplication().equals(incident.getApplication().getIdApplication())) {
            Application newApp = applicationRepository.findById(dto.getIdApplication())
                    .orElseThrow(() -> new ResourceNotFoundException("Application", dto.getIdApplication()));
            historiqueService.enregistrer(id, dto.getUserMaj(), "MODIFICATION",
                    "APPLICATION",
                    incident.getApplication().getIdApplication(),
                    dto.getIdApplication());
            incident.setApplication(newApp);
        }


        if (dto.getIdModule() != null) {
            Module mod = moduleRepository.findById(dto.getIdModule())
                    .orElseThrow(() -> new ResourceNotFoundException("Module", dto.getIdModule()));
            String ancienModule = incident.getModule() != null ? incident.getModule().getIdModule() : null;
            historiqueService.enregistrer(id, dto.getUserMaj(), "MODIFICATION",
                    "MODULE", ancienModule, dto.getIdModule());
            incident.setModule(mod);
        }


        if (dto.getIdSection() != null) {
            Section cat = sectionRepository.findById(dto.getIdSection())
                    .orElseThrow(() -> new ResourceNotFoundException("Catégorie", dto.getIdSection()));
            String ancienneCat = incident.getSection() != null ? incident.getSection().getIdSection() : null;
            historiqueService.enregistrer(id, dto.getUserMaj(), "MODIFICATION",
                    "CATEGORIE", ancienneCat, dto.getIdSection());
            incident.setSection(cat);
        }


        if (dto.getIdPriorite() != null) {
            Priorite pri = prioriteRepository.findById(dto.getIdPriorite())
                    .orElseThrow(() -> new ResourceNotFoundException("Priorité", dto.getIdPriorite()));
            String anciennePri = incident.getPriorite() != null ? incident.getPriorite().getIdPriorite() : null;
            historiqueService.enregistrer(id, dto.getUserMaj(), "MODIFICATION",
                    "PRIORITE", anciennePri, dto.getIdPriorite());
            incident.setPriorite(pri);
        }


        if (dto.getIdCause() != null) {
            Cause cause = causeRepository.findById(dto.getIdCause())
                    .orElseThrow(() -> new ResourceNotFoundException("Cause", dto.getIdCause()));
            String ancienneCause = incident.getCause() != null ? incident.getCause().getIdCause() : null;
            historiqueService.enregistrer(id, dto.getUserMaj(), "MODIFICATION",
                    "CAUSE", ancienneCause, dto.getIdCause());
            incident.setCause(cause);
        }

        incident.setUserMaj(dto.getUserMaj());
        return incidentRepository.save(incident);
    }


    @Transactional
    public Incident changerStatut(String idIncident, String nouveauStatut, String matricule) {
        Incident incident = findById(idIncident);
        
        ProfilAgent profil = profilAgentRepository.findById(matricule).orElse(null);
        if (profil != null && "D".equals(profil.getProfil())) {
            throw new AccesNonAutoriseException("Seul un agent support ou un responsable peut modifier le statut d'un incident.");
        }

        String ancienStatut = incident.getStatut().getCodeStatut();


        Set<String> cibles = TRANSITIONS.get(ancienStatut);
        if (cibles == null || !cibles.contains(nouveauStatut)) {
            throw new TransitionStatutInvalideException(ancienStatut, nouveauStatut);
        }

        Statut statut = statutRepository.findById(nouveauStatut)
                .orElseThrow(() -> new ResourceNotFoundException("Statut", nouveauStatut));

        incident.setStatut(statut);
        incident.setUserMaj(matricule);


        if ("RESOLU".equals(nouveauStatut)) {
            incident.setDateResolution(new Date());
        }

        Incident saved = incidentRepository.save(incident);


        historiqueService.enregistrer(idIncident, matricule,
                "STATUT", "CODE_STATUT", ancienStatut, nouveauStatut);


        if ("RESOLU".equals(nouveauStatut)) {
            notificationService.creerNotification(idIncident, incident.getDeclarantMatricule(),
                    "RESOLUTION",
                    "L'incident " + incident.getNumeroIncident() + " a été résolu.");
        }

        return saved;
    }


    @Transactional
    public Incident cloturer(String idIncident, ClotureDTO dto) {
        ProfilAgent profil = profilAgentRepository.findById(dto.getMatricule()).orElse(null);
        if (profil == null || !"R".equals(profil.getProfil())) {
            throw new AccesNonAutoriseException("Seul un responsable peut clôturer un incident.");
        }

        Incident incident = findById(idIncident);
        String ancienStatut = incident.getStatut().getCodeStatut();


        if (!"RESOLU".equals(ancienStatut)) {
            throw new TransitionStatutInvalideException(ancienStatut, "CLOTURE");
        }


        Optional<Solution> solution = solutionRepository.findByIncidentIdIncident(idIncident);
        if (!solution.isPresent()) {
            throw new ClotureImpossibleException(
                    "La solution apportée est obligatoire pour clôturer l'incident.");
        }


        Solution sol = solution.get();
        if (isBlank(sol.getDescription())) {
            throw new ClotureImpossibleException(
                    "La description de la solution est obligatoire pour clôturer l'incident.");
        }

        Statut statutCloture = statutRepository.findById("CLOTURE")
                .orElseThrow(() -> new ResourceNotFoundException("Statut", "CLOTURE"));

        incident.setStatut(statutCloture);
        incident.setDateCloture(new Date());
        incident.setUserMaj(dto.getMatricule());

        Incident saved = incidentRepository.save(incident);


        historiqueService.enregistrer(idIncident, dto.getMatricule(),
                "CLOTURE", "CODE_STATUT", ancienStatut, "CLOTURE");


        notificationService.creerNotification(idIncident, incident.getDeclarantMatricule(),
                "CLOTURE",
                "L'incident " + incident.getNumeroIncident() + " a été clôturé avec succès.");

        return saved;
    }

    private void notifierReouverture(Incident incident, String auteur, String motif) {
        String extrait = motif == null ? "" : motif.trim().replaceAll("\\s+", " ");
        if (extrait.length() > 150) {
            extrait = extrait.substring(0, 149) + "…";
        }
        String message = "Incident " + incident.getNumeroIncident() + " réouvert : " + extrait;
 
        Set<String> destinataires = new LinkedHashSet<>();
        destinataires.add(incident.getAgentTraitement());
        for (ResponsableApplication responsable
                : responsableApplicationRepository.findByApplicationIdApplication(incident.getApplication().getIdApplication())) {
            if (responsable.getDateFin() == null) {
                destinataires.add(responsable.getMatricule());
            }
        }
        for (String destinataire : destinataires) {
            if (destinataire != null && !destinataire.trim().isEmpty() && !destinataire.equals(auteur)) {
                notificationService.creerNotification(incident.getIdIncident(), destinataire, "REOUVERTURE", message);
            }
        }
    }

 
    @Transactional
    public Incident rouvrir(String idIncident, ReouvertureDTO dto) {
        Incident incident = findById(idIncident);
        String ancienStatut = incident.getStatut().getCodeStatut();


        if (!"CLOTURE".equals(ancienStatut)) {
            throw new TransitionStatutInvalideException(ancienStatut, "REOUVERT");
        }


        ProfilAgent profil = profilAgentRepository.findById(dto.getMatricule())
                .orElseThrow(() -> new ReouvertureNonAutoriseeException(
                        "Profil agent introuvable pour le matricule : " + dto.getMatricule()));

        if (!"O".equals(profil.getDroitReouverture())) {
            throw new ReouvertureNonAutoriseeException(
                    "Vous n'êtes pas autorisé à réouvrir cet incident.");
        }

        if (isBlank(dto.getMotifReouverture())) {
            throw new ChampsObligatoiresException(
                    Collections.singletonList("Motif de réouverture"));
        }

        Statut statutReouvert = statutRepository.findById("REOUVERT")
                .orElseThrow(() -> new ResourceNotFoundException("Statut", "REOUVERT"));

        incident.setStatut(statutReouvert);
        incident.setMotifReouverture(dto.getMotifReouverture());
        incident.setDateCloture(null);
        incident.setDateResolution(null);
        incident.setUserMaj(dto.getMatricule());

        Incident saved = incidentRepository.save(incident);


        historiqueService.enregistrer(idIncident, dto.getMatricule(),
                "REOUVERTURE", "CODE_STATUT", "CLOTURE", "REOUVERT");


        if (!isBlank(dto.getCommentaire())) {
            historiqueService.enregistrer(idIncident, dto.getMatricule(),
                    "COMMENTAIRE_REOUVERTURE", null, null, dto.getCommentaire());
        }

        if (!isBlank(dto.getDescriptionNouveauProbleme())) {
            historiqueService.enregistrer(idIncident, dto.getMatricule(),
                    "DESCRIPTION_REOUVERTURE", null, null, dto.getDescriptionNouveauProbleme());
        }

        notifierReouverture(saved, dto.getMatricule(), dto.getMotifReouverture());

        return saved;
    }


    @Transactional
    public Incident rattacherConnaissance(String idIncident, String idConnaissance, String matricule) {
        Incident incident = findById(idIncident);

        Connaissance connaissance = connaissanceRepository.findById(idConnaissance)
                .orElseThrow(() -> new ResourceNotFoundException("Connaissance", idConnaissance));

        incident.setConnaissance(connaissance);

  
        if ("EN_COURS".equals(incident.getStatut().getCodeStatut())) {
            Statut statutRattache = statutRepository.findById("RATTACHE")
                    .orElseThrow(() -> new ResourceNotFoundException("Statut", "RATTACHE"));
            incident.setStatut(statutRattache);

            historiqueService.enregistrer(idIncident, matricule,
                    "STATUT", "CODE_STATUT", "EN_COURS", "RATTACHE");
        }


        connaissance.setNbRattachements(connaissance.getNbRattachements() + 1);
        connaissanceRepository.save(connaissance);

        incident.setUserMaj(matricule);
        Incident saved = incidentRepository.save(incident);


        historiqueService.enregistrer(idIncident, matricule,
                "RATTACHEMENT", "ID_CONNAISSANCE", null, idConnaissance);

        return saved;
    }


    @Transactional
    public Incident lierIncidentParent(String idIncident, String idIncidentParent, String matricule) {
        Incident incident = findById(idIncident);
        Incident parent = findById(idIncidentParent);

        incident.setIncidentParent(parent);
        incident.setUserMaj(matricule);
        Incident saved = incidentRepository.save(incident);

  
        historiqueService.enregistrer(idIncident, matricule,
                "RECURRENCE", "ID_INCIDENT_PARENT", null, idIncidentParent);

        return saved;
    }


    public List<Incident> findIncidentsRecurrents(String idIncidentParent) {
        Incident incident = findById(idIncidentParent);
        Set<String> idsExclus = Collections.singleton(idIncidentParent);
        List<IncidentMatch> matches = trouverIncidentsSimilaires(incident, 0.20, idsExclus);
        Map<String, Incident> recurrents = new LinkedHashMap<>();

        for (Incident enfant : incidentRepository.findByIncidentParentIdIncident(idIncidentParent)) {
            recurrents.put(enfant.getIdIncident(), enfant);
        }
        for (IncidentMatch match : matches) {
            recurrents.put(match.incident.getIdIncident(), match.incident);
        }
        return new ArrayList<>(recurrents.values());
    }

    public List<IncidentRecurrenceDTO> suggererRecurrences(String idIncident, double seuil) {
        if (seuil < 0 || seuil > 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le seuil de similarité doit être compris entre 0 et 1.");
        }

        Incident incident = findById(idIncident);
        List<IncidentMatch> matches = trouverIncidentsSimilaires(
                incident, seuil, Collections.singleton(idIncident));
        List<IncidentRecurrenceDTO> suggestions = new ArrayList<>();

        List<String> idsIncidents = new ArrayList<>();
        for (IncidentMatch match : matches) {
            idsIncidents.add(match.incident.getIdIncident());
        }
        Map<String, Solution> solutionsParIncident = new HashMap<>();
        if (!idsIncidents.isEmpty()) {
            for (Solution solution : solutionRepository.findByIncidentIdIncidentIn(idsIncidents)) {
                solutionsParIncident.put(solution.getIncident().getIdIncident(), solution);
            }
        }

        for (IncidentMatch match : matches) {
            Incident precedent = match.incident;
            Solution solution = solutionsParIncident.get(precedent.getIdIncident());
            suggestions.add(new IncidentRecurrenceDTO(
                    "INCIDENT",
                    arrondirPourcentage(match.score),
                    precedent.getIdIncident(),
                    precedent.getNumeroIncident(),
                    precedent.getObjet(),
                    precedent.getDescription(),
                    precedent.getApplication().getIdApplication(),
                    precedent.getApplication().getNom(),
                    null,
                    null,
                    precedent.getCause() == null ? null : precedent.getCause().getLibelle(),
                    solution == null ? null : solution.getDiagnostic(),
                    solution == null ? null : solution.getActionEffectuee(),
                    solution == null ? null : solution.getDescription(),
                    solution == null ? null : solution.getResultatTest(),
                    solution == null ? null : solution.getCommentaireTechnique(),
                    null));
        }

        String idApplication = incident.getApplication().getIdApplication();
        for (Connaissance connaissance : connaissanceRepository.findByActif("O")) {
            if (connaissance.getApplication() == null
                    || !idApplication.equals(connaissance.getApplication().getIdApplication())) {
                continue;
            }

            double score = calculerSimilarite(
                    texteIncident(incident),
                    concatener(connaissance.getTitre(), connaissance.getProbleme(),
                            connaissance.getMotsCles(), connaissance.getCause()));
            if (score >= seuil) {
                suggestions.add(new IncidentRecurrenceDTO(
                        "CONNAISSANCE",
                        arrondirPourcentage(score),
                        connaissance.getIdIncidentOrigine(),
                        null,
                        connaissance.getTitre(),
                        connaissance.getProbleme(),
                        idApplication,
                        connaissance.getApplication().getNom(),
                        connaissance.getIdConnaissance(),
                        connaissance.getTitre(),
                        connaissance.getCause(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        connaissance.getSolution()));
            }
        }

        suggestions.sort((a, b) -> Double.compare(b.getSimilarite(), a.getSimilarite()));
        return suggestions;
    }

    public List<GroupeIncidentsRecurrentDTO> listerGroupesRecurrents(
            double seuil, int minimumOccurrences) {
        if (seuil < 0 || seuil > 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le seuil de similarité doit être compris entre 0 et 1.");
        }
        if (minimumOccurrences < 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le nombre minimum d'occurrences doit être supérieur ou égal à 2.");
        }

        List<Incident> incidents = new ArrayList<>(incidentRepository.findAll());
        incidents.sort((a, b) -> {
            Date dateA = a.getDateCreation();
            Date dateB = b.getDateCreation();
            if (dateA == null) return dateB == null ? 0 : 1;
            if (dateB == null) return -1;
            return dateB.compareTo(dateA);
        });

        UnionFind groupes = new UnionFind(incidents.size());
        Map<String, Integer> indexParId = new HashMap<>();
        Map<String, List<Integer>> incidentsParTerme = new HashMap<>();
        for (int i = 0; i < incidents.size(); i++) {
            Incident incident = incidents.get(i);
            indexParId.put(incident.getIdIncident(), i);
            Set<String> termes = extraireTermes(texteIncident(incident));
            for (String terme : termes) {
                incidentsParTerme.computeIfAbsent(terme, key -> new ArrayList<>()).add(i);
            }
        }

        Map<Long, Double> similarites = new HashMap<>();
        Set<Long> pairesComparees = new HashSet<>();
        for (List<Integer> indices : incidentsParTerme.values()) {
            for (int a = 0; a < indices.size(); a++) {
                for (int b = a + 1; b < indices.size(); b++) {
                    int premier = indices.get(a);
                    int second = indices.get(b);
                    long cle = clePaire(premier, second);
                    if (!pairesComparees.add(cle)) {
                        continue;
                    }

                    Incident incidentA = incidents.get(premier);
                    Incident incidentB = incidents.get(second);
                    double score = calculerSimilarite(
                            texteIncident(incidentA), texteIncident(incidentB));
                    score = ajouterBonusContexte(incidentA, incidentB, score);
                    if (score >= seuil) {
                        groupes.union(premier, second);
                        similarites.put(cle, score);
                    }
                }
            }
        }

        for (int i = 0; i < incidents.size(); i++) {
            Incident parent = incidents.get(i).getIncidentParent();
            if (parent != null && indexParId.containsKey(parent.getIdIncident())) {
                int parentIndex = indexParId.get(parent.getIdIncident());
                long cle = clePaire(i, parentIndex);
                groupes.union(i, parentIndex);
                similarites.put(cle, 1.0);
            }
        }

        Map<Integer, List<Integer>> indicesParGroupe = new HashMap<>();
        for (int i = 0; i < incidents.size(); i++) {
            indicesParGroupe.computeIfAbsent(groupes.find(i), key -> new ArrayList<>()).add(i);
        }

        List<String> idsIncidentsRetenus = new ArrayList<>();
        for (List<Integer> membres : indicesParGroupe.values()) {
            if (membres.size() >= minimumOccurrences) {
                for (Integer membre : membres) {
                    idsIncidentsRetenus.add(incidents.get(membre).getIdIncident());
                }
            }
        }
        Map<String, Solution> solutionsParIncident = new HashMap<>();
        if (!idsIncidentsRetenus.isEmpty()) {
            for (Solution solution : solutionRepository.findByIncidentIdIncidentIn(idsIncidentsRetenus)) {
                solutionsParIncident.put(solution.getIncident().getIdIncident(), solution);
            }
        }

        List<GroupeIncidentsRecurrentDTO> resultat = new ArrayList<>();
        for (List<Integer> membres : indicesParGroupe.values()) {
            if (membres.size() < minimumOccurrences) {
                continue;
            }

            List<IncidentRecurrenceDTO> details = new ArrayList<>();
            double sommeSimilarites = 0;
            int nombreRelations = 0;
            for (int i = 0; i < membres.size(); i++) {
                int indexIncident = membres.get(i);
                Incident incident = incidents.get(indexIncident);
                double meilleureSimilarite = 0;
                for (int j = 0; j < membres.size(); j++) {
                    if (i == j) continue;
                    double score = similarites.getOrDefault(
                            clePaire(indexIncident, membres.get(j)), 0.0);
                    if (score > 0) {
                        sommeSimilarites += score;
                        nombreRelations++;
                        meilleureSimilarite = Math.max(meilleureSimilarite, score);
                    }
                }
                details.add(creerDetailRecurrence(
                        incident, meilleureSimilarite, solutionsParIncident));
            }

            Incident reference = incidents.get(membres.get(0));
            double moyenne = nombreRelations == 0 ? 0 : sommeSimilarites / nombreRelations;
            resultat.add(new GroupeIncidentsRecurrentDTO(
                    membres.size(),
                    arrondirPourcentage(moyenne),
                    reference.getObjet(),
                    reference.getDescription(),
                    details));
        }

        resultat.sort((a, b) -> {
            int parNombre = Integer.compare(b.getNombreIncidents(), a.getNombreIncidents());
            return parNombre != 0 ? parNombre
                    : Double.compare(b.getSimilariteMoyenne(), a.getSimilariteMoyenne());
        });
        return resultat;
    }

    private IncidentRecurrenceDTO creerDetailRecurrence(
            Incident incident, double similarite, Map<String, Solution> solutionsParIncident) {
        Solution solution = solutionsParIncident.get(incident.getIdIncident());
        return new IncidentRecurrenceDTO(
                "INCIDENT",
                arrondirPourcentage(similarite),
                incident.getIdIncident(),
                incident.getNumeroIncident(),
                incident.getObjet(),
                incident.getDescription(),
                incident.getApplication() == null ? null : incident.getApplication().getIdApplication(),
                incident.getApplication() == null ? null : incident.getApplication().getNom(),
                null,
                null,
                incident.getCause() == null ? null : incident.getCause().getLibelle(),
                solution == null ? null : solution.getDiagnostic(),
                solution == null ? null : solution.getActionEffectuee(),
                solution == null ? null : solution.getDescription(),
                solution == null ? null : solution.getResultatTest(),
                solution == null ? null : solution.getCommentaireTechnique(),
                null);
    }

    private double ajouterBonusContexte(Incident incident, Incident candidat, double score) {
        if (incident.getApplication() != null && candidat.getApplication() != null
                && incident.getApplication().getIdApplication()
                .equals(candidat.getApplication().getIdApplication())) {
            score += 0.10;
        }
        if (incident.getModule() != null && candidat.getModule() != null
                && incident.getModule().getIdModule().equals(candidat.getModule().getIdModule())) {
            score += 0.05;
        }
        if (incident.getSection() != null && candidat.getSection() != null
                && incident.getSection().getIdSection().equals(candidat.getSection().getIdSection())) {
            score += 0.05;
        }
        return Math.min(score, 1.0);
    }

    private long clePaire(int indexA, int indexB) {
        int premier = Math.min(indexA, indexB);
        int second = Math.max(indexA, indexB);
        return ((long) premier << 32) | (second & 0xffffffffL);
    }

    private List<IncidentMatch> trouverIncidentsSimilaires(
            Incident incident, double seuil, Set<String> idsExclus) {
        String texteRecherche = texteIncident(incident);
        List<Incident> candidats = incidentRepository.findAll();
        List<IncidentMatch> matches = new ArrayList<>();

        for (Incident candidat : candidats) {
            if (idsExclus.contains(candidat.getIdIncident())) {
                continue;
            }

            double score = calculerSimilarite(texteRecherche, texteIncident(candidat));
            if (candidat.getApplication() != null && incident.getApplication() != null
                    && candidat.getApplication().getIdApplication()
                    .equals(incident.getApplication().getIdApplication())) {
                score += 0.10;
            }
            if (candidat.getModule() != null && incident.getModule() != null
                    && candidat.getModule().getIdModule().equals(incident.getModule().getIdModule())) {
                score += 0.05;
            }
            if (candidat.getSection() != null && incident.getSection() != null
                    && candidat.getSection().getIdSection().equals(incident.getSection().getIdSection())) {
                score += 0.05;
            }
            score = Math.min(score, 1.0);
            if (score >= seuil) {
                matches.add(new IncidentMatch(candidat, score));
            }
        }

        matches.sort((a, b) -> Double.compare(b.score, a.score));
        return matches;
    }

    private String texteIncident(Incident incident) {
        return concatener(incident.getObjet(), incident.getDescription(),
                incident.getCause() == null ? null : incident.getCause().getLibelle());
    }

    private String concatener(String... valeurs) {
        StringBuilder texte = new StringBuilder();
        for (String valeur : valeurs) {
            if (valeur != null && !valeur.trim().isEmpty()) {
                texte.append(' ').append(valeur);
            }
        }
        return texte.toString();
    }

    private double calculerSimilarite(String texteRecherche, String texteCandidat) {
        Set<String> termesRecherche = extraireTermes(texteRecherche);
        Set<String> termesCandidat = extraireTermes(texteCandidat);
        if (termesRecherche.isEmpty() || termesCandidat.isEmpty()) {
            return 0;
        }

        Set<String> communs = new HashSet<>(termesRecherche);
        communs.retainAll(termesCandidat);
        return (2.0 * communs.size()) / (termesRecherche.size() + termesCandidat.size());
    }

    private Set<String> extraireTermes(String texte) {
        String normalise = Normalizer.normalize(texte == null ? "" : texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ");
        Set<String> termes = new HashSet<>();
        for (String terme : normalise.trim().split("\\s+")) {
            if (terme.length() > 2 && !MOTS_VIDES.contains(terme)) {
                termes.add(terme);
            }
        }
        return termes;
    }

    private double arrondirPourcentage(double score) {
        return Math.round(score * 1000.0) / 10.0;
    }

    private static final Set<String> MOTS_VIDES = new HashSet<>(Arrays.asList(
            "avec", "dans", "pour", "sans", "sur", "par", "une", "des", "les", "est",
            "qui", "que", "aux", "son", "ses", "pas", "plus", "mais", "donc", "elle",
            "ils", "nous", "vous", "leur", "leurs", "cet", "cette", "cela", "etre",
            "avoir", "fait", "faire", "probleme", "incident", "application"));

    private static class IncidentMatch {
        private final Incident incident;
        private final double score;

        private IncidentMatch(Incident incident, double score) {
            this.incident = incident;
            this.score = score;
        }
    }

    private static class UnionFind {
        private final int[] parent;
        private final byte[] rang;

        private UnionFind(int taille) {
            parent = new int[taille];
            rang = new byte[taille];
            for (int i = 0; i < taille; i++) {
                parent[i] = i;
            }
        }

        private int find(int element) {
            if (parent[element] != element) {
                parent[element] = find(parent[element]);
            }
            return parent[element];
        }

        private void union(int elementA, int elementB) {
            int racineA = find(elementA);
            int racineB = find(elementB);
            if (racineA == racineB) {
                return;
            }
            if (rang[racineA] < rang[racineB]) {
                parent[racineA] = racineB;
            } else if (rang[racineA] > rang[racineB]) {
                parent[racineB] = racineA;
            } else {
                parent[racineB] = racineA;
                rang[racineA]++;
            }
        }
    }


    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
