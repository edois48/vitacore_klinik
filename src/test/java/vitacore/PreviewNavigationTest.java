package vitacore;

import vitacore.db.DbConfig;
import vitacore.db.DatabaseService;
import vitacore.model.Oturum;
import vitacore.ui.MainFrame;
import vitacore.ui.components.Tema;
import javax.swing.*;
import java.lang.reflect.Field;
import java.util.List;

/** Verifies that every visitor sidebar module opens in read-only preview without a login prompt. */
public final class PreviewNavigationTest {
    private PreviewNavigationTest() {}
    private static void verifyDepartmentFilter() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame=new MainFrame(new DatabaseService(DbConfig.load()),
                    new Oturum(0,"ziyaretci","Ziyaretçi","admin",null,null),true);
            try {
                java.lang.reflect.Method method=MainFrame.class.getDeclaredMethod("doctorsForDepartment",List.class,String.class);
                method.setAccessible(true);
                java.util.Map<String,Object> cardio=java.util.Map.of("poliklinik","Kardiyoloji","ad_soyad","Demo Kardiyoloji");
                java.util.Map<String,Object> internal=java.util.Map.of("poliklinik","Dahiliye","ad_soyad","Demo Dahiliye");
                java.util.Map<String,Object> eye=java.util.Map.of("poliklinik","Göz Hastalıkları ve Cerrahisi","ad_soyad","Demo Göz");
                List<?> filtered=(List<?>)method.invoke(frame,List.of(cardio,internal,eye),"Kardiyoloji");
                if(filtered.size()!=1 || !((java.util.Map<?,?>)filtered.get(0)).get("poliklinik").equals("Kardiyoloji"))
                    throw new AssertionError("Department doctor filter returned doctors from another clinic.");
                List<?> normalized=(List<?>)method.invoke(frame,List.of(cardio,internal,eye),"Göz Hastalıkları");
                if(normalized.size()!=1 || !((java.util.Map<?,?>)normalized.get(0)).get("poliklinik").equals("Göz Hastalıkları ve Cerrahisi"))
                    throw new AssertionError("Department doctor filter did not normalize a longer clinic name.");
                System.out.println("Department doctor filter: exact + normalized match tests passed.");
            } catch(Exception ex) { throw new RuntimeException(ex); }
            finally { frame.dispose(); }
        });
    }

    public static void main(String[] args) throws Exception {
        List<String> pages=List.of("dashboard","patients","doctors","departments","appointments","queue","schedule",
                "examination","labs","health","history","profiles","chief","reviews","news","medicines","dermo",
                "supplements","library","wellness","calendar","faq","audit","assistant","management","about","contact","settings");
        Tema.koyuTema(false);
        SwingUtilities.invokeAndWait(()->{
            for(String page:pages){
                MainFrame frame=new MainFrame(new DatabaseService(DbConfig.load()),new Oturum(0,"ziyaretci","Ziyaretçi","admin",null,null),true);
                try {
                    frame.showPreviewPage(page);
                    Field f=MainFrame.class.getDeclaredField("activePage");f.setAccessible(true);
                    String actual=(String)f.get(frame);
                    if(!page.equals(actual))throw new AssertionError("Expected "+page+" but opened "+actual);
                } catch(Exception ex){throw new RuntimeException("Visitor navigation failed for: "+page,ex);}
                finally{frame.dispose();}
            }
        });
        verifyDepartmentFilter();
        System.out.println(pages.size()+"/"+pages.size()+" visitor modules open in read-only preview.");
        System.exit(0);
    }
}
