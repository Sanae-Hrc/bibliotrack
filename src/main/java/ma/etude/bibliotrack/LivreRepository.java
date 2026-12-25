package ma.etude.bibliotrack;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LivreRepository {

    public List<Livre> lister() throws SQLException {
        String sql = "SELECT isbn, titre, exemplaires FROM livres ORDER BY titre, isbn";
        List<Livre> livres = new ArrayList<>();

        try (Connection connection = Database.connecter();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultats = statement.executeQuery()) {
            while (resultats.next()) {
                livres.add(new Livre(
                        resultats.getString("isbn"),
                        resultats.getString("titre"),
                        resultats.getInt("exemplaires")));
            }
        }

        return livres;
    }

    public Optional<Livre> trouverParIsbn(String isbn) throws SQLException {
        String sql = "SELECT isbn, titre, exemplaires FROM livres WHERE isbn = ?";

        try (Connection connection = Database.connecter();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);

            try (ResultSet resultat = statement.executeQuery()) {
                if (resultat.next()) {
                    return Optional.of(new Livre(
                            resultat.getString("isbn"),
                            resultat.getString("titre"),
                            resultat.getInt("exemplaires")));
                }
            }
        }

        return Optional.empty();
    }

    public void emprunter(String isbn, String emprunteur) throws SQLException {
        try (Connection connection = Database.connecter()) {
            connection.setAutoCommit(false);
            try {
                int exemplairesModifies;
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE livres SET exemplaires = exemplaires - 1 "
                                + "WHERE isbn = ? AND exemplaires > 0")) {
                    statement.setString(1, isbn);
                    exemplairesModifies = statement.executeUpdate();
                }

                if (exemplairesModifies == 0) {
                    throw new PretRefuseException("Stock insuffisant ou livre introuvable");
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO emprunts (isbn, emprunteur) VALUES (?, ?)")) {
                    statement.setString(1, isbn);
                    statement.setString(2, emprunteur);
                    statement.executeUpdate();
                }

                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public void retourner(String isbn, String emprunteur) throws SQLException {
        try (Connection connection = Database.connecter()) {
            connection.setAutoCommit(false);
            try {
                long empruntId;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT id FROM emprunts "
                                + "WHERE isbn = ? AND emprunteur = ? AND date_retour IS NULL "
                                + "LIMIT 1 FOR UPDATE")) {
                    statement.setString(1, isbn);
                    statement.setString(2, emprunteur);
                    try (ResultSet resultat = statement.executeQuery()) {
                        if (!resultat.next()) {
                            throw new PretRefuseException("Aucun emprunt actif correspondant");
                        }
                        empruntId = resultat.getLong("id");
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE emprunts SET date_retour = NOW() WHERE id = ? AND date_retour IS NULL")) {
                    statement.setLong(1, empruntId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Impossible de cloturer l'emprunt actif");
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE livres SET exemplaires = exemplaires + 1 WHERE isbn = ?")) {
                    statement.setString(1, isbn);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Livre introuvable pour le retour");
                    }
                }

                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    private static void rollback(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            cause.addSuppressed(rollbackException);
        }
    }
}
