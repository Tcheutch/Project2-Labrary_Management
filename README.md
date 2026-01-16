# Projet Bibliothèque (Java + PostgreSQL)

Arborescence attendue (conforme au cahier de charges) :

```
projet_bibliotheque/
├─ src/
│  ├─ DBConnection.java
│  ├─ Livre.java
│  ├─ Membre.java
│  ├─ Emprunt.java
│  ├─ LivreDAO.java
│  ├─ MembreDAO.java
│  ├─ EmpruntDAO.java
│  ├─ BibliothequeService.java   (optionnel mais recommandé)
│  ├─ ConsoleMenu.java           (optionnel mais recommandé)
│  ├─ Validation.java            (optionnel mais recommandé)
│  └─ Main.java
├─ resources/
│  ├─ classes_UML.pdf
│  ├─ tests_execution.pdf
│  └─ lien_github.txt
└─ README.md
```

## 1) Pré-requis
- Java 17+ (recommandé)
- PostgreSQL

## 2) Base de données (SQL)
Exécute ce script dans PostgreSQL (psql ou pgAdmin).

> Astuce : tu peux copier/coller le contenu de `resources/schema.sql`.

## 3) Configuration de la connexion
La connexion est lue via variables d'environnement (simple et propre) :

```bash
export DB_URL="jdbc:postgresql://localhost:5432/bibliotheque"
export DB_USER="postgres"
export DB_PASSWORD="postgres"
```

Sinon, `DBConnection.java` contient des valeurs par défaut (à éviter en prod, OK en TP).

## 4) Compilation & Exécution (sans Maven)
Depuis le dossier du projet :

```bash
cd ~/DigitalLibrary/Appbibliotheque
javac -d out $(find src -name "*.java")
java -cp out Main
```

## 5) Exécution dans IntelliJ
1. **Open** : `~/DigitalLibrary/Appbibliotheque`
2. Marquer `src/` comme **Sources Root**
3. Créer une configuration **Application** : Main class = `Main`
4. Définir les variables d’environnement DB_URL / DB_USER / DB_PASSWORD dans la config IntelliJ

## 6) Notes UX
- Les saisies sont validées (pas de crash si l’utilisateur tape une lettre au lieu d’un nombre).
- Les messages sont explicites : livre indisponible, membre introuvable, pénalité calculée, etc.
