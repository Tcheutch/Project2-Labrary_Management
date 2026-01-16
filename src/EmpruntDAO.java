import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour manipuler les emprunts.
 */
public class EmpruntDAO {

    public int enregistrerEmprunt(int membreId, int livreId, LocalDate dateEmprunt, LocalDate dateRetourPrevue) throws SQLException {
        String sql = "INSERT INTO emprunts(membre_id, livre_id, date_emprunt, date_retour_prevue, date_retour_effective) VALUES(?,?,?,?,NULL) RETURNING id_emprunt";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, membreId);
            ps.setInt(2, livreId);
            ps.setDate(3, Date.valueOf(dateEmprunt));
            ps.setDate(4, Date.valueOf(dateRetourPrevue));

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean enregistrerRetour(int idEmprunt, LocalDate dateRetourEffective) throws SQLException {
        String sql = "UPDATE emprunts SET date_retour_effective=? WHERE id_emprunt=? AND date_retour_effective IS NULL";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dateRetourEffective));
            ps.setInt(2, idEmprunt);
            return ps.executeUpdate() == 1;
        }
    }

    public Emprunt trouverParId(int idEmprunt) throws SQLException {
        String sql = "SELECT id_emprunt, membre_id, livre_id, date_emprunt, date_retour_prevue, date_retour_effective FROM emprunts WHERE id_emprunt=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmprunt);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return map(rs);
            }
        }
    }

    public List<Emprunt> listerTous() throws SQLException {
        String sql = "SELECT id_emprunt, membre_id, livre_id, date_emprunt, date_retour_prevue, date_retour_effective FROM emprunts ORDER BY id_emprunt DESC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Emprunt> out = new ArrayList<>();
            while (rs.next()) {
                out.add(map(rs));
            }
            return out;
        }
    }

    public List<Emprunt> listerEnRetard() throws SQLException {
        // Non retournés ET date_retour_prevue dépassée
        String sql = "SELECT id_emprunt, membre_id, livre_id, date_emprunt, date_retour_prevue, date_retour_effective " +
                     "FROM emprunts WHERE date_retour_effective IS NULL AND date_retour_prevue < CURRENT_DATE ORDER BY date_retour_prevue ASC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Emprunt> out = new ArrayList<>();
            while (rs.next()) {
                out.add(map(rs));
            }
            return out;
        }
    }

    private Emprunt map(ResultSet rs) throws SQLException {
        LocalDate dateEmprunt = rs.getDate("date_emprunt").toLocalDate();
        LocalDate dateRetourPrevue = rs.getDate("date_retour_prevue").toLocalDate();

        Date retourEff = rs.getDate("date_retour_effective");
        LocalDate dateRetourEffective = (retourEff == null) ? null : retourEff.toLocalDate();

        return new Emprunt(
                rs.getInt("id_emprunt"),
                rs.getInt("membre_id"),
                rs.getInt("livre_id"),
                dateEmprunt,
                dateRetourPrevue,
                dateRetourEffective
        );
    }
}
