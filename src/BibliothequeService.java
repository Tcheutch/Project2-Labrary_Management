import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Couche métier : règles d'emprunt/retour, contrôle stock, messages métiers.
 * Objectif : éviter de mettre la logique dans Main ou dans les DAO.
 */
public class BibliothequeService {

    private final LivreDAO livreDAO;
    private final MembreDAO membreDAO;
    private final EmpruntDAO empruntDAO;

    // Politique simple : prêt de 14 jours
    private final int dureePretJours;

    public BibliothequeService(LivreDAO livreDAO, MembreDAO membreDAO, EmpruntDAO empruntDAO) {
        this(livreDAO, membreDAO, empruntDAO, 14);
    }

    public BibliothequeService(LivreDAO livreDAO, MembreDAO membreDAO, EmpruntDAO empruntDAO, int dureePretJours) {
        this.livreDAO = livreDAO;
        this.membreDAO = membreDAO;
        this.empruntDAO = empruntDAO;
        this.dureePretJours = Math.max(1, dureePretJours);
    }

    // --- LIVRES ---

    public int ajouterLivre(String titre, String auteur, String categorie, int exemplaires) throws SQLException {
        Livre l = new Livre(0, titre, auteur, categorie, exemplaires);
        return livreDAO.ajouter(l);
    }

    public boolean modifierLivre(int id, String titre, String auteur, String categorie, int exemplaires) throws SQLException {
        Livre l = new Livre(id, titre, auteur, categorie, exemplaires);
        return livreDAO.modifier(l);
    }

    public boolean supprimerLivre(int id) throws SQLException {
        return livreDAO.supprimer(id);
    }

    public List<Livre> rechercherLivres(String titre, String auteur, String categorie) throws SQLException {
        return livreDAO.rechercher(titre, auteur, categorie);
    }

    public List<Livre> listerLivresDisponibles() throws SQLException {
        return livreDAO.listerDisponibles();
    }

    // --- MEMBRES ---

    public int inscrireMembre(String nom, String prenom, String email) throws SQLException {
        Membre m = new Membre(0, nom, prenom, email, LocalDate.now());
        return membreDAO.ajouter(m);
    }

    public boolean supprimerMembre(int id) throws SQLException {
        return membreDAO.supprimer(id);
    }

    public List<Membre> rechercherMembresParNom(String nom) throws SQLException {
        return membreDAO.rechercherParNom(nom);
    }

    // --- EMPRUNTS ---

    public ServiceResult emprunterLivre(int membreId, int livreId) throws SQLException {
        Membre membre = membreDAO.trouverParId(membreId);
        if (membre == null) {
            return ServiceResult.fail("Membre introuvable (id=" + membreId + ").");
        }

        Livre livre = livreDAO.trouverParId(livreId);
        if (livre == null) {
            return ServiceResult.fail("Livre introuvable (id=" + livreId + ").");
        }

        boolean stockOk = livreDAO.decrementerStock(livreId);
        if (!stockOk) {
            return ServiceResult.fail("Livre indisponible : 0 exemplaire. Emprunt annulé.");
        }

        LocalDate now = LocalDate.now();
        LocalDate retourPrevu = now.plusDays(dureePretJours);
        int idEmprunt = empruntDAO.enregistrerEmprunt(membreId, livreId, now, retourPrevu);

        return ServiceResult.ok("Emprunt enregistré (idEmprunt=" + idEmprunt + "). Retour prévu le " + retourPrevu + ".");
    }

    public ServiceResult retournerLivre(int idEmprunt) throws SQLException {
        Emprunt emprunt = empruntDAO.trouverParId(idEmprunt);
        if (emprunt == null) {
            return ServiceResult.fail("Emprunt introuvable (idEmprunt=" + idEmprunt + ").");
        }
        if (emprunt.estRetourne()) {
            return ServiceResult.fail("Cet emprunt est déjà retourné (idEmprunt=" + idEmprunt + ").");
        }

        LocalDate now = LocalDate.now();
        boolean ok = empruntDAO.enregistrerRetour(idEmprunt, now);
        if (!ok) {
            return ServiceResult.fail("Retour impossible (emprunt déjà retourné ou id invalide).");
        }

        // Remettre 1 exemplaire dans le stock
        livreDAO.incrementerStock(emprunt.getLivreId());

        // Recharger pour calcul pénalité avec date effective
        Emprunt updated = empruntDAO.trouverParId(idEmprunt);
        long retard = updated.calculerJoursRetard();
        long penalite = updated.calculerPenaliteFcfa();

        if (retard > 0) {
            return ServiceResult.ok("Retour enregistré. Retard: " + retard + " jour(s). Pénalité: " + penalite + " FCFA.");
        }
        return ServiceResult.ok("Retour enregistré. Aucun retard. Merci !");
    }

    public List<Emprunt> listerEmpruntsEnRetard() throws SQLException {
        return empruntDAO.listerEnRetard();
    }

    public List<Emprunt> listerTousLesEmprunts() throws SQLException {
        return empruntDAO.listerTous();
    }

    // Petit résultat typé : évite de jeter des exceptions fonctionnelles.
    public static final class ServiceResult {
        public final boolean success;
        public final String message;

        private ServiceResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static ServiceResult ok(String msg) {
            return new ServiceResult(true, msg);
        }

        public static ServiceResult fail(String msg) {
            return new ServiceResult(false, msg);
        }
    }
}
