package vitacore.ui.components;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.prefs.Preferences;

/** VitaCore 4.5: genç, canlı ama klinik güven hissini koruyan çift temalı tasarım sistemi. */
public final class Tema {
    private Tema() {}
    private static final Preferences PREFS = Preferences.userNodeForPackage(Tema.class);
    private static boolean dark = PREFS.getBoolean("darkTheme", false);

    public static void koyuTema(boolean value) { dark = value; PREFS.putBoolean("darkTheme", value); applyDefaults(); }
    public static boolean koyuMu() { return dark; }

    // VitaCore marka dili: lacivert + medikal mavi/turkuaz; mint, lila ve mercan yardımcı vurgular.
    // Kampüsüm Nerede'deki ördek yeşili/yavru ağzı yalnızca küçük ikincil dokunuşlarda korunur.
    public static Color arkaPlan() { return dark ? rgb(20, 29, 48) : rgb(242, 246, 253); }
    public static Color yanMenu() { return dark ? rgb(17, 29, 55) : rgb(28, 47, 83); }
    public static Color yuzey() { return dark ? rgb(31, 43, 66) : rgb(255, 255, 255); }
    public static Color yuzey2() { return dark ? rgb(40, 55, 81) : rgb(232, 239, 250); }
    public static Color yuzey3() { return dark ? rgb(51, 67, 94) : rgb(218, 229, 245); }
    public static Color metin() { return dark ? rgb(241, 246, 255) : rgb(29, 43, 72); }
    public static Color ikincil() { return dark ? rgb(184, 198, 220) : rgb(91, 108, 137); }
    public static Color kenarlik() { return dark ? rgb(66, 83, 113) : rgb(211, 222, 239); }
    public static Color inputBg() { return dark ? rgb(25, 37, 60) : rgb(250, 252, 255); }

    // Canlı fakat pastel medikal vurgu seti: her modda kontrastlı metin rengi döndürür.
    public static Color turkuaz() { return dark ? rgb(74, 213, 205) : rgb(8, 119, 126); }
    public static Color turkuazSoluk() { return dark ? rgb(43, 91, 99) : rgb(211, 246, 242); }
    public static Color mavi() { return dark ? rgb(126, 177, 255) : rgb(37, 91, 174); }
    public static Color mor() { return dark ? rgb(190, 160, 255) : rgb(91, 59, 174); }
    public static Color mercan() { return dark ? rgb(255, 160, 145) : rgb(174, 65, 61); }
    public static Color amber() { return dark ? rgb(255, 207, 119) : rgb(139, 87, 13); }
    public static Color yesil() { return dark ? rgb(122, 220, 177) : rgb(25, 119, 83); }
    public static Color danger() { return dark ? rgb(255, 137, 147) : rgb(190, 57, 75); }
    public static Color pembe() { return dark ? rgb(246, 163, 205) : rgb(157, 57, 111); }
    public static Color camgobegi() { return dark ? rgb(105, 207, 232) : rgb(18, 112, 145); }

    public static Color sidebarText() { return rgb(247, 250, 255); }
    public static Color sidebarMuted() { return rgb(190, 207, 232); }
    public static Color navSelected() { return dark ? rgb(47, 105, 132) : rgb(48, 119, 157); }
    public static Color navIconSelected() { return rgb(112, 235, 220); }
    public static Color navIconText() { return rgb(24, 56, 83); }
    public static Color heroStart() { return dark ? rgb(38, 65, 112) : rgb(45, 91, 157); }
    public static Color heroEnd() { return dark ? rgb(83, 69, 139) : rgb(105, 91, 190); }
    public static Color heroAccent() { return rgb(255, 166, 151); }
    public static Color heroSubtle() { return rgb(239, 247, 255); }
    public static Color primaryHover() { return dark ? rgb(104, 190, 211) : rgb(36, 107, 167); }

    public static Color accentSurface(Color accent) { return dark ? blend(yuzey2(), accent, 0.10f) : blend(Color.WHITE, accent, 0.12f); }
    public static Color beyaz() { return Color.WHITE; }
    public static Font normal() { return new Font("Segoe UI", Font.PLAIN, 14); }
    public static Font medium() { return new Font("Segoe UI", Font.BOLD, 13); }
    public static Font baslik() { return new Font("Segoe UI", Font.BOLD, 24); }
    public static Font altBaslik() { return new Font("Segoe UI", Font.BOLD, 17); }
    public static Font buyukSayi() { return new Font("Segoe UI", Font.BOLD, 29); }

    /** LAF bileşenlerinin varsayılan renklerini de temaya bağlar; açık/koyu modda beyaz yazı kaybolmaz. */
    public static void applyDefaults() {
        Color bg=arkaPlan(), surface=yuzey(), soft=yuzey2(), fg=metin(), secondary=ikincil(), border=kenarlik();
        UIManager.put("Panel.background", bg);
        UIManager.put("Label.foreground", fg);
        UIManager.put("Button.background", surface); UIManager.put("Button.foreground", fg);
        UIManager.put("ToggleButton.background", surface); UIManager.put("ToggleButton.foreground", fg);
        UIManager.put("TextField.background", inputBg()); UIManager.put("TextField.foreground", fg);
        UIManager.put("TextField.caretForeground", turkuaz()); UIManager.put("TextField.selectionBackground", turkuazSoluk()); UIManager.put("TextField.selectionForeground", fg);
        UIManager.put("PasswordField.background", inputBg()); UIManager.put("PasswordField.foreground", fg);
        UIManager.put("PasswordField.caretForeground", turkuaz()); UIManager.put("PasswordField.selectionBackground", turkuazSoluk()); UIManager.put("PasswordField.selectionForeground", fg);
        UIManager.put("TextArea.background", inputBg()); UIManager.put("TextArea.foreground", fg);
        UIManager.put("TextArea.caretForeground", turkuaz()); UIManager.put("TextArea.selectionBackground", turkuazSoluk()); UIManager.put("TextArea.selectionForeground", fg);
        UIManager.put("ComboBox.background", surface); UIManager.put("ComboBox.foreground", fg);
        UIManager.put("ComboBox.selectionBackground", turkuazSoluk()); UIManager.put("ComboBox.selectionForeground", fg);
        UIManager.put("ComboBox.disabledBackground", soft); UIManager.put("ComboBox.disabledForeground", secondary);
        UIManager.put("PopupMenu.background", surface); UIManager.put("PopupMenu.foreground", fg);
        UIManager.put("MenuItem.background", surface); UIManager.put("MenuItem.foreground", fg);
        UIManager.put("MenuItem.selectionBackground", turkuazSoluk()); UIManager.put("MenuItem.selectionForeground", fg);
        UIManager.put("List.background", surface); UIManager.put("List.foreground", fg);
        UIManager.put("Table.background", surface); UIManager.put("Table.foreground", fg);
        UIManager.put("Table.selectionBackground", turkuazSoluk()); UIManager.put("Table.selectionForeground", fg);
        UIManager.put("TableHeader.background", soft); UIManager.put("TableHeader.foreground", fg);
        UIManager.put("ScrollPane.background", bg); UIManager.put("Viewport.background", bg);
        UIManager.put("OptionPane.background", surface); UIManager.put("OptionPane.messageForeground", fg);
        UIManager.put("ToolTip.background", soft); UIManager.put("ToolTip.foreground", fg);
        UIManager.put("CheckBox.background", bg); UIManager.put("CheckBox.foreground", fg);
        UIManager.put("RadioButton.background", bg); UIManager.put("RadioButton.foreground", fg);
        UIManager.put("ProgressBar.background", soft); UIManager.put("ProgressBar.foreground", turkuaz());
        UIManager.put("Separator.foreground", border); UIManager.put("Separator.background", border);
        UIManager.put("control", surface); UIManager.put("text", fg); UIManager.put("nimbusBase", yanMenu());
    }

    private static Color blend(Color base, Color tint, float amount) {
        float a=Math.max(0f,Math.min(1f,amount));
        return new Color(Math.round(base.getRed()*(1-a)+tint.getRed()*a),
                Math.round(base.getGreen()*(1-a)+tint.getGreen()*a),
                Math.round(base.getBlue()*(1-a)+tint.getBlue()*a));
    }
    private static Color rgb(int r,int g,int b) { return new Color(r,g,b); }
}
