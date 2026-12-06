package vitacore;

import vitacore.model.Oturum;
import vitacore.ui.MainFrame;
import vitacore.ui.components.Tema;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Full Swing desktop screenshot harness: administrator role exposes every authorized module. */
public final class DesktopPanelCapture {
    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        new File("onizlemeler").mkdirs();
        capture(false,"dashboard","VitaCore-5.14-Light.png");
        capture(false,"patients","VitaCore-5.14-Patient-Allergy-Warning.png");
        capture(true,"dashboard","VitaCore-5.14-Dark.png");
    }
    private static void capture(boolean dark,String page,String name) throws Exception {
        Tema.koyuTema(dark);
        final MainFrame[] holder=new MainFrame[1];
        SwingUtilities.invokeAndWait(()->{
            MainFrame frame=new MainFrame(null,new Oturum(1,"demo.admin","Klinik Yöneticisi","admin",null,null),false);
            frame.setVisible(true);frame.setSize(1366,768);frame.setLocation(0,0);
            try { java.lang.reflect.Method show=MainFrame.class.getDeclaredMethod("showPage",String.class);show.setAccessible(true);show.invoke(frame,page); }
            catch(Exception ex){throw new RuntimeException(ex);}
            holder[0]=frame;
        });
        Thread.sleep(1100);
        MainFrame frame=holder[0];
        Rectangle b=frame.getBounds();BufferedImage image=new Robot().createScreenCapture(b);ImageIO.write(image,"png",new File("onizlemeler",name));
        SwingUtilities.invokeAndWait(frame::dispose);
    }
}
