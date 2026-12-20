package ma.etude.bibliotrack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LivreTest {

    @Test
    void refuseUnIsbnNull() {
        assertThrows(IllegalArgumentException.class, () -> new Livre(null, "Titre", 1));
    }

    @Test
    void refuseUnIsbnVide() {
        assertThrows(IllegalArgumentException.class, () -> new Livre(" ", "Titre", 1));
    }

    @Test
    void refuseUnTitreNull() {
        assertThrows(IllegalArgumentException.class, () -> new Livre("isbn", null, 1));
    }

    @Test
    void refuseUnTitreVide() {
        assertThrows(IllegalArgumentException.class, () -> new Livre("isbn", "", 1));
    }

    @Test
    void refuseUnStockNegatif() {
        assertThrows(IllegalArgumentException.class, () -> new Livre("isbn", "Titre", -1));
    }

    @Test
    void copieLeLivreAvecLeNouveauStock() {
        Livre original = new Livre("isbn", "Titre", 2);

        Livre copie = original.avecStock(4);

        assertEquals(2, original.exemplairesDisponibles());
        assertEquals(4, copie.exemplairesDisponibles());
    }
}
