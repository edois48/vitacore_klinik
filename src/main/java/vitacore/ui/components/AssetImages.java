package vitacore.ui.components;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

/** Loads packaged images first, then falls back to project-relative files. */
public final class AssetImages {
    private AssetImages() {}
    public static ImageIcon load(String path, int width, int height, String fallbackText) {
        try {
            BufferedImage source = null;
            String normalized = path.replace('\\','/');
            while (normalized.startsWith("/")) normalized = normalized.substring(1);
            ClassLoader cl = AssetImages.class.getClassLoader();
            try (InputStream in = cl.getResourceAsStream(normalized)) { if (in != null) source = ImageIO.read(in); }
            if (source == null) {
                File file = new File(path);
                if (!file.isFile()) file = new File("../" + path);
                if (file.isFile()) source = ImageIO.read(file);
            }
            if (source == null) return placeholder(width, height, fallbackText);
            double scale = Math.max((double) width / source.getWidth(), (double) height / source.getHeight());
            int sw = Math.max(width, (int)Math.ceil(source.getWidth() * scale));
            int sh = Math.max(height, (int)Math.ceil(source.getHeight() * scale));
            BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
            g.drawImage(source, (width-sw)/2, (height-sh)/2, sw, sh, null); g.dispose();
            return new ImageIcon(out);
        } catch (Exception ex) { return placeholder(width, height, fallbackText); }
    }
    public static ImageIcon loadContained(String path, int width, int height, String fallbackText) {
        try {
            BufferedImage source = null; String normalized = path.replace('\\','/');
            while (normalized.startsWith("/")) normalized = normalized.substring(1);
            try (InputStream in = AssetImages.class.getClassLoader().getResourceAsStream(normalized)) { if (in != null) source = ImageIO.read(in); }
            if (source == null) { File f = new File(path); if (!f.isFile()) f = new File("../" + path); if (f.isFile()) source = ImageIO.read(f); }
            if (source == null) return placeholder(width,height,fallbackText);
            double scale=Math.min((double)width/source.getWidth(),(double)height/source.getHeight());
            int sw=Math.max(1,(int)Math.round(source.getWidth()*scale)), sh=Math.max(1,(int)Math.round(source.getHeight()*scale));
            BufferedImage out=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB); Graphics2D g=out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION,RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(source,(width-sw)/2,(height-sh)/2,sw,sh,null);g.dispose();return new ImageIcon(out);
        } catch(Exception ex){return placeholder(width,height,fallbackText);}
    }
    private static ImageIcon placeholder(int w, int h, String text) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics(); g.setColor(Tema.turkuazSoluk()); g.fillRoundRect(0,0,w,h,18,18);
        g.setColor(Tema.turkuaz()); g.setFont(new Font("Segoe UI",Font.BOLD,Math.max(16,w/5)));
        String value = text == null || text.isBlank() ? "VK" : text;
        FontMetrics fm=g.getFontMetrics(); g.drawString(value,(w-fm.stringWidth(value))/2,(h+fm.getAscent())/2-3); g.dispose();
        return new ImageIcon(out);
    }
}
