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

    // VitaCore marka dili: çok renkli ama yumuşak ve sofistike.
    // Petrol/ördek yeşili ana kimlik; yavru ağzı/mercan, lila, lavanta,
    // turkuaz, gök mavisi, amber ve pembe işlevsel vurgu renkleridir.
    public static Color arkaPlan() { return dark ? rgb(27, 32, 47) : rgb(249, 247, 249); }
    public static Color yanMenu() { return dark ? rgb(28, 37, 55) : rgb(239, 241, 246); }
    public static Color yuzey() { return dark ? rgb(38, 46, 64) : rgb(255, 253, 252); }
    public static Color yuzey2() { return dark ? rgb(49, 58, 77) : rgb(243, 239, 245); }
    public static Color yuzey3() { return dark ? rgb(62, 69, 88) : rgb(235, 229, 239); }
    public static Color metin() { return dark ? rgb(244, 242, 247) : rgb(48, 48, 64); }
    public static Color ikincil() { return dark ? rgb(196, 198, 211) : rgb(105, 101, 117); }
    public static Color kenarlik() { return dark ? rgb(79, 86, 106) : rgb(225, 218, 228); }
    public static Color inputBg() { return dark ? rgb(31, 41, 59) : rgb(255, 253, 255); }

    // Canlı fakat pastel medikal vurgu seti: her modda kontrastlı metin rengi döndürür.
    public static Color turkuaz() { return dark ? rgb(139, 207, 199) : rgb(44, 110, 105); }
    public static Color turkuazSoluk() { return dark ? rgb(43, 77, 83) : rgb(218, 241, 239); }
    public static Color mavi() { return dark ? rgb(157, 190, 222) : rgb(57, 100, 143); }
    public static Color mor() { return dark ? rgb(196, 174, 218) : rgb(105, 78, 132); }
    public static Color mercan() { return dark ? rgb(231, 166, 151) : rgb(148, 80, 66); }
    public static Color amber() { return dark ? rgb(225, 194, 137) : rgb(130, 91, 38); }
    public static Color yesil() { return dark ? rgb(160, 202, 166) : rgb(57, 112, 73); }
    public static Color danger() { return dark ? rgb(231, 151, 160) : rgb(181, 91, 103); }
    public static Color pembe() { return dark ? rgb(222, 166, 195) : rgb(138, 71, 110); }
    public static Color camgobegi() { return dark ? rgb(145, 198, 215) : rgb(49, 105, 126); }
    public static Color lavanta() { return dark ? rgb(181, 177, 221) : rgb(126, 121, 174); }
    public static Color yavruAgzi() { return dark ? rgb(231, 177, 160) : rgb(190, 132, 116); }
    public static Color mint() { return dark ? rgb(157, 207, 188) : rgb(105, 157, 139); }
    public static Color softPembe() { return dark ? rgb(74, 55, 72) : rgb(248, 234, 239); }
    public static Color softLila() { return dark ? rgb(63, 58, 81) : rgb(241, 235, 246); }
    public static Color softMavi() { return dark ? rgb(48, 61, 80) : rgb(232, 239, 247); }
    public static Color softMercan() { return dark ? rgb(78, 58, 62) : rgb(249, 237, 233); }
    public static Color softAmber() { return dark ? rgb(75, 66, 53) : rgb(248, 242, 229); }

    public static Color sidebarText() { return dark ? rgb(247, 250, 247) : rgb(43, 53, 72); }
    public static Color sidebarMuted() { return dark ? rgb(194, 216, 207) : rgb(94, 105, 124); }
    public static Color navSelected() { return dark ? rgb(43, 105, 87) : rgb(218, 238, 232); }
    // Giriş/kayıt eylemleri her iki temada da koyu, yüksek kontrastlı yüzey kullanır.
    public static Color sidebarLoginFill() { return rgb(0, 104, 112); }
    public static Color sidebarRegisterFill() { return rgb(91, 66, 137); }
    public static Color sidebarLogoutFill() { return rgb(151, 57, 72); }
    public static Color sidebarActionText() { return Color.WHITE; }
    public static Color navIconSelected() { return dark ? rgb(244, 166, 145) : rgb(184, 111, 96); }
    public static Color navIconText() { return rgb(36, 59, 52); }
    public static Color heroStart() { return dark ? rgb(47, 76, 87) : rgb(77, 111, 126); }
    public static Color heroEnd() { return dark ? rgb(83, 67, 91) : rgb(139, 111, 133); }
    public static Color heroAccent() { return dark ? rgb(240, 193, 174) : rgb(255, 220, 199); }
    public static Color heroSubtle() { return rgb(245, 248, 243); }
    public static Color primaryHover() { return dark ? rgb(84, 153, 128) : rgb(42, 99, 78); }

    public static Color accentSurface(Color accent) { return blend(yuzey2(), accent, 0.08f); }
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
        UIManager.put("ComboBox.buttonBackground", surface); UIManager.put("ComboBox.buttonArrowColor", fg);
        UIManager.put("ComboBox.selectionBackground", turkuazSoluk()); UIManager.put("ComboBox.selectionForeground", fg);
        UIManager.put("PopupMenu.background", surface); UIManager.put("PopupMenu.foreground", fg);
        UIManager.put("PopupMenu.border", new LineBorder(border));
        UIManager.put("Menu.background", surface); UIManager.put("Menu.foreground", fg);
        UIManager.put("Menu.selectionBackground", soft); UIManager.put("Menu.selectionForeground", fg);
        UIManager.put("MenuItem.background", surface); UIManager.put("MenuItem.foreground", fg);
        UIManager.put("MenuItem.selectionBackground", turkuazSoluk()); UIManager.put("MenuItem.selectionForeground", fg);
        UIManager.put("MenuItem.disabledForeground", secondary);
        UIManager.put("MenuItem.acceleratorForeground", secondary); UIManager.put("MenuItem.acceleratorSelectionForeground", fg);
        UIManager.put("MenuBar.background", surface); UIManager.put("MenuBar.foreground", fg);
        UIManager.put("ScrollBar.background", bg); UIManager.put("ScrollBar.thumb", border);
        UIManager.put("ScrollBar.track", soft);
        UIManager.put("List.background", surface); UIManager.put("List.foreground", fg);
        UIManager.put("Table.background", surface); UIManager.put("Table.foreground", fg);
        UIManager.put("Table.selectionBackground", turkuazSoluk()); UIManager.put("Table.selectionForeground", fg);
        UIManager.put("TableHeader.background", soft); UIManager.put("TableHeader.foreground", fg);
        UIManager.put("Table.gridColor", border); UIManager.put("Table.focusCellBackground", soft); UIManager.put("Table.focusCellForeground", fg);
        UIManager.put("List.selectionBackground", turkuazSoluk()); UIManager.put("List.selectionForeground", fg);
        UIManager.put("TabbedPane.background", bg); UIManager.put("TabbedPane.foreground", fg);
        UIManager.put("TabbedPane.selected", surface); UIManager.put("TabbedPane.contentAreaColor", surface);
        UIManager.put("ScrollPane.background", bg); UIManager.put("Viewport.background", bg);
        UIManager.put("OptionPane.background", surface); UIManager.put("OptionPane.messageForeground", fg);
        UIManager.put("OptionPane.foreground", fg); UIManager.put("OptionPane.buttonBackground", soft); UIManager.put("OptionPane.buttonForeground", fg);
        UIManager.put("FileChooser.background", surface); UIManager.put("FileChooser.foreground", fg);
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
