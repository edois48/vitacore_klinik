package vitacore;

import vitacore.db.DbConfig;
import vitacore.db.DatabaseService;
import vitacore.model.Oturum;
import vitacore.ui.MainFrame;
import vitacore.ui.components.Tema;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Captures the actual Java Swing visitor sidebar in the selected theme. */
public final class VisitorThemeCapture {
    public static void main(String[] args) throws Exception {
        boolean dark=args.length>0 && args[0].equalsIgnoreCase("dark");
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        new File("onizlemeler").mkdirs();
        Tema.koyuTema(dark);
        final MainFrame[] holder=new MainFrame[1];
        SwingUtilities.invokeAndWait(()->{
            MainFrame frame=new MainFrame(new DatabaseService(DbConfig.load()),
                new Oturum(0,"ziyaretci","Ziyaretçi","admin",null,null),true);
            frame.setSize(1440,900);frame.setLocation(0,0);frame.setVisible(true);holder[0]=frame;
        });
        Thread.sleep(700);
        MainFrame frame=holder[0];
        Rectangle b=frame.getBounds();
        BufferedImage image=new Robot().createScreenCapture(b);
        String name=dark?"VitaCore-5.17-Ziyaretci-Koyu-Tema.png":"VitaCore-5.17-Ziyaretci-Acik-Tema.png";
        ImageIO.write(image,"png",new File("onizlemeler",name));
        SwingUtilities.invokeAndWait(frame::dispose);
        System.exit(0);
    }
}
