# Appbibliotheque – Library Management (Console, Java)

## Présentation
**Appbibliotheque** est une application console développée en **Java** permettant la gestion d’une bibliothèque :
- gestion des livres (ajout, recherche, disponibilité),
- gestion des membres,
- gestion des emprunts et des retours,
- calcul automatique des pénalités de retard (**100 FCFA / jour**).

L’application utilise **PostgreSQL** comme base de données et l’API **JDBC** pour l’accès aux données.

---

## 1. Prérequis techniques
Avant d’exécuter le projet, assurez-vous d’avoir :
- Linux (Ubuntu/Debian/Fedora/Arch),
- Java **JDK 17+** (testé avec JDK 21 et JDK 24),
- PostgreSQL,
- une connexion Internet (pour le driver JDBC).

Vérification Java :
```bash
java --version

##Configuration de la connexion base de données
*À exécuter dans le terminal :
export DB_URL="jdbc:postgresql://localhost:5432/bibliotheque"
export DB_USER="postgres"
export DB_PASSWORD="dotf"

##Compilation et exécution (sans IntelliJ)

#Depuis la racine du projet
javac -d out $(find src -name "*.java")

#Exécuter l’application
java -cp out:lib/postgresql-42.7.4.jar Main

#Dépannage rapide

*Erreur : password authentication failed

*Vérifiez que DB_USER et DB_PASSWORD sont corrects.

*Testez la connexion manuellement :
psql -h localhost -U biblio_app -d bibliotheque -W
