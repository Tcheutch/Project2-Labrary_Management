import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Menu console : responsable de l'UX (saisie, affichage), pas de SQL ici.
 */
public class ConsoleMenu {

    private final BibliothequeService service;
    private final Scanner sc;

    public ConsoleMenu(BibliothequeService service) {
        this.service = service;
        this.sc = new Scanner(System.in);
    }

    public void demarrer() {
        while (true) {
            afficherBanniere();
            afficherMenu();

            int choix = Validation.lireInt(sc, "Choix: ");
            try {
                switch (choix) {
                    case 1 -> ajouterLivre();
                    case 2 -> rechercherLivre();
                    case 3 -> afficherLivresDisponibles();
                    case 4 -> inscrireMembre();
                    case 5 -> rechercherMembre();
                    case 6 -> enregistrerEmprunt();
                    case 7 -> enregistrerRetour();
                    case 8 -> afficherEmpruntsEnRetard();
                    case 9 -> afficherTousLesEmprunts();
                    case 0 -> {
                        System.out.println("Au revoir.");
                        return;
                    }
                    default -> System.out.println("Option inconnue. Réessaie.");
                }
            } catch (SQLException e) {
                System.out.println("Erreur base de données: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Erreur: " + e.getMessage());
            }

            pause();
        }
    }

    private void afficherBanniere() {
        System.out.println();
        System.out.println("==============================");
        System.out.println("  LIBRARY MANAGEMENT (Console)");
        System.out.println("==============================");
    }

    private void afficherMenu() {
        System.out.println("1) Ajouter un livre");
        System.out.println("2) Rechercher un livre (titre/auteur/catégorie)");
        System.out.println("3) Afficher les livres disponibles");
        System.out.println("4) Inscrire un membre");
        System.out.println("5) Rechercher un membre (nom)");
        System.out.println("6) Enregistrer un emprunt");
        System.out.println("7) Gérer le retour d’un livre");
        System.out.println("8) Afficher les emprunts en retard");
        System.out.println("9) Afficher tous les emprunts");
        System.out.println("0) Quitter");
    }

    private void ajouterLivre() throws SQLException {
        System.out.println("-- Ajouter un livre --");
        String titre = Validation.lireNonVide(sc, "Titre: ");
        String auteur = Validation.lireNonVide(sc, "Auteur: ");
        String categorie = Validation.lireNonVide(sc, "Catégorie: ");
        int exemplaires = Validation.lireIntMin(sc, "Nombre d'exemplaires: ", 0);

        int id = service.ajouterLivre(titre, auteur, categorie, exemplaires);
        System.out.println("Livre ajouté avec succès (id=" + id + ").");
    }

    private void rechercherLivre() throws SQLException {
        System.out.println("-- Recherche de livre --");
        System.out.print("Titre (optionnel): ");
        String titre = sc.nextLine();
        System.out.print("Auteur (optionnel): ");
        String auteur = sc.nextLine();
        System.out.print("Catégorie (optionnel): ");
        String categorie = sc.nextLine();

        List<Livre> livres = service.rechercherLivres(titre, auteur, categorie);
        if (livres.isEmpty()) {
            System.out.println("Aucun livre trouvé.");
            return;
        }
        livres.forEach(l -> System.out.println("- " + l.afficherDetails()));
    }

    private void afficherLivresDisponibles() throws SQLException {
        System.out.println("-- Livres disponibles --");
        List<Livre> livres = service.listerLivresDisponibles();
        if (livres.isEmpty()) {
            System.out.println("Aucun livre disponible.");
            return;
        }
        livres.forEach(l -> System.out.println("- " + l.afficherDetails()));
    }

    private void inscrireMembre() throws SQLException {
        System.out.println("-- Inscription membre --");
        String nom = Validation.lireNonVide(sc, "Nom: ");
        String prenom = Validation.lireNonVide(sc, "Prénom: ");
        String email = Validation.lireEmail(sc, "Email: ");

        int id = service.inscrireMembre(nom, prenom, email);
        System.out.println("Membre inscrit avec succès (id=" + id + ").");
    }

    private void rechercherMembre() throws SQLException {
        System.out.println("-- Recherche membre --");
        String nom = Validation.lireNonVide(sc, "Nom (ou partie du nom): ");
        List<Membre> membres = service.rechercherMembresParNom(nom);
        if (membres.isEmpty()) {
            System.out.println("Aucun membre trouvé.");
            return;
        }
        membres.forEach(m -> System.out.println("- " + m.afficherDetails()));
    }

    private void enregistrerEmprunt() throws SQLException {
        System.out.println("-- Enregistrer un emprunt --");
        int membreId = Validation.lireIntMin(sc, "ID membre: ", 1);
        int livreId = Validation.lireIntMin(sc, "ID livre: ", 1);

        BibliothequeService.ServiceResult res = service.emprunterLivre(membreId, livreId);
        System.out.println(res.message);
    }

    private void enregistrerRetour() throws SQLException {
        System.out.println("-- Retour d'un livre --");
        int idEmprunt = Validation.lireIntMin(sc, "ID emprunt: ", 1);

        BibliothequeService.ServiceResult res = service.retournerLivre(idEmprunt);
        System.out.println(res.message);
    }

    private void afficherEmpruntsEnRetard() throws SQLException {
        System.out.println("-- Emprunts en retard --");
        List<Emprunt> emprunts = service.listerEmpruntsEnRetard();
        if (emprunts.isEmpty()) {
            System.out.println("Aucun emprunt en retard.");
            return;
        }
        emprunts.forEach(e -> System.out.println("- " + e.afficherDetails()));
    }

    private void afficherTousLesEmprunts() throws SQLException {
        System.out.println("-- Tous les emprunts --");
        List<Emprunt> emprunts = service.listerTousLesEmprunts();
        if (emprunts.isEmpty()) {
            System.out.println("Aucun emprunt enregistré.");
            return;
        }
        emprunts.forEach(e -> System.out.println("- " + e.afficherDetails()));
    }

    private void pause() {
        System.out.println();
        System.out.print("Appuie sur Entrée pour continuer...");
        sc.nextLine();
    }
}
