package vitacore.ui.components;
import javax.swing.*; import java.awt.*;
/** NTP örneğindeki yuvarlak panel bileşeninin tema duyarlı uyarlaması. */
public class YuvarlakPanel extends JPanel {
    private int radius; private Color fill, border;
    public YuvarlakPanel(int radius){this(radius,Tema.yuzey(),Tema.kenarlik());}
    public YuvarlakPanel(int radius,Color fill,Color border){this.radius=radius;this.fill=fill;this.border=border;setOpaque(false);}
    public void setPanelColors(Color fill,Color border){this.fill=fill;this.border=border;repaint();}
    @Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(fill);g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);if(border!=null){g2.setColor(border);g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);}g2.dispose();super.paintComponent(g);}
}
