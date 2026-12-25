CREATE TABLE utilisateurs (
  id BIGSERIAL PRIMARY KEY,
  matricule VARCHAR(30) UNIQUE,
  nom VARCHAR(80), prenom VARCHAR(80),
  email VARCHAR(150) NOT NULL UNIQUE,
  mot_de_passe_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  email_verifie BOOLEAN NOT NULL DEFAULT FALSE,
  verif_token VARCHAR(64),
  tentatives_echec INT NOT NULL DEFAULT 0,
  verrou_jusqua TIMESTAMP,
  reset_token VARCHAR(64),
  reset_expire TIMESTAMP,
  cgu_acceptee BOOLEAN NOT NULL DEFAULT FALSE,
  cree_le TIMESTAMP NOT NULL DEFAULT now()
);
CREATE TABLE parametres (
  id INT PRIMARY KEY,
  heure_ouverture TIME NOT NULL, heure_fermeture TIME NOT NULL,
  duree_creneau INT NOT NULL, capacite_defaut INT NOT NULL,
  heure_limite TIME NOT NULL, jours_avant_limite INT NOT NULL,
  tolerance INT NOT NULL, domaine VARCHAR(200) NOT NULL
);
INSERT INTO parametres VALUES (1,'11:30','13:30',15,125,'11:30',1,5,'student.emi.ac.ma');
CREATE TABLE creneaux (
  id VARCHAR(20) PRIMARY KEY,
  jour DATE NOT NULL, heure_debut TIME NOT NULL, duree_min INT NOT NULL,
  capacite INT NOT NULL CHECK (capacite >= 1),
  nb_reservations INT NOT NULL DEFAULT 0 CHECK (nb_reservations >= 0),
  CONSTRAINT ck_capacite CHECK (nb_reservations <= capacite)
);
CREATE TABLE reservations (
  id BIGSERIAL PRIMARY KEY,
  jeton VARCHAR(22) NOT NULL UNIQUE,
  matricule VARCHAR(30) NOT NULL,
  jour DATE NOT NULL,
  creneau_id VARCHAR(20) NOT NULL REFERENCES creneaux(id),
  statut VARCHAR(10) NOT NULL,
  cree_le TIMESTAMP NOT NULL, passe_le TIMESTAMP, agent VARCHAR(150)
);
CREATE INDEX idx_resa_matricule_jour ON reservations(matricule, jour);
CREATE TABLE verrous (
  id VARCHAR(60) PRIMARY KEY,
  reservation_id BIGINT NOT NULL
);
CREATE TABLE journal (
  id BIGSERIAL PRIMARY KEY,
  type_evenement VARCHAR(30) NOT NULL, resultat VARCHAR(10) NOT NULL,
  motif VARCHAR(80), auteur VARCHAR(150),
  horodatage TIMESTAMP NOT NULL, reference VARCHAR(40)
);
CREATE INDEX idx_journal_h ON journal(horodatage);
