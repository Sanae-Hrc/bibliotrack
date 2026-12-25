package ma.etude.bibliotrack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
public class LivreRepositoryIT {

    private final LivreRepository repository = new LivreRepository();

    @Test
    void listerLitLesLivresDepuisPostgres() throws SQLException {
        List<Livre> livres = repository.lister();

        assertFalse(livres.isEmpty());
        assertTrue(livres.stream().anyMatch(livre -> "978-1".equals(livre.isbn())));
    }

    @Test
    void trouverParIsbnLitLeLivreDepuisPostgres() throws SQLException {
        Optional<Livre> livre = repository.trouverParIsbn("978-1");

        assertTrue(livre.isPresent());
        assertEquals("DevOps Pratique", livre.get().titre());
    }

    @Test
    void emprunterEtRetournerMettentAJourStockEtEmprunt() throws SQLException {
        String isbn = insererLivre(1);
        String emprunteur = "integration-" + UUID.randomUUID();

        try {
            repository.emprunter(isbn, emprunteur);
            assertEquals(0, repository.trouverParIsbn(isbn).orElseThrow().exemplairesDisponibles());
            assertEquals(1, compterEmpruntsActifs(isbn, emprunteur));

            repository.retourner(isbn, emprunteur);
            assertEquals(1, repository.trouverParIsbn(isbn).orElseThrow().exemplairesDisponibles());
            assertEquals(0, compterEmpruntsActifs(isbn, emprunteur));

            PretRefuseException exception = assertThrows(
                    PretRefuseException.class,
                    () -> repository.retourner(isbn, emprunteur));
            assertEquals("Aucun emprunt actif correspondant", exception.getMessage());
            assertEquals(1, repository.trouverParIsbn(isbn).orElseThrow().exemplairesDisponibles());
        } finally {
            supprimerLivre(isbn);
        }
    }

    @Test
    void empruntsConcurrentsNeDepassentPasLeStockDisponible() throws Exception {
        String isbn = insererLivre(1);
        int nombreThreads = 5;
        ExecutorService executor = Executors.newFixedThreadPool(nombreThreads);
        CountDownLatch threadsPrets = new CountDownLatch(nombreThreads);
        CountDownLatch depart = new CountDownLatch(1);

        try {
            List<Future<Boolean>> resultats = new ArrayList<>();
            for (int i = 0; i < nombreThreads; i++) {
                String emprunteur = "concurrent-" + i;
                resultats.add(executor.submit(() -> {
                    threadsPrets.countDown();
                    if (!depart.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Les threads n'ont pas recu le signal de depart");
                    }
                    try {
                        repository.emprunter(isbn, emprunteur);
                        return true;
                    } catch (PretRefuseException e) {
                        return false;
                    }
                }));
            }

            assertTrue(threadsPrets.await(10, TimeUnit.SECONDS));
            depart.countDown();

            int succes = 0;
            int refus = 0;
            for (Future<Boolean> resultat : resultats) {
                if (resultat.get(20, TimeUnit.SECONDS)) {
                    succes++;
                } else {
                    refus++;
                }
            }

            assertEquals(1, succes);
            assertEquals(4, refus);
            assertEquals(0, repository.trouverParIsbn(isbn).orElseThrow().exemplairesDisponibles());
        } finally {
            depart.countDown();
            executor.shutdownNow();
            boolean termine = executor.awaitTermination(10, TimeUnit.SECONDS);
            try {
                supprimerLivre(isbn);
            } finally {
                assertTrue(termine);
            }
        }
    }

    private String insererLivre(int exemplaires) throws SQLException {
        String isbn = "integration-" + UUID.randomUUID();
        try (Connection connection = Database.connecter();
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO livres (isbn, titre, exemplaires) VALUES (?, ?, ?)")) {
            statement.setString(1, isbn);
            statement.setString(2, "Livre de test");
            statement.setInt(3, exemplaires);
            statement.executeUpdate();
        }
        return isbn;
    }

    private int compterEmpruntsActifs(String isbn, String emprunteur) throws SQLException {
        try (Connection connection = Database.connecter();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT COUNT(*) FROM emprunts WHERE isbn = ? AND emprunteur = ? AND date_retour IS NULL")) {
            statement.setString(1, isbn);
            statement.setString(2, emprunteur);
            try (ResultSet resultat = statement.executeQuery()) {
                resultat.next();
                return resultat.getInt(1);
            }
        }
    }

    private void supprimerLivre(String isbn) throws SQLException {
        try (Connection connection = Database.connecter();
                PreparedStatement supprimerEmprunts = connection.prepareStatement(
                        "DELETE FROM emprunts WHERE isbn = ?");
                PreparedStatement supprimerLivre = connection.prepareStatement(
                        "DELETE FROM livres WHERE isbn = ?")) {
            supprimerEmprunts.setString(1, isbn);
            supprimerEmprunts.executeUpdate();
            supprimerLivre.setString(1, isbn);
            supprimerLivre.executeUpdate();
        }
    }
}
