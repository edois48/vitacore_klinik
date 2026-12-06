package vitacore.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/** NTP örneğindeki hover efektli özel Swing düğmesinin VitaCore uyarlaması. */
public class ModernButon extends JButton {
    private Color normal, hover, current;
    private final int radius;
    public ModernButon(String text, Color normal, Color hover) { this(text, normal, hover, 14); }
    public ModernButon(String text, Color normal, Color hover, int radius) {
        super(text); this.normal=normal; this.hover=hover; this.current=normal; this.radius=radius;
        setForeground(Color.WHITE); setFont(Tema.medium()); setFocusPainted(false); setBorderPainted(false);
        setContentAreaFilled(false); setOpaque(false); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10,16,10,16));
        addMouseListener(new MouseAdapter(){ public void mouseEntered(MouseEvent e){current=ModernButon.this.hover; repaint();} public void mouseExited(MouseEvent e){current=ModernButon.this.normal; repaint();} });
    }
    public void setButtonColors(Color n, Color h) { normal=n; hover=h; current=n; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled()?current:Tema.kenarlik()); g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius); g2.dispose(); super.paintComponent(g);
    }
}
