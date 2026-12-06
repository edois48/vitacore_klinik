package vitacore;

import vitacore.db.DbConfig;
import vitacore.db.DatabaseService;
import vitacore.model.Oturum;
import vitacore.ui.LoginDialog;
import vitacore.ui.MainFrame;
import vitacore.ui.components.Tema;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Gercek Swing pencerelerinden farkli ekran boyutlari ve moduller icin onizleme goruntuleri uretir. */
public final class PreviewCapture {
    private static final File OUT = new File("onizlemeler");
    private record Shot(String page,String file,int width,int height,boolean dark) {}
    private static final Shot[] SHOTS={
        new Shot("dashboard","VitaCore-Swing-Ana-Panel.png",1440,900,false),
        new Shot("departments","VitaCore-Swing-Poliklinikler.png",1440,900,false),
        new Shot("doctors","VitaCore-Swing-Doktorlar.png",1440,900,false),
        new Shot("appointments","VitaCore-Swing-Randevular.png",1440,900,false),
        new Shot("dashboard","VitaCore-Swing-Karanlik-Tema.png",1440,900,true),
        new Shot("dashboard","VitaCore-Swing-Kucuk-Ekran.png",1000,760,false),
        new Shot("assistant","VitaCore-Swing-Akilli-Asistan.png",1440,900,false),
        new Shot("wellness","VitaCore-Swing-Saglikli-Yasam.png",1440,900,false),
        new Shot("news","VitaCore-Swing-WHO-Saglik-Gundemi.png",1440,900,false),
        new Shot("dermo","VitaCore-Swing-Dermokozmetik.png",1440,900,false)
    };
    private PreviewCapture() {}
    public static void main(String[] args) {
        OUT.mkdirs();
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch(Exception ignored) {}
        SwingUtilities.invokeLater(() -> capture(0));
    }
    private static void capture(int index) {
        if (index >= SHOTS.length) {
            Tema.koyuTema(false);
            LoginDialog login = new LoginDialog(null,new DatabaseService(DbConfig.load()),session->{},"Randevu oluşturmak ve kişisel işlemlere erişmek için giriş yapın.",false);
            new Timer(1800, e -> { save(login,"VitaCore-Swing-Giris.png"); ((Timer)e.getSource()).stop(); login.dispose(); captureRegister(); }).start();
            login.setVisible(true);
            return;
        }
        Shot shot=SHOTS[index];Tema.koyuTema(shot.dark());
        Oturum demo = new Oturum(1,"preview","Klinik Yöneticisi","admin",null,null);
        MainFrame frame = new MainFrame(new DatabaseService(DbConfig.load()), demo, true);
        frame.setVisible(true);
        frame.setSize(shot.width(),shot.height());
        frame.setLocationRelativeTo(null);
        frame.dispatchEvent(new java.awt.event.ComponentEvent(frame, java.awt.event.ComponentEvent.COMPONENT_RESIZED));
        frame.showPreviewPage(shot.page());
        new Timer(1800, e -> { save(frame,shot.file()); ((Timer)e.getSource()).stop(); frame.dispose(); capture(index+1); }).start();
    }
    private static void captureRegister(){
        LoginDialog register=new LoginDialog(null,new DatabaseService(DbConfig.load()),session->{},"Yeni hasta hesabınızı oluşturun.",true);
        new Timer(1800,e->{save(register,"VitaCore-Swing-Kayit.png");((Timer)e.getSource()).stop();register.dispose();System.exit(0);}).start();
        register.setVisible(true);
    }
    private static void save(Window window, String file) {
        try { Rectangle bounds=window.getBounds(); BufferedImage image=new Robot().createScreenCapture(bounds); ImageIO.write(image,"png",new File(OUT,file)); }
        catch(Exception ex) { ex.printStackTrace(); }
    }
}
