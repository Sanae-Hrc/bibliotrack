package ma.etude.bibliotrack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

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
}
