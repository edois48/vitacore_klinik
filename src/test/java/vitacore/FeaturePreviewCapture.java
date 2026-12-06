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
import java.lang.reflect.Field;

/** Captures real Swing panels for the 5.18 review package. */
public final class FeaturePreviewCapture {
    private FeaturePreviewCapture() {}
    public static void main(String[] args) throws Exception {
        File out=new File("onizlemeler");out.mkdirs();
        capture("dermo","VitaCore-5.18-Dermokozmetik.png",false,null);
        capture("supplements","VitaCore-5.18-Vitamin-Takviye.png",false,null);
        capture("medicines","VitaCore-5.18-Ilac-Rehberi-Koyu.png",true,null);
        capture("doctors","VitaCore-5.18-Kardiyoloji-Hekimleri.png",false,"Kardiyoloji");
        capture("calendar","VitaCore-5.18-Saglik-Takvimi.png",false,null);
        capture("faq","VitaCore-5.18-SSS-Koyu.png",true,null);
        System.out.println("6 real Swing feature previews captured.");
        System.exit(0);
    }
    private static void capture(String page,String file,boolean dark,String department) throws Exception {
        Tema.koyuTema(dark);
        final MainFrame[] holder=new MainFrame[1];
        SwingUtilities.invokeAndWait(()->{
            try {
                MainFrame frame=new MainFrame(new DatabaseService(DbConfig.load()),
                        new Oturum(0,"ziyaretci","Ziyaretçi","admin",null,null),true);
                frame.setSize(1280,800);frame.setLocation(0,0);frame.setVisible(true);
                frame.showPreviewPage(page);
                if(department!=null){
                    Field f=MainFrame.class.getDeclaredField("requestedDoctorDepartment");
                    f.setAccessible(true);f.set(frame,department);
                    java.lang.reflect.Method show=MainFrame.class.getDeclaredMethod("showPage",String.class);
                    show.setAccessible(true);show.invoke(frame,"doctors");
                }
                holder[0]=frame;
            } catch(Exception ex){throw new RuntimeException(ex);}
        });
        Thread.sleep(900);
        MainFrame frame=holder[0];
        Rectangle b=frame.getBounds();BufferedImage shot=new Robot().createScreenCapture(b);
        ImageIO.write(shot,"png",new File("onizlemeler",file));
        SwingUtilities.invokeAndWait(frame::dispose);
    }
}
