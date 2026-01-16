import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour manipuler les livres.
 */
public class LivreDAO {

    public int ajouter(Livre livre) throws SQLException {
        String sql = "INSERT INTO livres(titre, auteur, categorie, nombre_exemplaires) VALUES(?,?,?,?) RETURNING id";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, livre.getTitre());
            ps.setString(2, livre.getAuteur());
            ps.setString(3, livre.getCategorie());
            ps.setInt(4, livre.getNombreExemplaires());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean modifier(Livre livre) throws SQLException {
        String sql = "UPDATE livres SET titre=?, auteur=?, categorie=?, nombre_exemplaires=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, livre.getTitre());
            ps.setString(2, livre.getAuteur());
            ps.setString(3, livre.getCategorie());
            ps.setInt(4, livre.getNombreExemplaires());
            ps.setInt(5, livre.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM livres WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public Livre trouverParId(int id) throws SQLException {
        String sql = "SELECT id, titre, auteur, categorie, nombre_exemplaires FROM livres WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return map(rs);
            }
        }
    }

    public List<Livre> rechercher(String titre, String auteur, String categorie) throws SQLException {
        // Recherche souple : on ignore les critères vides.
        StringBuilder sb = new StringBuilder(
                "SELECT id, titre, auteur, categorie, nombre_exemplaires FROM livres WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (titre != null && !titre.isBlank()) {
            sb.append(" AND LOWER(titre) LIKE LOWER(?)");
            params.add("%" + titre.trim() + "%");
        }
        if (auteur != null && !auteur.isBlank()) {
            sb.append(" AND LOWER(auteur) LIKE LOWER(?)");
            params.add("%" + auteur.trim() + "%");
        }
        if (categorie != null && !categorie.isBlank()) {
            sb.append(" AND LOWER(categorie) LIKE LOWER(?)");
            params.add("%" + categorie.trim() + "%");
        }

        sb.append(" ORDER BY id ASC");

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sb.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            List<Livre> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
            return out;
        }
    }

    public List<Livre> listerDisponibles() throws SQLException {
        String sql = "SELECT id, titre, auteur, categorie, nombre_exemplaires FROM livres WHERE nombre_exemplaires > 0 ORDER BY id ASC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Livre> out = new ArrayList<>();
            while (rs.next()) {
                out.add(map(rs));
            }
            return out;
        }
    }

    public boolean decrementerStock(int livreId) throws SQLException {
        String sql = "UPDATE livres SET nombre_exemplaires = nombre_exemplaires - 1 WHERE id=? AND nombre_exemplaires > 0";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, livreId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean incrementerStock(int livreId) throws SQLException {
        String sql = "UPDATE livres SET nombre_exemplaires = nombre_exemplaires + 1 WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, livreId);
            return ps.executeUpdate() == 1;
        }
    }

    private Livre map(ResultSet rs) throws SQLException {
        return new Livre(
                rs.getInt("id"),
                rs.getString("titre"),
                rs.getString("auteur"),
                rs.getString("categorie"),
                rs.getInt("nombre_exemplaires")
        );
    }
}
