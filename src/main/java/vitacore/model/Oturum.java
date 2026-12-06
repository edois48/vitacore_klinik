package vitacore.model;

public record Oturum(int userId, String username, String fullName, String role, Integer patientId, Integer doctorId) {
    public boolean isAdmin(){ return "admin".equalsIgnoreCase(role) || "yonetici".equalsIgnoreCase(role); }
    public boolean isDoctor(){ return "doktor".equalsIgnoreCase(role); }
    public boolean isPatient(){ return "hasta".equalsIgnoreCase(role); }
    public boolean isReception(){ return "danisma".equalsIgnoreCase(role) || "sekreter".equalsIgnoreCase(role); }
}
