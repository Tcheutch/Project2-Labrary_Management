-- Schéma PostgreSQL : Gestion Bibliothèque
-- (Simple, lisible, adapté au TP)

CREATE TABLE IF NOT EXISTS livres (
  id SERIAL PRIMARY KEY,
  titre VARCHAR(255) NOT NULL,
  auteur VARCHAR(255) NOT NULL,
  categorie VARCHAR(120) NOT NULL,
  nombre_exemplaires INT NOT NULL CHECK (nombre_exemplaires >= 0)
);

CREATE TABLE IF NOT EXISTS membres (
  membre_id SERIAL PRIMARY KEY,
  nom VARCHAR(120) NOT NULL,
  prenom VARCHAR(120) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  date_adhesion DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS emprunts (
  id_emprunt SERIAL PRIMARY KEY,
  membre_id INT NOT NULL REFERENCES membres(id) ON DELETE CASCADE,
  livre_id INT NOT NULL REFERENCES livres(id) ON DELETE RESTRICT,
  date_emprunt DATE NOT NULL,
  date_retour_prevue DATE NOT NULL,
  date_retour_effective DATE NULL
);

CREATE INDEX IF NOT EXISTS idx_livres_titre ON livres (titre);
CREATE INDEX IF NOT EXISTS idx_livres_auteur ON livres (auteur);
CREATE INDEX IF NOT EXISTS idx_livres_categorie ON livres (categorie);
CREATE INDEX IF NOT EXISTS idx_membres_nom ON membres (nom);
CREATE INDEX IF NOT EXISTS idx_emprunts_retour_effective ON emprunts (date_retour_effective);
