import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Entité Emprunt.
 * Attributs demandés : idEmprunt, membreId, livreId, dateEmprunt,
 * dateRetourPrevue, dateRetourEffective.
 */
public class Emprunt implements Affichable {

    private static final int PENALITE_PAR_JOUR_FCFA = 100;

    private int idEmprunt;
    private int membreId;
    private int livreId;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective; // null si pas encore retourné

    public Emprunt() {
    }

    public Emprunt(int idEmprunt, int membreId, int livreId,
                   LocalDate dateEmprunt, LocalDate dateRetourPrevue, LocalDate dateRetourEffective) {
        this.idEmprunt = idEmprunt;
        this.membreId = membreId;
        this.livreId = livreId;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
        this.dateRetourEffective = dateRetourEffective;
    }

    public int getIdEmprunt() {
        return idEmprunt;
    }

    public void setIdEmprunt(int idEmprunt) {
        this.idEmprunt = idEmprunt;
    }

    public int getMembreId() {
        return membreId;
    }

    public void setMembreId(int membreId) {
        this.membreId = membreId;
    }

    public int getLivreId() {
        return livreId;
    }

    public void setLivreId(int livreId) {
        this.livreId = livreId;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public void setDateEmprunt(LocalDate dateEmprunt) {
        this.dateEmprunt = dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public void setDateRetourPrevue(LocalDate dateRetourPrevue) {
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public LocalDate getDateRetourEffective() {
        return dateRetourEffective;
    }

    public void setDateRetourEffective(LocalDate dateRetourEffective) {
        this.dateRetourEffective = dateRetourEffective;
    }

    public long calculerJoursRetard() {
        if (dateRetourPrevue == null) return 0;

        LocalDate reference = (dateRetourEffective != null) ? dateRetourEffective : LocalDate.now();
        long retard = ChronoUnit.DAYS.between(dateRetourPrevue, reference);
        return Math.max(0, retard);
    }

    public long calculerPenaliteFcfa() {
        return calculerJoursRetard() * PENALITE_PAR_JOUR_FCFA;
    }

    public boolean estRetourne() {
        return dateRetourEffective != null;
    }

    @Override
    public String afficherDetails() {
        return String.format(
                "Emprunt{idEmprunt=%d, membreId=%d, livreId=%d, dateEmprunt=%s, retourPrevu=%s, retourEffectif=%s, penalite=%d FCFA}",
                idEmprunt,
                membreId,
                livreId,
                dateEmprunt,
                dateRetourPrevue,
                dateRetourEffective,
                calculerPenaliteFcfa()
        );
    }
}
