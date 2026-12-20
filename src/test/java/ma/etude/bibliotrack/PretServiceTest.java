package ma.etude.bibliotrack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PretServiceTest {

    private PretService service;

    @BeforeEach
    void init() {
        service = new PretService();
        service.ajouterLivre(new Livre("978-1", "DevOps Pratique", 1));
    }

    @Test
    void emprunteUnLivreDisponible() {
        service.emprunter("978-1");

        assertEquals(0, service.catalogue().get("978-1").exemplairesDisponibles());
    }

    @Test
    void refuseSiAucunExemplaireDisponible() {
        service.emprunter("978-1");

        assertThrows(PretRefuseException.class, () -> service.emprunter("978-1"));
    }

    @Test
    void refuseSiLeLivreEmprunteEstIntrouvable() {
        PretRefuseException exception = assertThrows(
                PretRefuseException.class,
                () -> service.emprunter("inconnu"));

        assertEquals("Livre introuvable : inconnu", exception.getMessage());
    }

    @Test
    void retourneUnLivreEtRestaureLeStock() {
        service.emprunter("978-1");
        service.retourner("978-1");

        assertEquals(1, service.catalogue().get("978-1").exemplairesDisponibles());
    }

    @Test
    void refuseDeRetournerUnLivreIntrouvable() {
        assertThrows(PretRefuseException.class, () -> service.retourner("inconnu"));
    }

    @Test
    void exposeUnCatalogueNonModifiable() {
        Map<String, Livre> catalogue = service.catalogue();

        assertThrows(UnsupportedOperationException.class, catalogue::clear);
    }
}
