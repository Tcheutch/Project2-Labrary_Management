import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Validation console : évite les crashs et améliore l'UX.
 */
public final class Validation {

    private Validation() {
    }

    public static int lireInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Entrée invalide. Attendu: un nombre entier.");
            }
        }
    }

    public static int lireIntMin(Scanner sc, String prompt, int min) {
        while (true) {
            int v = lireInt(sc, prompt);
            if (v >= min) return v;
            System.out.println("Valeur trop petite. Minimum = " + min + ".");
        }
    }

    public static String lireNonVide(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isBlank()) return s;
            System.out.println("Champ obligatoire. Réessaie.");
        }
    }

    public static String lireEmail(Scanner sc, String prompt) {
        while (true) {
            String email = lireNonVide(sc, prompt);
            if (email.contains("@") && email.contains(".")) return email;
            System.out.println("Email invalide. Exemple: nom@domaine.com");
        }
    }

    public static LocalDate lireDateISO(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("Date invalide. Format attendu: YYYY-MM-DD");
            }
        }
    }
}
