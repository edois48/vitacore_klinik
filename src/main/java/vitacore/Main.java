package vitacore;

import vitacore.db.DbConfig;
import vitacore.db.DatabaseService;
import vitacore.model.Oturum;
import vitacore.ui.LoginFrame;
import vitacore.ui.MainFrame;
import vitacore.ui.components.Tema;
import javax.swing.*;

public class Main {
    public static void main(String[] args){
        try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
        SwingUtilities.invokeLater(()->{
            if(args.length>0&&"--login".equalsIgnoreCase(args[0])) {
                new LoginFrame(DbConfig.load()).setVisible(true);
            } else {
                boolean dark = args.length>1 && "dark".equalsIgnoreCase(args[1]);
                if(args.length>0 && "--preview".equalsIgnoreCase(args[0])) dark=args.length>1 && "dark".equalsIgnoreCase(args[1]);
                if(args.length>1 && ("dark".equalsIgnoreCase(args[1]) || "light".equalsIgnoreCase(args[1]))) Tema.koyuTema(dark);
                Oturum visitor=new Oturum(0,"ziyaretci","Ziyaretçi","admin",null,null);
                new MainFrame(new DatabaseService(DbConfig.load()),visitor,true).setVisible(true);
            }
        });
    }
}
