/**
 * Entité Livre.
 * Attributs demandés : id, titre, auteur, categorie, nombreExemplaires.
 */
public class Livre implements Affichable {
    private int id;
    private String titre;
    private String auteur;
    private String categorie;
    private int nombreExemplaires;

    public Livre() {
    }

    public Livre(int id, String titre, String auteur, String categorie, int nombreExemplaires) {
        this.id = id;
        this.titre = titre;
        this.auteur = auteur;
        this.categorie = categorie;
        this.nombreExemplaires = nombreExemplaires;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public int getNombreExemplaires() {
        return nombreExemplaires;
    }

    public void setNombreExemplaires(int nombreExemplaires) {
        if (nombreExemplaires < 0) {
            throw new IllegalArgumentException("Le nombre d'exemplaires ne peut pas être négatif.");
        }
        this.nombreExemplaires = nombreExemplaires;
    }

    @Override
    public String afficherDetails() {
        return String.format(
                "Livre{id=%d, titre='%s', auteur='%s', categorie='%s', exemplaires=%d}",
                id, titre, auteur, categorie, nombreExemplaires
        );
    }
}
