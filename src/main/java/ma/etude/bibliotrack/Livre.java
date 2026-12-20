package ma.etude.bibliotrack;

public record Livre(String isbn, String titre, int exemplairesDisponibles) {

    public Livre {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("L'ISBN est obligatoire");
        }

        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }

        if (exemplairesDisponibles < 0) {
            throw new IllegalArgumentException(
                    "Le stock ne peut pas etre negatif");
        }
    }

    public Livre avecStock(int nouveauStock) {
        return new Livre(isbn, titre, nouveauStock);
    }
}
