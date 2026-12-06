package vitacore.ui.components;
import javax.swing.*; import java.awt.*;
/** NTP ArkaPlanTasarimi örneğinden uyarlanmış yumuşak çift renk gradyanı. */
public class ArkaPlanTasarimi extends JPanel {
    private Color start,end;
    public ArkaPlanTasarimi(Color start,Color end){this.start=start;this.end=end;setOpaque(false);}
    @Override protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);g2.setPaint(new GradientPaint(0,0,start,getWidth(),getHeight(),end));g2.fillRoundRect(0,0,getWidth(),getHeight(),24,24);g2.dispose();}
}
