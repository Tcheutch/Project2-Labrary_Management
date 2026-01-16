/**
 * Point d'entrée.
 */
public class Main {
    public static void main(String[] args) {
        LivreDAO livreDAO = new LivreDAO();
        MembreDAO membreDAO = new MembreDAO();
        EmpruntDAO empruntDAO = new EmpruntDAO();

        BibliothequeService service = new BibliothequeService(livreDAO, membreDAO, empruntDAO);
        ConsoleMenu menu = new ConsoleMenu(service);

        menu.demarrer();
    }
}
