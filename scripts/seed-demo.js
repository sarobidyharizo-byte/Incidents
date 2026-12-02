#!/usr/bin/env node
/*
 * Jeu de données de DÉMONSTRATION : gestion des incidents.
 *
 * Il passe par l'API du backend (et non par du SQL) : les règles, les identifiants, l'historique
 * et les notifications sont donc exactement ceux de l'application.
 *
 * ⚠ À lancer UNIQUEMENT sur la base locale de démonstration, jamais sur la base de l'entreprise.
 *
 * Utilisation (backend démarré) :
 *     node seed-demo.js --confirmer
 *
 * Options / variables d'environnement :
 *     API=http://localhost:8085/api    adresse de l'API (défaut ci-contre)
 *     DEMO_R, DEMO_S1, DEMO_S2, DEMO_D1, DEMO_D2, DEMO_D3   matricules des comptes de démonstration
 *     --force                          continuer même si la base contient déjà des incidents
 */
'use strict';

const http = require('http');
const https = require('https');
const { URL } = require('url');

const API = (process.env.API || 'http://localhost:8085/api').replace(/\/$/, '');
const ARGS = process.argv.slice(2);
const CONFIRME = ARGS.indexOf('--confirmer') >= 0;
const FORCE = ARGS.indexOf('--force') >= 0;

// Comptes de démonstration (remplacez par vos vrais matricules si vous voulez entrer avec l'un d'eux)
const MAT = {
  R: process.env.DEMO_R || 'R001',   // responsable
  S1: process.env.DEMO_S1 || 'S001', // agents support
  S2: process.env.DEMO_S2 || 'S002',
  D1: process.env.DEMO_D1 || 'D001', // déclarants
  D2: process.env.DEMO_D2 || 'D002',
  D3: process.env.DEMO_D3 || 'D003',
};

// ------------------------------------------------------------------ outils

function requete(methode, chemin, corps) {
  return new Promise(function (resolve, reject) {
    let url;
    try { url = new URL(API + chemin); } catch (e) { return reject(e); }
    const donnees = corps === undefined ? null : Buffer.from(JSON.stringify(corps), 'utf8');
    const options = {
      method: methode,
      hostname: url.hostname,
      port: url.port,
      path: url.pathname + url.search,
      headers: { Accept: 'application/json' },
    };
    if (donnees) {
      options.headers['Content-Type'] = 'application/json; charset=utf-8';
      options.headers['Content-Length'] = donnees.length;
    }
    const lib = url.protocol === 'https:' ? https : http;
    const r = lib.request(options, function (res) {
      const morceaux = [];
      res.on('data', function (c) { morceaux.push(c); });
      res.on('end', function () {
        const texte = Buffer.concat(morceaux).toString('utf8');
        let data = null;
        try { data = texte ? JSON.parse(texte) : null; } catch (e) { data = texte; }
        if (res.statusCode >= 200 && res.statusCode < 300) {
          resolve(data);
        } else {
          const err = new Error('HTTP ' + res.statusCode + ' sur ' + methode + ' ' + chemin);
          err.status = res.statusCode;
          err.data = data;
          reject(err);
        }
      });
    });
    r.on('error', reject);
    if (donnees) { r.write(donnees); }
    r.end();
  });
}

function params(objet) {
  return '?' + Object.keys(objet).map(function (k) { return k + '=' + encodeURIComponent(objet[k]); }).join('&');
}

function detail(e) {
  let message = e.message || String(e);
  if (e.data && typeof e.data === 'object' && e.data.message) { message += ' : ' + e.data.message; }
  else if (typeof e.data === 'string' && e.data) { message += ' : ' + e.data.slice(0, 200); }
  return message;
}

const bilan = { ok: 0, echecs: 0 };

/** Exécute une étape, affiche le résultat, ne s'arrête jamais sur une erreur. */
async function etape(titre, fn) {
  try {
    const resultat = await fn();
    bilan.ok += 1;
    console.log('  OK      ' + titre);
    return resultat;
  } catch (e) {
    bilan.echecs += 1;
    console.log('  ÉCHEC   ' + titre + '\n          -> ' + detail(e));
    return null;
  }
}

function ilYa(heures) {
  return new Date(Date.now() - heures * 3600 * 1000).toISOString();
}

// ------------------------------------------------------------------ données de référence

const STATUTS = [
  { codeStatut: 'NOUVEAU', libelle: 'Nouveau', ordre: 1, estFinal: 'N' },
  { codeStatut: 'AFFECTE', libelle: 'Affecté', ordre: 2, estFinal: 'N' },
  { codeStatut: 'EN_COURS', libelle: 'En cours', ordre: 3, estFinal: 'N' },
  { codeStatut: 'RATTACHE', libelle: 'Rattaché', ordre: 4, estFinal: 'N' },
  { codeStatut: 'RESOLU', libelle: 'Résolu', ordre: 5, estFinal: 'N' },
  { codeStatut: 'CLOTURE', libelle: 'Clôturé', ordre: 6, estFinal: 'O' },
  { codeStatut: 'REOUVERT', libelle: 'Réouvert', ordre: 7, estFinal: 'N' },
];
const PRIORITES = [
  { libelle: 'Critique', niveau: 1, delaiCibleHeures: 4 },
  { libelle: 'Haute', niveau: 2, delaiCibleHeures: 8 },
  { libelle: 'Moyenne', niveau: 3, delaiCibleHeures: 24 },
  { libelle: 'Basse', niveau: 4, delaiCibleHeures: 72 },
];
const SERVICES = [
  { codeService: 'DSI-SUP', libelle: 'Support informatique', codeDirection: 'DSI' },
  { codeService: 'DRH-GEST', libelle: 'Gestion du personnel', codeDirection: 'DRH' },
  { codeService: 'DAF-COMPTA', libelle: 'Comptabilité', codeDirection: 'DAF' },
  { codeService: 'DP-PREST', libelle: 'Service des prestations', codeDirection: 'DP' },
];
const SECTIONS = [
  { nom_section: 'Siège', libelle_section: 'Direction générale et services centraux' },
  { nom_section: 'Antananarivo', libelle_section: 'Délégation régionale d\'Antananarivo' },
  { nom_section: 'Toamasina', libelle_section: 'Délégation régionale de Toamasina' },
];
const CAUSES = [
  { libelle: 'Erreur de configuration', description: 'Paramétrage incorrect ou composant manquant sur le poste ou le serveur.' },
  { libelle: 'Anomalie applicative', description: 'Défaut du logiciel nécessitant un correctif.' },
  { libelle: 'Droits d\'accès', description: 'Compte verrouillé, profil ou droits insuffisants.' },
  { libelle: 'Erreur de saisie', description: 'Donnée saisie de façon erronée par l\'utilisateur.' },
  { libelle: 'Indisponibilité réseau', description: 'Coupure ou lenteur de la connexion réseau.' },
];
const APPLICATIONS = [
  { code: 'GRH', nom: 'Gestion des ressources humaines', description: 'Dossiers du personnel, paie et congés', modules: [['PAIE', 'Paie'], ['CONGES', 'Congés'], ['DOSSIERS', 'Dossiers agents']] },
  { code: 'COMPTA', nom: 'Comptabilité', description: 'Écritures comptables et budget', modules: [['ECRITURES', 'Écritures'], ['BUDGET', 'Budget']] },
  { code: 'PRESTA', nom: 'Gestion des prestations', description: 'Pensions, allocations et cotisations', modules: [['PENSIONS', 'Pensions'], ['ALLOC', 'Allocations'], ['COTIS', 'Cotisations']] },
  { code: 'PORTAIL', nom: 'Portail employeur', description: 'Déclarations et paiements en ligne', modules: [['DECL', 'Déclarations'], ['PAIEM', 'Paiements']] },
];

const FICHES = [
  { app: 'GRH', titre: 'Impression d\'état de paie vide ou illisible', probleme: 'Le bulletin de paie ou un autre état s\'imprime vide, ou un message d\'erreur apparaît au moment de l\'impression.', cause: 'Polices du modèle d\'état non installées sur le poste.', solution: 'Installer le pack de polices du service, rouvrir l\'application puis relancer l\'impression. Vérifier avec un bulletin test.', motsCles: 'impression, bulletin de paie, état vide, police, paie' },
  { app: 'PORTAIL', titre: 'Compte verrouillé après plusieurs tentatives de connexion', probleme: 'L\'utilisateur reçoit « Identifiants invalides » alors que son mot de passe est correct.', cause: 'Compte verrouillé automatiquement après trois essais échoués.', solution: 'Déverrouiller le compte depuis l\'écran d\'administration, puis demander à l\'utilisateur de réinitialiser son mot de passe.', motsCles: 'connexion, mot de passe, compte verrouillé, identifiants invalides' },
  { app: 'PORTAIL', titre: 'Paiement en ligne des cotisations refusé', probleme: 'Le paiement des cotisations échoue avec une erreur de délai dépassé.', cause: 'Session expirée pendant la validation du paiement.', solution: 'Se reconnecter, vérifier qu\'aucun paiement n\'a été débité, puis relancer le paiement en moins de dix minutes.', motsCles: 'paiement, cotisations, délai dépassé, session' },
  { app: 'PRESTA', titre: 'Pension mal calculée après changement de situation familiale', probleme: 'Le montant de la pension ne reflète pas la nouvelle situation familiale de l\'assuré.', cause: 'Le recalcul n\'a pas été déclenché après la mise à jour du dossier.', solution: 'Ouvrir le dossier de l\'assuré, valider la nouvelle situation puis lancer le recalcul de la pension.', motsCles: 'pension, calcul, situation familiale, recalcul' },
  { app: 'COMPTA', titre: 'Écriture comptable non enregistrée', probleme: 'Après validation, l\'écriture n\'apparaît pas dans le journal.', cause: 'La période comptable est clôturée.', solution: 'Vérifier la période ouverte, demander sa réouverture au responsable comptable ou imputer l\'écriture sur la période courante.', motsCles: 'écriture, journal, période comptable, clôture' },
  { app: 'GRH', titre: 'Solde de congés incohérent après import', probleme: 'Le solde de congés affiché ne correspond pas aux jours restants de l\'agent.', cause: 'Import des soldes lancé deux fois.', solution: 'Relancer le recalcul des soldes pour l\'agent concerné depuis le module Congés.', motsCles: 'congés, solde, import, recalcul' },
];

// ------------------------------------------------------------------ scénarios d'incidents
// etape : jusqu'où l'incident est mené (NOUVEAU, AFFECTE, EN_COURS, RATTACHE, RESOLU, CLOTURE, REOUVERT)

const INCIDENTS = [
  { cle: 'i1', etape: 'CLOTURE', declarant: 'D1', agent: 'S1', app: 'GRH', module: 'PAIE', priorite: 'Haute', service: 'DRH-GEST', heures: 120,
    objet: 'Impossible d\'imprimer le bulletin de paie',
    description: 'Lors de l\'impression du bulletin de paie, le document reste vide et un message d\'erreur s\'affiche. Problème constaté sur plusieurs postes du service.',
    solution: { diagnostic: 'Police du modèle d\'état non installée', actionEffectuee: 'Réinstallation du pack de polices et rechargement du modèle d\'état', description: 'Installer le pack de polices du service puis relancer l\'application : l\'impression du bulletin de paie fonctionne à nouveau.', resultatTest: 'Impression de trois bulletins réussie', commentaireTechnique: 'Même cause sur les postes récemment réinstallés.' },
    commentaires: [{ auteur: 'S1', texte: 'Nous avons reproduit le problème sur votre poste, la cause est identifiée.', interne: 'N' }, { auteur: 'S1', texte: 'Pack de polices à ajouter à l\'image des nouveaux postes.', interne: 'O' }] },
  { cle: 'i2', etape: 'CLOTURE', declarant: 'D2', agent: 'S2', app: 'GRH', module: 'PAIE', priorite: 'Moyenne', service: 'DRH-GEST', heures: 96,
    objet: 'Bulletin de paie vide à l\'impression',
    description: 'L\'impression du bulletin de paie donne une page blanche depuis ce matin, aucun message d\'erreur.',
    solution: { diagnostic: 'Polices du modèle d\'état absentes', actionEffectuee: 'Installation du pack de polices', description: 'Installer le pack de polices du service puis relancer l\'impression du bulletin de paie.', resultatTest: 'Impression correcte', commentaireTechnique: '' } },
  { cle: 'i3', etape: 'EN_COURS', declarant: 'D3', agent: 'S1', app: 'GRH', module: 'PAIE', priorite: 'Haute', service: 'DRH-GEST', heures: 30, parent: 'i1',
    objet: 'Impression du bulletin de paie impossible, document vide',
    description: 'Depuis hier, l\'impression du bulletin de paie sort un document vide sur mon poste.',
    commentaires: [{ auteur: 'S1', texte: 'Un incident identique a déjà été résolu, nous vérifions les polices de votre poste.', interne: 'N' }, { auteur: 'S1', texte: 'Voir l\'incident parent : même cause probable.', interne: 'O' }, { auteur: 'D3', texte: 'Merci, le problème touche aussi mon collègue du bureau voisin.', interne: 'N' }] },
  { cle: 'i4', etape: 'NOUVEAU', declarant: 'D1', app: 'GRH', module: 'PAIE', priorite: 'Haute', service: 'DRH-GEST', heures: 3,
    objet: 'Impression du bulletin de paie : page blanche',
    description: 'La page imprimée est blanche lorsque je lance l\'impression du bulletin de paie.' },
  { cle: 'i5', etape: 'RESOLU', declarant: 'D2', agent: 'S2', app: 'PORTAIL', module: 'DECL', priorite: 'Haute', service: 'DSI-SUP', heures: 52,
    objet: 'Impossible de se connecter au portail employeur',
    description: 'Le portail affiche « Identifiants invalides » alors que mon mot de passe est correct.',
    solution: { diagnostic: 'Compte verrouillé après trois essais', actionEffectuee: 'Déverrouillage du compte depuis l\'administration', description: 'Compte déverrouillé et mot de passe réinitialisé : l\'utilisateur se connecte normalement.', resultatTest: 'Connexion réussie', commentaireTechnique: '' } },
  { cle: 'i6', etape: 'REOUVERT', declarant: 'D1', agent: 'S1', app: 'PORTAIL', module: 'DECL', priorite: 'Critique', service: 'DSI-SUP', heures: 200,
    objet: 'Connexion au portail employeur refusée, compte verrouillé',
    description: 'Impossible d\'accéder au portail : le compte est verrouillé après plusieurs tentatives.',
    solution: { diagnostic: 'Compte verrouillé', actionEffectuee: 'Déverrouillage du compte', description: 'Déverrouiller le compte puis réinitialiser le mot de passe.', resultatTest: 'Connexion réussie', commentaireTechnique: '' },
    reouverture: { motif: 'Le compte est de nouveau verrouillé depuis ce matin.', description: 'Même message d\'erreur à l\'ouverture du portail, après deux jours de bon fonctionnement.' } },
  { cle: 'i7', etape: 'AFFECTE', declarant: 'D3', agent: 'S2', app: 'PORTAIL', module: 'PAIEM', priorite: 'Haute', service: 'DAF-COMPTA', heures: 8,
    objet: 'Erreur lors du paiement des cotisations en ligne',
    description: 'Le paiement des cotisations échoue avec un message de délai dépassé à la dernière étape.' },
  { cle: 'i8', etape: 'NOUVEAU', declarant: 'D2', app: 'COMPTA', module: 'BUDGET', priorite: 'Moyenne', service: 'DAF-COMPTA', heures: 5,
    objet: 'Écart entre le budget saisi et le tableau de bord',
    description: 'Le total du budget affiché dans le tableau de bord ne correspond pas aux lignes saisies.' },
  { cle: 'i9', etape: 'EN_COURS', declarant: 'D3', agent: 'S1', app: 'COMPTA', module: 'ECRITURES', priorite: 'Haute', service: 'DAF-COMPTA', heures: 20,
    objet: 'Écriture comptable non enregistrée après validation',
    description: 'Après validation, l\'écriture n\'apparaît pas dans le journal comptable.',
    commentaires: [{ auteur: 'S1', texte: 'Pouvez-vous me confirmer la période comptable sélectionnée ?', interne: 'N' }] },
  { cle: 'i10', etape: 'RATTACHE', declarant: 'D1', agent: 'S2', app: 'PRESTA', module: 'PENSIONS', priorite: 'Haute', service: 'DP-PREST', heures: 40, fiche: 'Pension mal calculée après changement de situation familiale',
    objet: 'Calcul de pension incorrect après changement de situation familiale',
    description: 'Le montant de la pension ne tient pas compte de la nouvelle situation familiale de l\'assuré.' },
  { cle: 'i11', etape: 'RESOLU', declarant: 'D3', agent: 'S1', app: 'PRESTA', module: 'COTIS', priorite: 'Moyenne', service: 'DP-PREST', heures: 60,
    objet: 'Cotisations en doublon sur le relevé',
    description: 'Une même cotisation apparaît deux fois sur le relevé de l\'employeur.',
    solution: { diagnostic: 'Import des cotisations lancé deux fois', actionEffectuee: 'Suppression de l\'import en double', description: 'Annuler l\'import en double puis régénérer le relevé de l\'employeur.', resultatTest: 'Relevé correct', commentaireTechnique: 'Contrôle ajouté à l\'import.' } },
  { cle: 'i12', etape: 'AFFECTE', declarant: 'D2', agent: 'S1', app: 'PRESTA', module: 'ALLOC', priorite: 'Critique', service: 'DP-PREST', heures: 6,
    objet: 'Allocation non versée ce mois',
    description: 'Plusieurs assurés signalent que leur allocation n\'a pas été versée ce mois-ci.' },
  { cle: 'i13', etape: 'NOUVEAU', declarant: 'D3', app: 'GRH', module: 'CONGES', priorite: 'Basse', service: 'DRH-GEST', heures: 2,
    objet: 'Solde de congés incorrect',
    description: 'Mon solde de congés affiche douze jours de trop depuis la mise à jour.' },
  { cle: 'i14', etape: 'CLOTURE', declarant: 'D1', agent: 'S2', app: 'COMPTA', module: 'ECRITURES', priorite: 'Basse', service: 'DAF-COMPTA', heures: 150,
    objet: 'Export comptable bloqué',
    description: 'L\'export du journal comptable reste bloqué à 90 %.',
    solution: { diagnostic: 'Fichier temporaire verrouillé', actionEffectuee: 'Suppression du fichier temporaire et relance de l\'export', description: 'Supprimer le fichier temporaire d\'export puis relancer l\'export du journal.', resultatTest: 'Export terminé', commentaireTechnique: '' } },
];

// ------------------------------------------------------------------ déroulement

async function main() {
  console.log('\nJeu de données de démonstration');
  console.log('API cible : ' + API + '\n');

  if (!CONFIRME) {
    console.log('Ce script ÉCRIT des données dans la base reliée à cette API.');
    console.log('Lancez-le seulement sur la base LOCALE de démonstration, jamais sur celle de l\'entreprise.\n');
    console.log('Pour continuer :  node seed-demo.js --confirmer\n');
    return;
  }

  // 1. Le backend répond-il ? La base est-elle vide d'incidents ?
  let stats = null;
  try {
    stats = await requete('GET', '/statistiques');
  } catch (e) {
    console.log('Le backend ne répond pas sur ' + API + '.');
    console.log('Détail : ' + detail(e) + '\nDémarrez le backend d\'incidents (IncidentApplication) puis relancez.\n');
    process.exit(1);
  }
  const existants = stats && stats.totalIncidents ? stats.totalIncidents : 0;
  if (existants > 0 && !FORCE) {
    console.log('La base contient déjà ' + existants + ' incident(s). Pour éviter les doublons, rien n\'a été créé.');
    console.log('Videz-la (nettoyage_donnees.sql) ou relancez avec --force.\n');
    process.exit(1);
  }

  // 2. Données de référence
  console.log('Données de référence');
  const statutsExistants = (await etape('Lecture : statuts', function () { return requete('GET', '/statuts'); })) || [];
  for (const s of STATUTS) {
    if (!statutsExistants.some(function (e) { return e.codeStatut === s.codeStatut; })) {
      await etape('Création : statut ' + s.codeStatut, function () { return requete('POST', '/statuts', s); });
    }
  }

  const prioritesExistantes = (await etape('Lecture : priorités', function () { return requete('GET', '/priorites'); })) || [];
  const priorites = {};
  for (const p of PRIORITES) {
    let ligne = prioritesExistantes.filter(function (e) { return e.libelle === p.libelle; })[0];
    if (!ligne) { ligne = await etape('Création : priorité ' + p.libelle, function () { return requete('POST', '/priorites', p); }); }
    if (ligne) { priorites[p.libelle] = ligne.idPriorite; }
  }

  const servicesExistants = (await etape('Lecture : services', function () { return requete('GET', '/services'); })) || [];
  for (const s of SERVICES) {
    if (!servicesExistants.some(function (e) { return e.codeService === s.codeService; })) {
      await etape('Création : service ' + s.codeService, function () { return requete('POST', '/services', s); });
    }
  }

  const sectionsExistantes = (await etape('Lecture : sections', function () { return requete('GET', '/sections'); })) || [];
  let idSection = null;
  for (const s of SECTIONS) {
    let ligne = sectionsExistantes.filter(function (e) { return e.nom_section === s.nom_section; })[0];
    if (!ligne) { ligne = await etape('Création : section ' + s.nom_section, function () { return requete('POST', '/sections', s); }); }
    if (ligne && !idSection) { idSection = ligne.idSection; }
  }

  const causesExistantes = (await etape('Lecture : causes', function () { return requete('GET', '/causes'); })) || [];
  for (const c of CAUSES) {
    if (!causesExistantes.some(function (e) { return e.libelle === c.libelle; })) {
      await etape('Création : cause « ' + c.libelle + ' »', function () { return requete('POST', '/causes', c); });
    }
  }

  // 3. Applications et modules
  console.log('\nApplications et modules');
  const appsExistantes = (await etape('Lecture : applications', function () { return requete('GET', '/applications'); })) || [];
  const apps = {};
  for (const a of APPLICATIONS) {
    let ligne = appsExistantes.filter(function (e) { return e.code === a.code; })[0];
    if (!ligne) {
      ligne = await etape('Création : application ' + a.code, function () {
        return requete('POST', '/applications', { code: a.code, nom: a.nom, description: a.description, actif: 'O' });
      });
    }
    if (!ligne) { continue; }
    apps[a.code] = { id: ligne.idApplication, modules: {} };
    const modulesExistants = (await etape('Lecture : modules de ' + a.code, function () { return requete('GET', '/applications/' + encodeURIComponent(ligne.idApplication) + '/modules'); })) || [];
    for (const m of a.modules) {
      let mod = modulesExistants.filter(function (e) { return e.code === m[0]; })[0];
      if (!mod) {
        mod = await etape('Création : module ' + a.code + '/' + m[0], function () {
          return requete('POST', '/modules' + params({ idApplication: ligne.idApplication }), { code: m[0], libelle: m[1], actif: 'O' });
        });
      }
      if (mod) { apps[a.code].modules[m[0]] = mod.idModule; }
    }
  }

  // 4. Profils et responsabilités
  console.log('\nComptes de démonstration');
  const profils = [
    { matricule: MAT.R, profil: 'R', droitReouverture: 'O', actif: 'O' },
    { matricule: MAT.S1, profil: 'S', droitReouverture: 'N', actif: 'O' },
    { matricule: MAT.S2, profil: 'S', droitReouverture: 'N', actif: 'O' },
    { matricule: MAT.D1, profil: 'D', droitReouverture: 'O', actif: 'O' },
    { matricule: MAT.D2, profil: 'D', droitReouverture: 'N', actif: 'O' },
    { matricule: MAT.D3, profil: 'D', droitReouverture: 'N', actif: 'O' },
  ];
  const profilsExistants = (await etape('Lecture : profils', function () { return requete('GET', '/profils'); })) || [];
  for (const p of profils) {
    if (!profilsExistants.some(function (e) { return e.matricule === p.matricule; })) {
      await etape('Création : profil ' + p.profil + ' ' + p.matricule, function () { return requete('POST', '/profils', p); });
    }
  }
  const responsablesExistants = (await etape('Lecture : responsables', function () { return requete('GET', '/responsables'); })) || [];
  for (const code of Object.keys(apps)) {
    const deja = responsablesExistants.some(function (r) { return r.matricule === MAT.R && r.application && r.application.idApplication === apps[code].id && !r.dateFin; });
    if (!deja) {
      await etape('Responsable ' + MAT.R + ' pour ' + code, function () {
        return requete('POST', '/responsables' + params({ idApplication: apps[code].id, matricule: MAT.R }), {});
      });
    }
  }

  // 5. Fiches de connaissance (actives)
  console.log('\nBase de connaissances');
  const fiches = {};
  for (const f of FICHES) {
    if (!apps[f.app]) { continue; }
    const cree = await etape('Fiche : ' + f.titre, function () {
      return requete('POST', '/connaissances' + params({ idApplication: apps[f.app].id }), {
        titre: f.titre, probleme: f.probleme, cause: f.cause, solution: f.solution, motsCles: f.motsCles, actif: 'O',
      });
    });
    if (cree) { fiches[f.titre] = cree.idConnaissance; }
  }

  // 6. Incidents
  console.log('\nIncidents');
  const crees = {};
  for (const spec of INCIDENTS) {
    const app = apps[spec.app];
    if (!app || !priorites[spec.priorite] || !idSection) {
      console.log('  IGNORÉ  ' + spec.cle + ' (référentiel manquant)');
      continue;
    }
    const inc = await etape(spec.cle + ' créé : ' + spec.objet, function () {
      return requete('POST', '/incidents', {
        objet: spec.objet,
        description: spec.description,
        dateSurvenance: ilYa(spec.heures),
        declarantMatricule: MAT[spec.declarant],
        serviceCode: spec.service,
        urgenceDeclarant: 'G',
        idApplication: app.id,
        idSection: idSection,
        idPriorite: priorites[spec.priorite],
        idModule: app.modules[spec.module],
      });
    });
    if (!inc) { continue; }
    crees[spec.cle] = inc;
    const id = inc.idIncident;
    const agent = spec.agent ? MAT[spec.agent] : null;
    const e = spec.etape;

    if (['AFFECTE', 'EN_COURS', 'RATTACHE', 'RESOLU', 'CLOTURE', 'REOUVERT'].indexOf(e) >= 0 && agent) {
      await etape('   affecté à ' + agent, function () {
        return requete('POST', '/incidents/' + encodeURIComponent(id) + '/affectations', { agentMatricule: agent, affectePar: MAT.R, motif: 'Affectation (jeu de démonstration)' });
      });
    }
    if (['EN_COURS', 'RATTACHE', 'RESOLU', 'CLOTURE', 'REOUVERT'].indexOf(e) >= 0) {
      await etape('   pris en charge', function () { return requete('PUT', '/incidents/' + encodeURIComponent(id) + '/statut/EN_COURS' + params({ matricule: agent }), {}); });
    }
    if (spec.parent && crees[spec.parent]) {
      await etape('   lié comme récurrence de ' + spec.parent, function () {
        return requete('PUT', '/incidents/' + encodeURIComponent(id) + '/parent/' + encodeURIComponent(crees[spec.parent].idIncident) + params({ matricule: agent }), {});
      });
    }
    if (spec.fiche && fiches[spec.fiche]) {
      await etape('   rattaché à la fiche de connaissance', function () {
        return requete('PUT', '/incidents/' + encodeURIComponent(id) + '/rattacher/' + encodeURIComponent(fiches[spec.fiche]) + params({ matricule: agent }), {});
      });
    }
    if (spec.solution) {
      await etape('   solution enregistrée', function () {
        return requete('POST', '/incidents/' + encodeURIComponent(id) + '/solution', Object.assign({ agentMatricule: agent }, spec.solution));
      });
    }
    if (['RESOLU', 'CLOTURE', 'REOUVERT'].indexOf(e) >= 0) {
      await etape('   résolu', function () { return requete('PUT', '/incidents/' + encodeURIComponent(id) + '/statut/RESOLU' + params({ matricule: agent }), {}); });
    }
    if (['CLOTURE', 'REOUVERT'].indexOf(e) >= 0) {
      await etape('   clôturé par le responsable', function () { return requete('PUT', '/incidents/' + encodeURIComponent(id) + '/cloturer', { matricule: MAT.R }); });
    }
    if (e === 'REOUVERT' && spec.reouverture) {
      await etape('   réouvert par le déclarant', function () {
        return requete('PUT', '/incidents/' + encodeURIComponent(id) + '/rouvrir', {
          motifReouverture: spec.reouverture.motif,
          matricule: MAT[spec.declarant],
          commentaire: '',
          dateReapparition: new Date().toISOString(),
          descriptionNouveauProbleme: spec.reouverture.description,
        });
      });
    }
    for (const c of spec.commentaires || []) {
      await etape('   commentaire ' + (c.interne === 'O' ? 'interne' : 'public') + ' de ' + c.auteur, function () {
        return requete('POST', '/incidents/' + encodeURIComponent(id) + '/commentaires', { auteurMatricule: MAT[c.auteur], texte: c.texte, interne: c.interne });
      });
    }
  }

  // 7. Bilan
  console.log('\n----------------------------------------------------------------');
  console.log('Terminé : ' + bilan.ok + ' étape(s) réussie(s), ' + bilan.echecs + ' échec(s).');
  console.log(Object.keys(crees).length + ' incident(s) créé(s) sur ' + INCIDENTS.length + ', ' + Object.keys(fiches).length + ' fiche(s) de connaissance.');
  console.log('\nComptes de démonstration (à utiliser comme matricule connecté) :');
  console.log('  Responsable   ' + MAT.R);
  console.log('  Agents support ' + MAT.S1 + ', ' + MAT.S2);
  console.log('  Déclarants    ' + MAT.D1 + ' (droit de réouverture), ' + MAT.D2 + ', ' + MAT.D3);
  if (bilan.echecs > 0) {
    console.log('\nCertaines étapes ont échoué : lisez les lignes « ÉCHEC » ci-dessus et envoyez-les-moi.');
  }
  console.log('');
}

main().catch(function (e) {
  console.log('\nErreur inattendue : ' + detail(e));
  process.exit(1);
});