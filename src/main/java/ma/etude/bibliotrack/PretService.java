package ma.etude.bibliotrack;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class PretService {

    private final Map<String, Livre> catalogue = new LinkedHashMap<>();

    public void ajouterLivre(Livre livre) {
        catalogue.put(livre.isbn(), livre);
    }

    public void emprunter(String isbn) {

        Livre livre = catalogue.get(isbn);

        if (livre == null) {
            throw new PretRefuseException(
                    "Livre introuvable : " + isbn);
        }

        if (livre.exemplairesDisponibles() <= 0) {
            throw new PretRefuseException(
                    "Aucun exemplaire disponible pour : " + livre.titre());
        }

        catalogue.put(
                isbn,
                livre.avecStock(livre.exemplairesDisponibles() - 1));
    }

    public void retourner(String isbn) {

        Livre livre = catalogue.get(isbn);

        if (livre == null) {
            throw new PretRefuseException(
                    "Livre introuvable : " + isbn);
        }

        catalogue.put(
                isbn,
                livre.avecStock(livre.exemplairesDisponibles() + 1));
    }

    public Map<String, Livre> catalogue() {
        return Collections.unmodifiableMap(catalogue);
    }
}
