package vitacore.db;

/** PHP password_hash() cikisindaki $2y$ onekini jBCrypt'in kabul ettigi $2a$ bicimine normalize eder. */
public final class PasswordHashCompatibility {
    private PasswordHashCompatibility() {}
    public static String normalize(String hash) {
        if (hash == null) return null;
        return hash.startsWith("$2y$") ? "$2a$" + hash.substring(4) : hash;
    }
}
