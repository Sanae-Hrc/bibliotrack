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
}
