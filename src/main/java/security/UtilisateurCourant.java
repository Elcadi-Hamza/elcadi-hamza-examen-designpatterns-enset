package security;
public class UtilisateurCourant {

    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void setRole(String role) {
        ROLE.set(role);
    }

    public static String getRole() {
        return ROLE.get();
    }

    public static boolean estAgent() {
        return "AGENT".equals(ROLE.get());
    }

    public static void clear() {
        ROLE.remove();
    }
}