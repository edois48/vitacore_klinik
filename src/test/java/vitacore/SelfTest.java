package vitacore;

import vitacore.model.HealthCalculations;
import vitacore.db.PasswordHashCompatibility;
import vitacore.ui.components.Tema;
import java.awt.Color;

/** Bagimsiz, veritabani gerektirmeyen hizli kontroller. IntelliJ'den main olarak calistirilabilir. */
public final class SelfTest {
    private SelfTest() {}
    public static void main(String[] args) {
        check(Math.abs(HealthCalculations.bmi(170, 70) - 24.2214) < 0.01, "VKİ hesaplama");
        check(Math.abs(HealthCalculations.waterLitres(70) - 2.31) < 0.001, "Su tahmini");
        check(Math.abs(HealthCalculations.calorieEstimate(52, 150) - 78) < 0.001, "Kalori tahmini");
        check(HealthCalculations.sleepGoal(16).contains("8–10"), "Yasa gore uyku araligi");
        check(HealthCalculations.departmentSuggestion("Bogazim agriyor").getKey().equals("Kulak Burun Bogaz"), "Poliklinik yonlendirme");
        check(HealthCalculations.departmentSuggestion("Gogsumde siddetli agri var").getKey().equals("Acil değerlendirme"), "Acil belirti onceligi");
        check(PasswordHashCompatibility.normalize("$2y$10$abcdefghijklmnopqrstuu123456789012345678901234567890").startsWith("$2a$"), "PHP BCrypt prefix compatibility");
        // Theme contrast checks: normal text >= 7:1, secondary and accent text >= 4.5:1.
        Tema.koyuTema(false);
        check(contrast(Tema.metin(), Tema.arkaPlan()) >= 7.0, "Light theme primary text contrast");
        check(contrast(Tema.ikincil(), Tema.arkaPlan()) >= 4.5, "Light theme secondary text contrast");
        Color[] lightAccents={Tema.turkuaz(),Tema.mavi(),Tema.mor(),Tema.mercan(),Tema.amber(),Tema.yesil(),Tema.pembe(),Tema.camgobegi()};
        for(int i=0;i<lightAccents.length;i++) {
            Color surface=Tema.accentSurface(lightAccents[i]);
            check(!surface.equals(Tema.yuzey2()),"Light theme accent surface tint "+i);
            check(contrast(lightAccents[i],surface)>=4.5,"Light theme accent contrast "+i);
        }
        Tema.koyuTema(true);
        check(contrast(Tema.metin(), Tema.arkaPlan()) >= 7.0, "Dark theme primary text contrast");
        check(contrast(Tema.ikincil(), Tema.arkaPlan()) >= 4.5, "Dark theme secondary text contrast");
        Color[] darkAccents={Tema.turkuaz(),Tema.mavi(),Tema.mor(),Tema.mercan(),Tema.amber(),Tema.yesil(),Tema.pembe(),Tema.camgobegi()};
        for(int i=0;i<darkAccents.length;i++) {
            Color surface=Tema.accentSurface(darkAccents[i]);
            check(!surface.equals(Tema.yuzey2()),"Dark theme accent surface tint "+i);
            check(contrast(darkAccents[i],surface)>=4.5,"Dark theme accent contrast "+i);
        }
        Tema.koyuTema(false);
        System.out.println("43/43 self-tests passed (including light/dark contrast).");
    }
    private static double contrast(Color a, Color b) {
        double x=luminance(a), y=luminance(b); return (Math.max(x,y)+0.05)/(Math.min(x,y)+0.05);
    }
    private static double luminance(Color c) {
        double r=linear(c.getRed()/255.0),g=linear(c.getGreen()/255.0),b=linear(c.getBlue()/255.0);
        return 0.2126*r+0.7152*g+0.0722*b;
    }
    private static double linear(double v) { return v<=0.04045?v/12.92:Math.pow((v+0.055)/1.055,2.4); }
    private static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); }
}
