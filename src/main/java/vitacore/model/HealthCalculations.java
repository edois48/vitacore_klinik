package vitacore.model;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** VitaCore icin genel bilgilendirme hesaplari; klinik tani/tedavi amacli degildir. */
public final class HealthCalculations {
    private HealthCalculations() {}

    public static double bmi(double heightCm, double weightKg) {
        if (heightCm <= 0 || weightKg <= 0) throw new IllegalArgumentException("Boy ve kilo pozitif olmalidir.");
        double metres = heightCm / 100.0;
        return weightKg / (metres * metres);
    }

    /** PDF'deki metot asiri yukleme ornegine benzer sekilde, aktivite katsayili su tahmini. */
    public static double waterLitres(double weightKg) { return waterLitres(weightKg, 1.0); }
    public static double waterLitres(double weightKg, double activityFactor) {
        if (weightKg <= 0 || activityFactor <= 0) throw new IllegalArgumentException("Degerler pozitif olmalidir.");
        return Math.max(1.5, Math.min(4.0, weightKg * 0.033 * activityFactor));
    }

    public static String stepsGoal(int activityIndex) {
        String[] goals = {"4.000–6.000 adim", "6.000–8.000 adim", "8.000–10.000 adim"};
        if (activityIndex < 0 || activityIndex >= goals.length) return goals[1];
        return goals[activityIndex];
    }

    public static String sleepGoal(int age) {
        if (age < 0) throw new IllegalArgumentException("Yas negatif olamaz.");
        if (age < 1) return "Yas grubuna gore uyku duzeni icin pediatri rehberi alin.";
        if (age <= 2) return "Genel aralik: 11–14 saat (1–2 yas).";
        if (age <= 5) return "Genel aralik: 10–13 saat (3–5 yas).";
        if (age <= 12) return "Genel aralik: 9–12 saat (6–12 yas).";
        if (age <= 17) return "Genel aralik: 8–10 saat (13–17 yas).";
        if (age <= 64) return "Genel aralik: gecede en az 7 saat.";
        return "Genel aralik: genellikle 7–8 saat.";
    }

    public static double calorieEstimate(double kcalPer100g, double grams) {
        if (kcalPer100g < 0 || grams < 0) throw new IllegalArgumentException("Kalori ve porsiyon negatif olamaz.");
        return kcalPer100g * grams / 100.0;
    }

    public static String weatherTip(String weather) {
        return switch (weather) {
            case "Yagisli" -> "Disarida kaygan zeminlere dikkat edin; evde veya kapali alanda hafif hareket tercih edin.";
            case "Cok sicak" -> "Gunun serin saatlerini tercih edin, golgede kalin ve susuz kalmamaya dikkat edin.";
            case "Soguk" -> "Katmanli giyinin; isinma hareketleri yapin ve buzlu zeminlere dikkat edin.";
            default -> "Hava uygunsa acik havada rahat tempolu bir yuruyus planlayabilirsiniz.";
        };
    }

    /** Dizi + for-each + Map kullanarak anahtar kelime bazli, tani koymayan poliklinik yonlendirmesi. */
    public static Map.Entry<String, String> departmentSuggestion(String symptomText) {
        String text = symptomText == null ? "" : symptomText.toLowerCase(new Locale("tr", "TR"));
        if (text.isBlank()) return Map.entry("Belirti bilgisi gerekli", "Yasadiniginiz belirtiyi kisaca yazin.");
        if (containsAny(text, new String[]{"nefes alam", "nefes darl", "gogus agr", "göğüs ağr", "gogsum", "göğsüm", "bayil", "bayıl", "felc", "felç", "ani gucsuz", "ani güçsüz"}))
            return Map.entry("Acil değerlendirme", "Bu belirtiler acil olabilir. Beklemeyin; 112 Acil'i arayin veya en yakin acil servise basvurun.");
        String[][] rules = {
            {"Kulak Burun Bogaz", "bogaz", "boğaz", "yutkun", "kulak", "burun", "ses kis", "ses kıs", "sinuz", "sinüz"},
            {"Kardiyoloji", "carpinti", "çarpıntı", "kalp", "tansiyon"},
            {"Noroloji", "bas agr", "baş ağr", "migren", "uyusma", "uyuşma", "bas don", "baş dön"},
            {"Ortopedi ve Travmatoloji", "diz agr", "eklem", "bel agr", "sirt agr", "sırt ağr", "kemik", "burkul"},
            {"Dermatoloji", "kasinti", "kaşıntı", "dokuntu", "döküntü", "sivilce", "ben"},
            {"Goz Hastaliklari", "goz", "göz", "bulanık", "bulanik", "kizar", "kızar"},
            {"Dahiliye", "mide", "bulanti", "bulantı", "kusma", "ishal", "kabiz", "kabız", "ates", "ateş", "halsiz"},
            {"Beslenme ve Diyetetik", "beslenme", "kilo verm", "kilo al", "diyet"}
        };
        for (String[] rule : rules) {
            String department = rule[0];
            for (int i = 1; i < rule.length; i++) if (text.contains(rule[i]))
                return Map.entry(department, "Yazdiginiz belirti bu poliklinigin degerlendirme alanlarindan biri olabilir. Bu bir tani degildir; uygun bolum icin klinikle gorusun.");
        }
        if (text.contains("cocuk") || text.contains("çocuk") || text.contains("bebek"))
            return Map.entry("Cocuk Sagligi ve Hastaliklari", "Cocuk veya bebek sagligi icin cocuk sagligi polikliniginden bilgi alin.");
        return Map.entry("Genel değerlendirme", "Belirti tek basina bir bolum belirlemek icin yeterli olmayabilir. Dahiliye ile baslayabilir veya klinikten yonlendirme isteyebilirsiniz.");
    }

    private static boolean containsAny(String text, String[] keywords) {
        for (String keyword : keywords) if (text.contains(keyword)) return true;
        return false;
    }
}
