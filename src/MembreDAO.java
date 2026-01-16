import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour manipuler les membres.
 */
public class MembreDAO {

    public int ajouter(Membre membre) throws SQLException {
        String sql = "INSERT INTO membres(nom, prenom, email, date_adhesion) VALUES(?,?,?,?) RETURNING id";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, membre.getNom());
            ps.setString(2, membre.getPrenom());
            ps.setString(3, membre.getEmail());
            ps.setDate(4, Date.valueOf(membre.getAdhesionDate()));

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM membres WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public Membre trouverParId(int id) throws SQLException {
        String sql = "SELECT id, nom, prenom, email, date_adhesion FROM membres WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return map(rs);
            }
        }
    }

    public List<Membre> rechercherParNom(String nom) throws SQLException {
        String sql = "SELECT id, nom, prenom, email, date_adhesion FROM membres WHERE LOWER(nom) LIKE LOWER(?) ORDER BY id ASC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + (nom == null ? "" : nom.trim()) + "%");

            List<Membre> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
            return out;
        }
    }

    private Membre map(ResultSet rs) throws SQLException {
        LocalDate adhesion = rs.getDate("date_adhesion").toLocalDate();
        return new Membre(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("email"),
                adhesion
        );
    }
}
