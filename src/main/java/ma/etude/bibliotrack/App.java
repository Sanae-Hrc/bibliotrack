package ma.etude.bibliotrack;

public class App {

        public static void main(String[] args) {

                PretService service = new PretService();

                service.ajouterLivre(
                                new Livre("978-1", "DevOps Pratique", 2));

                service.emprunter("978-1");

                String version = App.class.getPackage().getImplementationVersion();

                String label = version != null ? version : "dev";

                System.out.println(
                                "BiblioTrack " + label +
                                                " : 1 emprunt enregistre.");
        }
}
