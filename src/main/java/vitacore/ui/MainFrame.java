package vitacore.ui;

import vitacore.db.*;
import vitacore.model.*;
import vitacore.ui.components.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/** Ana masaüstü otomasyon penceresi. Bütün sayfalar CardLayout üzerinde yerel Swing ekranlarıdır. */
public class MainFrame extends JFrame {
    private final DatabaseService db;
    private final Oturum session;
    private final boolean preview;
    private JPanel contentHost, sidebar;
    private JLabel pageTitle, statusLabel;
    private String activePage="dashboard";
    private String requestedDoctorDepartment=null;
    private String activeDoctorDepartment="Tüm Branşlar";
    private boolean compactSidebar;
    private boolean captureMode;
    private int responsiveBand=-1;
    private javax.swing.Timer resizeTimer;
    private final Map<String,JButton> nav=new LinkedHashMap<>();
    private static final Font F=new Font("Segoe UI",Font.PLAIN,13);
    private static final String[] DEPT_NAMES={"Kardiyoloji","Dahiliye","Dermatoloji","Nöroloji","Ortopedi ve Travmatoloji","Göz Hastalıkları","Kulak Burun Boğaz","Kadın Hastalıkları ve Doğum","Çocuk Sağlığı ve Hastalıkları","Beslenme ve Diyetetik"};

    public MainFrame(DatabaseService db,Oturum session,boolean preview){
        super("VitaCore Klinik | Masaüstü Otomasyon Sistemi");this.db=db;this.session=session;this.preview=preview;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024,680));
        Rectangle usable=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.max(1024,usable.width),Math.max(680,usable.height));
        setLocation(usable.x,usable.y);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        compactSidebar=false;
        responsiveBand=widthBand();
        resizeTimer=new javax.swing.Timer(220,e->applyResponsiveLayout());
        resizeTimer.setRepeats(false);
        addComponentListener(new ComponentAdapter(){@Override public void componentResized(ComponentEvent e){if(resizeTimer!=null)resizeTimer.restart();}});
        rebuild();
    }
    private Color bg(){return Tema.arkaPlan();} private Color surface(){return Tema.yuzey();} private Color soft(){return Tema.yuzey2();}
    private Color fg(){return Tema.metin();} private Color muted(){return Tema.ikincil();} private Color accent(){return Tema.turkuaz();}


    private int availableContentWidth(){
        int w=contentHost!=null?contentHost.getWidth():0;
        if(w<320)w=getWidth()-(compactSidebar?100:270);
        return Math.max(300,w-44);
    }
    private int widthBand(){int w=getWidth();return w<760?0:w<980?1:w<1120?2:w<1320?3:4;}
    private int adaptiveColumns(int minCardWidth,int maxColumns){return Math.max(1,Math.min(maxColumns,availableContentWidth()/minCardWidth));}
    private GridLayout responsiveGrid(int minCardWidth,int maxColumns,int hgap,int vgap){return new GridLayout(0,adaptiveColumns(minCardWidth,maxColumns),hgap,vgap);}
    private void applyResponsiveLayout(){
        int band=widthBand();
        if(band!=responsiveBand){responsiveBand=band;showPage(activePage);}
    }
    private String navCode(String key){return switch(key){case "dashboard"->"OV";case "patients"->"HS";case "doctors"->"DR";case "departments"->"PL";case "appointments"->"RN";case "examination"->"MU";case "labs"->"LB";case "health"->"SD";case "assistant"->"AA";case "wellness"->"SY";case "management"->"KY";case "about"->"HA";case "contact"->"IL";case "settings"->"AY";case "history"->"GH";case "news"->"SG";case "medicines"->"IL";case "dermo"->"DK";case "supplements"->"VT";case "library"->"SK";case "profiles"->"UZ";case "reviews"->"HY";case "calendar"->"TK";case "audit"->"DN";default->"VK";};}
    private Icon navIcon(String key, boolean selected){
        int size=28; java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(size,size,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=img.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Color base=selected?Tema.navIconSelected():new Color(255,255,255,24);g.setColor(base);g.fillRoundRect(1,1,size-2,size-2,9,9);
        g.setColor(selected?Tema.navIconText():Tema.sidebarText());g.setFont(new Font("Segoe UI",Font.BOLD,9));
        String code=navCode(key);FontMetrics fm=g.getFontMetrics();g.drawString(code,(size-fm.stringWidth(code))/2,(size-fm.getHeight())/2+fm.getAscent());g.dispose();return new ImageIcon(img);
    }
    private boolean publicPage(String key){
        // Ziyaretçi modu bütün modüllerin örnek verili, salt-okunur önizlemesini açar.
        // Gerçek hasta verileri ve kayıt/değişiklik işlemleri yalnızca oturumla kullanılabilir.
        return preview || Set.of("dashboard","doctors","departments","chief","about","contact","news","medicines","dermo","supplements","library","wellness","assistant","calendar","faq").contains(key);
    }
    private void openAccessDialog(String requestedPage, boolean register){
        String purpose=requestedPage==null?"VitaCore Klinik hesabınıza giriş yapın.":switch(requestedPage){case "appointments"->"Randevu oluşturmak ve işlemlerinizi yönetmek için giriş yapın.";case "patients"->"Hasta kayıtlarına erişmek için giriş yapın.";default->"Bu işlemi gerçekleştirmek için hesabınıza giriş yapın.";};
        new LoginDialog(this,db,loggedIn->{dispose();MainFrame next=new MainFrame(db,loggedIn,false);next.setVisible(true);if(requestedPage!=null)next.showPage(requestedPage);},purpose,register).setVisible(true);
    }
    private String departmentAsset(String name){
        String n=name.toLowerCase(new Locale("tr","TR"));
        if(n.contains("kardiyoloji"))return "cardiology.jpg";if(n.contains("dahiliye"))return "internal.jpg";
        if(n.contains("dermatoloji"))return "dermatology.jpg";if(n.contains("nöroloji"))return "neurology.jpg";
        if(n.contains("ortopedi"))return "orthopedics.jpg";if(n.contains("göz"))return "ophthalmology.jpg";
        if(n.contains("kulak")||n.contains("burun"))return "ent.jpg";if(n.contains("kadın"))return "womens-health.jpg";
        if(n.contains("çocuk"))return "pediatrics.jpg";if(n.contains("beslenme"))return "nutrition.jpg";return "consultation.jpg";
    }
    private String departmentDescription(String name){
        String n=name.toLowerCase(new Locale("tr","TR"));
        if(n.contains("kardiyoloji"))return "Kalp ve damar sağlığının değerlendirilmesi, korunması ve düzenli takibi.";
        if(n.contains("dahiliye"))return "Yetişkinlerde genel sağlık değerlendirmesi ve iç hastalıklarının takibi.";
        if(n.contains("dermatoloji"))return "Cilt, saç ve tırnak sağlığına yönelik değerlendirme ve tedavi planlaması.";
        if(n.contains("nöroloji"))return "Beyin, omurilik, sinir sistemi ve nörolojik yakınmaların değerlendirilmesi.";
        if(n.contains("ortopedi"))return "Kemik, eklem, kas ve hareket sistemi sorunlarının değerlendirilmesi.";
        if(n.contains("göz"))return "Görme sağlığı, göz muayenesi ve göz hastalıklarının takibi.";
        if(n.contains("kulak"))return "Kulak, burun, boğaz ve baş-boyun bölgesine yönelik değerlendirme.";
        if(n.contains("kadın"))return "Kadın sağlığı, jinekolojik kontroller ve gebelik sürecine yönelik takip.";
        if(n.contains("çocuk"))return "Bebek, çocuk ve ergenlerin büyüme, gelişim ve sağlık takibi.";
        return "Beslenme alışkanlıkları, kişiye uygun beslenme planı ve sağlıklı yaşam danışmanlığı.";
    }
    private String departmentServices(String name){
        String n=name.toLowerCase(new Locale("tr","TR"));
        if(n.contains("kardiyoloji"))return "• EKG ve kalp ritmi değerlendirmesi\n• Tansiyon ve kardiyovasküler risk takibi\n• Kalp-damar hastalıkları danışmanlığı";
        if(n.contains("dahiliye"))return "• Genel dahili muayene\n• Diyabet ve tansiyon takibi\n• Sindirim sistemi ve metabolik hastalıkların değerlendirilmesi";
        if(n.contains("dermatoloji"))return "• Ben, leke ve cilt değişikliklerinin değerlendirilmesi\n• Akne ve egzama takibi\n• Saç ve tırnak sorunlarına yönelik danışmanlık";
        if(n.contains("nöroloji"))return "• Baş ağrısı ve migren değerlendirmesi\n• Baş dönmesi ve denge sorunlarının incelenmesi\n• Sinir sistemi hastalıklarının takibi";
        if(n.contains("ortopedi"))return "• Eklem ve kas-iskelet sistemi muayenesi\n• Spor yaralanmaları değerlendirmesi\n• Hareket kısıtlılığı ve ağrı takibi";
        if(n.contains("göz"))return "• Görme keskinliği değerlendirmesi\n• Göz tansiyonu ve rutin göz kontrolü\n• Göz hastalıklarının takibi";
        if(n.contains("kulak"))return "• İşitme ve kulak şikâyetlerinin değerlendirilmesi\n• Burun ve sinüs yakınmalarının incelenmesi\n• Boğaz ve ses sorunlarının değerlendirilmesi";
        if(n.contains("kadın"))return "• Rutin jinekolojik kontroller\n• Gebelik öncesi ve gebelik süreci takibi\n• Kadın sağlığı danışmanlığı";
        if(n.contains("çocuk"))return "• Büyüme ve gelişim izlemi\n• Çocukluk çağı hastalıklarının değerlendirilmesi\n• Aşı ve koruyucu sağlık danışmanlığı";
        return "• Beslenme alışkanlıklarının değerlendirilmesi\n• Kişiye uygun beslenme planı danışmanlığı\n• Kilo yönetimi ve sürdürülebilir yaşam alışkanlıkları";
    }
    private String departmentWhenToVisit(String name){
        String n=name.toLowerCase(new Locale("tr","TR"));
        if(n.contains("kardiyoloji"))return "Göğüs ağrısı, çarpıntı, nefes darlığı veya tansiyon takibi gereksiniminde değerlendirme için başvurulabilir. Ani ve şiddetli göğüs ağrısında poliklinik randevusu beklemeyip acil yardım alın.";
        if(n.contains("dahiliye"))return "Genel halsizlik, uzun süren ateş, metabolik hastalıkların takibi veya birden fazla sistemi ilgilendiren yakınmalarda başvurulabilir.";
        if(n.contains("dermatoloji"))return "Yeni oluşan veya değişen benler, geçmeyen döküntüler, kaşıntı, akne ve saç-tırnak sorunlarında değerlendirme alınabilir.";
        if(n.contains("nöroloji"))return "Tekrarlayan baş ağrısı, uyuşma, karıncalanma, denge bozukluğu veya nörolojik takip gereksiniminde başvurulabilir. Ani güç kaybı veya konuşma bozukluğunda acil yardım alın.";
        if(n.contains("ortopedi"))return "Eklem ağrısı, hareket kısıtlılığı, spor yaralanmaları ve kas-iskelet sistemi şikâyetlerinde başvurulabilir.";
        if(n.contains("göz"))return "Bulanık görme, gözde rahatsızlık, rutin kontrol veya gözlük numarası değerlendirmesi için başvurulabilir. Ani görme kaybında acil yardım alın.";
        if(n.contains("kulak"))return "İşitme azalması, kulak ağrısı, uzun süren burun tıkanıklığı, sinüs veya boğaz yakınmalarında başvurulabilir.";
        if(n.contains("kadın"))return "Rutin kadın sağlığı kontrolleri, adet düzensizlikleri, gebelik planlaması ve gebelik izlemi için başvurulabilir.";
        if(n.contains("çocuk"))return "Rutin çocuk sağlığı kontrolleri, büyüme-gelişme izlemi ve çocukluk çağı yakınmalarında başvurulabilir.";
        return "Beslenme düzenini iyileştirmek, kilo yönetimi veya özel beslenme gereksinimlerini değerlendirmek için danışmanlık alınabilir.";
    }
    private void showDepartmentDetails(String name, Map<String,Object> row){
        JDialog dialog=new JDialog(this,name+" | VitaCore Klinik",true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(0,12));root.setBackground(bg());root.setBorder(new EmptyBorder(16,16,16,16));
        JPanel hero=new ArkaPlanTasarimi(Tema.heroStart(),Tema.heroEnd());hero.setLayout(new BorderLayout(16,0));hero.setBorder(new EmptyBorder(12,14,12,14));
        JLabel photo=new JLabel(loadImage("assets/departments/"+departmentAsset(name),230,142));photo.setPreferredSize(new Dimension(230,142));hero.add(photo,BorderLayout.WEST);
        JPanel heading=new JPanel();heading.setOpaque(false);heading.setLayout(new BoxLayout(heading,BoxLayout.Y_AXIS));
        JLabel title=new JLabel(name);title.setFont(new Font("Segoe UI",Font.BOLD,21));title.setForeground(Color.WHITE);heading.add(title);heading.add(Box.createVerticalStrut(8));
        JTextArea intro=new JTextArea(departmentDescription(name));intro.setFont(new Font("Segoe UI",Font.PLAIN,13));intro.setForeground(new Color(235,242,246));intro.setOpaque(false);intro.setEditable(false);intro.setFocusable(false);intro.setLineWrap(true);intro.setWrapStyleWord(true);intro.setBorder(null);intro.setMaximumSize(new Dimension(410,54));heading.add(intro);heading.add(Box.createVerticalStrut(10));
        JLabel facts=new JLabel(""+str(row,"doktor_sayisi")+" hekim  ·  Günlük kapasite: "+str(row,"gunluk_kapasite")+"  ·  "+str(row,"konum"));facts.setForeground(new Color(210,235,241));facts.setFont(new Font("Segoe UI",Font.BOLD,11));heading.add(facts);hero.add(heading,BorderLayout.CENTER);root.add(hero,BorderLayout.NORTH);
        JPanel info=new JPanel(new GridLayout(1,2,12,0));info.setOpaque(false);
        KartPanelTasarimi services=card();services.setLayout(new BoxLayout(services,BoxLayout.Y_AXIS));JLabel sh=label("Hizmet ve değerlendirme alanları",15,true);sh.setForeground(Tema.turkuaz());services.add(sh);services.add(Box.createVerticalStrut(10));JTextArea serviceText=area(7);serviceText.setText(departmentServices(name));serviceText.setFont(new Font("Segoe UI",Font.PLAIN,12));serviceText.setForeground(fg());serviceText.setBackground(Tema.yuzey2());serviceText.setBorder(new EmptyBorder(10,10,10,10));services.add(serviceText);
        KartPanelTasarimi visit=card();visit.setLayout(new BoxLayout(visit,BoxLayout.Y_AXIS));JLabel vh=label("Hangi durumlarda başvurabilirsiniz?",15,true);vh.setForeground(Tema.mor());visit.add(vh);visit.add(Box.createVerticalStrut(10));JTextArea when=area(7);when.setText(departmentWhenToVisit(name));when.setFont(new Font("Segoe UI",Font.PLAIN,12));when.setForeground(fg());when.setBackground(Tema.yuzey2());when.setBorder(new EmptyBorder(10,10,10,10));visit.add(when);JLabel disclaimer=label("Bilgilendirme amaçlıdır; tanı veya tedavi önerisi yerine geçmez.",10,false);disclaimer.setForeground(muted());visit.add(Box.createVerticalStrut(8));visit.add(disclaimer);info.add(services);info.add(visit);root.add(info,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,9,0));actions.setOpaque(false);JButton doctors=secondary("Bu Bölümün Hekimleri");doctors.addActionListener(e->{dialog.dispose();requestedDoctorDepartment=name;showPage("doctors");});JButton appointment=primary("Randevu Al");appointment.addActionListener(e->{dialog.dispose();showPage("appointments");});JButton close=secondary("Kapat");close.addActionListener(e->dialog.dispose());actions.add(doctors);actions.add(appointment);actions.add(close);root.add(actions,BorderLayout.SOUTH);
        dialog.setContentPane(root);dialog.setSize(790,500);dialog.setMinimumSize(new Dimension(680,460));dialog.setLocationRelativeTo(this);dialog.setVisible(true);
    }

    private void rebuild(){
        Tema.applyDefaults();
        getContentPane().removeAll();nav.clear();
        setJMenuBar(buildMenuBar());
        JPanel root=new JPanel(new BorderLayout(0,0));root.setBackground(bg());
        sidebar=buildSidebar();sidebar.setVisible(true);sidebar.setMinimumSize(new Dimension(250,0));sidebar.setPreferredSize(new Dimension(258,0));
        root.add(sidebar,BorderLayout.WEST);
        JPanel main=new JPanel(new BorderLayout(0,0));main.setBackground(bg());main.add(buildTopbar(),BorderLayout.NORTH);
        contentHost=new JPanel(new BorderLayout());contentHost.setBackground(bg());main.add(contentHost,BorderLayout.CENTER);
        main.add(buildStatusbar(),BorderLayout.SOUTH);root.add(main,BorderLayout.CENTER);
        setContentPane(root);showPage(activePage);revalidate();repaint();
    }

    /** Klasik masaüstü uygulaması menü çubuğu; bütün yönlendirmeler mevcut Swing sayfalarına gider. */
    private JMenuBar buildMenuBar(){
        UIManager.put("MenuBar.background",surface());UIManager.put("MenuBar.foreground",fg());
        UIManager.put("Menu.foreground",fg());UIManager.put("Menu.background",surface());
        UIManager.put("Menu.selectionForeground",fg());UIManager.put("Menu.selectionBackground",Tema.accentSurface(Tema.turkuaz()));
        UIManager.put("MenuItem.foreground",fg());UIManager.put("MenuItem.background",surface());
        UIManager.put("MenuItem.selectionForeground",fg());UIManager.put("MenuItem.selectionBackground",Tema.accentSurface(Tema.turkuaz()));
        JMenuBar bar=new JMenuBar();bar.setBackground(surface());bar.setBorder(new MatteBorder(0,0,1,0,Tema.kenarlik()));
        JMenu file=new JMenu("Dosya");
        file.add(menuItem("Ana ekrana dön", "dashboard"));file.add(menuItem("Bağlantı ayarları", "settings"));
        file.addSeparator();
        JMenuItem exit=new JMenuItem(preview?"Önizlemeyi kapat":"Oturumu kapat");
        exit.addActionListener(e->{if(preview){dispose();}else{dispose();new MainFrame(new DatabaseService(db.getConfig()),new Oturum(0,"ziyaretci","Ziyaretçi","admin",null,null),true).setVisible(true);}});file.add(exit);
        JMenu operations=new JMenu("Klinik İşlemleri");
        addMenuPage(operations,"Hasta Yönetimi","patients");addMenuPage(operations,"Doktor Kadrosu","doctors");addMenuPage(operations,"Poliklinikler","departments");
        operations.addSeparator();addMenuPage(operations,"Randevular","appointments");addMenuPage(operations,"Hasta Sıra & Çağrı","queue");addMenuPage(operations,"Muayene Kayıtları","examination");addMenuPage(operations,"Laboratuvar","labs");
        JMenu health=new JMenu("Sağlık Bilgi Merkezi");addMenuPage(health,"WHO / Sağlık Gündemi","news");addMenuPage(health,"İlaç Rehberi","medicines");addMenuPage(health,"Dermokozmetik","dermo");addMenuPage(health,"Vitamin ve Takviyeler","supplements");addMenuPage(health,"Sağlık Kütüphanesi","library");addMenuPage(health,"Sağlıklı Yaşam","wellness");
        JMenu view=new JMenu("Görünüm");JMenuItem theme=new JMenuItem("Açık / Koyu temayı değiştir");theme.addActionListener(e->{Tema.koyuTema(!Tema.koyuMu());rebuild();});view.add(theme);
        JMenu help=new JMenu("Yardım");addMenuPage(help,"Sıkça Sorulan Sorular","faq");addMenuPage(help,"Hakkımızda","about");addMenuPage(help,"İletişim","contact");
        for(JMenu m:new JMenu[]{file,operations,health,view,help}){
            m.setForeground(fg());m.setBackground(surface());m.setOpaque(true);m.setFont(new Font("Segoe UI",Font.BOLD,12));
            m.setBorder(new EmptyBorder(7,10,7,10));
            m.getPopupMenu().setBackground(surface());m.getPopupMenu().setForeground(fg());
            m.getPopupMenu().setBorder(new LineBorder(Tema.kenarlik(),1,true));
            m.addMenuListener(new javax.swing.event.MenuListener(){
                public void menuSelected(javax.swing.event.MenuEvent e){stylePopup(m.getPopupMenu());}
                public void menuDeselected(javax.swing.event.MenuEvent e){}
                public void menuCanceled(javax.swing.event.MenuEvent e){}
            });
            bar.add(m);
        }
        bar.setOpaque(true);bar.setBackground(surface());bar.setForeground(fg());bar.setBorder(new MatteBorder(0,0,1,0,Tema.kenarlik()));
        bar.setUI(new javax.swing.plaf.basic.BasicMenuBarUI(){
            @Override public void paint(Graphics g,JComponent c){g.setColor(surface());g.fillRect(0,0,c.getWidth(),c.getHeight());}
        });
        return bar;
    }
    private void stylePopup(JPopupMenu popup){
        popup.setOpaque(true);popup.setBackground(surface());popup.setBorder(new LineBorder(Tema.kenarlik(),1,true));
        for(Component c:popup.getComponents()){
            if(c instanceof JMenuItem item){item.setOpaque(true);item.setBackground(surface());item.setForeground(fg());item.setFont(new Font("Segoe UI",Font.PLAIN,12));item.setBorder(new EmptyBorder(7,12,7,18));}
            else if(c instanceof JSeparator sep)sep.setForeground(Tema.kenarlik());
        }
    }
    private JMenuItem menuItem(String title,String page){JMenuItem item=new JMenuItem(title);item.setOpaque(true);item.setBackground(surface());item.setForeground(fg());item.setFont(new Font("Segoe UI",Font.PLAIN,12));item.addActionListener(e->showPage(page));return item;}
    private void addMenuPage(JMenu menu,String title,String page){if(allowed(page))menu.add(menuItem(title,page));}
    private JPanel buildSidebar(){
        JPanel p=new JPanel(new BorderLayout(0,8));p.setPreferredSize(new Dimension(258,0));p.setMinimumSize(new Dimension(258,0));p.setBackground(Tema.yanMenu());p.setBorder(new EmptyBorder(16,13,13,13));
        JPanel brand=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));brand.setOpaque(false);
        JButton logo=new JButton(AssetImages.loadContained("assets/brand/logo-mark.png",64,64,"VK"));
        logo.setToolTipText("Ana sayfaya dön");logo.setBorderPainted(false);logo.setContentAreaFilled(false);logo.setFocusPainted(false);logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));logo.addActionListener(e->showPage("dashboard"));brand.add(logo);
        {JPanel bt=new JPanel();bt.setOpaque(false);bt.setLayout(new BoxLayout(bt,BoxLayout.Y_AXIS));JLabel nm=new JLabel("VitaCore Klinik");nm.setForeground(Tema.sidebarText());nm.setFont(new Font("Segoe UI",Font.BOLD,17));JLabel sub=new JLabel("KLİNİK OTOMASYON SİSTEMİ");sub.setForeground(Tema.sidebarMuted());sub.setFont(new Font("Segoe UI",Font.BOLD,9));bt.add(nm);bt.add(sub);brand.add(bt);}
        p.add(brand,BorderLayout.NORTH);
        JPanel menu=new JPanel();menu.setOpaque(true);menu.setBackground(Tema.yanMenu());
        menu.setLayout(new BoxLayout(menu,BoxLayout.Y_AXIS));
        JLabel caption=new JLabel("  ÇALIŞMA ALANI");caption.setForeground(Tema.sidebarMuted());caption.setFont(new Font("Segoe UI",Font.BOLD,11));caption.setAlignmentX(Component.LEFT_ALIGNMENT);menu.add(caption);menu.add(Box.createVerticalStrut(8));
        String[][] groups={
            {"dashboard","Genel Bakış"},{"patients","Hasta Yönetimi"},{"doctors","Doktor Kadrosu"},{"departments","Poliklinikler"},{"appointments","Randevular"},{"queue","Hasta Sıra & Çağrı"},{"schedule","Doktor Çalışma Takvimi"},
            {"examination","Muayene Kayıtları"},{"labs","Laboratuvar"},{"health","Hasta Sağlık Dosyası"},{"history","Sağlık Geçmişim"},
            {"profiles","Doktor Uzmanlık Profilleri"},{"reviews","Hasta Değerlendirmeleri"},
            {"news","WHO / Sağlık Gündemi"},{"medicines","İlaç Rehberi"},{"dermo","Dermokozmetik Merkezi"},{"supplements","Vitamin & Takviyeler"},{"library","Sağlık Kütüphanesi"},{"wellness","Sağlıklı Yaşam"},
            {"calendar","Sağlık Takvimim"},{"audit","Erişim ve Denetim"},{"assistant","Akıllı Sağlık Asistanı"},{"management","Klinik Yönetimi"},{"about","Hakkımızda"},{"contact","İletişim"},{"settings","Bağlantı Ayarları"}};
        String lastGroup="";
        for(String[] it:groups){if(!allowed(it[0]))continue;String group=switch(it[0]){case "dashboard","patients","doctors","departments","appointments","queue","schedule"->"OPERASYON";case "examination","labs","health","history"->"HASTA VE TEDAVİ";case "profiles","reviews"->"UZMANLIK";case "news","medicines","dermo","supplements","library","wellness"->"SAĞLIK BİLGİ MERKEZİ";default->"YÖNETİM VE DESTEK";};if(!group.equals(lastGroup)){if(!lastGroup.isEmpty())menu.add(Box.createVerticalStrut(8));JLabel gh=new JLabel("  "+group);gh.setForeground(Tema.sidebarMuted());gh.setFont(new Font("Segoe UI",Font.BOLD,10));gh.setAlignmentX(Component.LEFT_ALIGNMENT);menu.add(gh);menu.add(Box.createVerticalStrut(4));lastGroup=group;}menu.add(navButton(it[0],"",it[1]));}
        JScrollPane menuScroll=new JScrollPane(menu);menuScroll.setBorder(BorderFactory.createEmptyBorder());menuScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);menuScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);menuScroll.setBackground(Tema.yanMenu());menuScroll.getViewport().setBackground(Tema.yanMenu());menuScroll.setOpaque(true);menuScroll.getViewport().setOpaque(true);menuScroll.getVerticalScrollBar().setBackground(Tema.yanMenu());menuScroll.getVerticalScrollBar().setForeground(Tema.sidebarMuted());menuScroll.getVerticalScrollBar().setUnitIncrement(18);menuScroll.getVerticalScrollBar().setPreferredSize(new Dimension(9,0));menuScroll.getVerticalScrollBar().setOpaque(true);menuScroll.getViewport().setView(menu);menuScroll.setViewportBorder(null);p.add(menuScroll,BorderLayout.CENTER);
        JPanel bottom=new JPanel();bottom.setOpaque(false);bottom.setLayout(new BoxLayout(bottom,BoxLayout.Y_AXIS));
        bottom.add(new JSeparator());bottom.add(Box.createVerticalStrut(7));
        JPanel user=new JPanel(new BorderLayout(8,0));user.setOpaque(false);user.setBorder(new EmptyBorder(compactSidebar?7:12,4,6,3));
        JLabel avatar=new JLabel(preview?"VK":initials(session.fullName()),SwingConstants.CENTER);avatar.setOpaque(true);avatar.setBackground(new Color(25,124,137));avatar.setForeground(Color.WHITE);avatar.setFont(new Font("Segoe UI",Font.BOLD,12));avatar.setPreferredSize(new Dimension(36,36));user.add(avatar,BorderLayout.WEST);
        {JPanel who=new JPanel();who.setOpaque(false);who.setLayout(new BoxLayout(who,BoxLayout.Y_AXIS));JLabel un=new JLabel(preview?"Ziyaretçi":session.fullName());un.setForeground(Tema.sidebarText());un.setFont(new Font("Segoe UI",Font.BOLD,11));JLabel role=new JLabel(preview?"Genel görüntüleme":roleText(session.role()));role.setForeground(Tema.sidebarMuted());role.setFont(new Font("Segoe UI",Font.PLAIN,10));who.add(un);who.add(role);user.add(who,BorderLayout.CENTER);}
        bottom.add(user);
        if(preview){
            JPanel accessActions=new JPanel(new GridLayout(1,2,8,0));accessActions.setOpaque(false);
            JButton loginBtn=new SidebarActionButton("Giriş Yap");loginBtn.setToolTipText("Giriş Yap");styleSidebarAction(loginBtn);loginBtn.addActionListener(e->openAccessDialog(null,false));
            JButton registerBtn=new SidebarActionButton("Kayıt Ol");registerBtn.setToolTipText("Hasta hesabı oluştur");styleSidebarAction(registerBtn);registerBtn.addActionListener(e->openAccessDialog(null,true));
            accessActions.add(loginBtn);accessActions.add(registerBtn);accessActions.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));accessActions.setPreferredSize(new Dimension(230,44));bottom.add(accessActions);
        }else{
            JButton logout=new SidebarActionButton("Oturumu Kapat");logout.setToolTipText("Oturumu kapat");styleSidebarAction(logout);
            logout.addActionListener(e->{dispose();new MainFrame(new DatabaseService(db.getConfig()),new Oturum(0,"ziyaretci","Ziyaretçi","admin",null,null),true).setVisible(true);});bottom.add(logout);
        }
        p.add(bottom,BorderLayout.SOUTH);return p;
    }
    private void styleSidebarAction(JButton b){
        b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setHorizontalAlignment(SwingConstants.CENTER);
        b.setForeground(Tema.sidebarActionText());b.setOpaque(false);b.setContentAreaFilled(false);b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(8,6,8,6));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMinimumSize(new Dimension(96,44));b.setPreferredSize(new Dimension(112,44));b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
    }
    /** LAF-independent, high-contrast controls: always white text on distinct deep teal/plum surfaces. */
    private final class SidebarActionButton extends JButton {
        private boolean hovered;
        SidebarActionButton(String text){
            super(text);setFont(new Font("Segoe UI",Font.BOLD,12));setForeground(Tema.sidebarActionText());
            setOpaque(false);setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);setRolloverEnabled(false);
            addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){hovered=true;repaint();}public void mouseExited(MouseEvent e){hovered=false;repaint();}});
        }
        private Color fillColor(){
            String t=getText().toLowerCase(Locale.ROOT);
            if(t.contains("kayıt"))return Tema.sidebarRegisterFill();
            if(t.contains("kapat"))return Tema.sidebarLogoutFill();
            return Tema.sidebarLoginFill();
        }
        @Override protected void paintComponent(Graphics graphics){
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color fill=fillColor();
            if(hovered)fill=fill.brighter();
            g.setColor(fill);g.fillRoundRect(1,1,getWidth()-3,getHeight()-2,10,10);
            g.setColor(hovered?Color.WHITE:new Color(255,255,255,105));g.drawRoundRect(1,1,getWidth()-3,getHeight()-2,10,10);
            g.setFont(getFont());g.setColor(Color.WHITE);FontMetrics fm=g.getFontMetrics();String t=getText();
            int x=(getWidth()-fm.stringWidth(t))/2;
            g.drawString(t,x,(getHeight()-fm.getHeight())/2+fm.getAscent());
            if(isFocusOwner()){g.setStroke(new BasicStroke(2f));g.setColor(Tema.yavruAgzi());g.drawRoundRect(3,3,getWidth()-7,getHeight()-6,8,8);}
            g.dispose();
        }
    }
    private boolean allowed(String key){if(preview)return true;if(key.equals("faq"))return true;if(session.isAdmin())return true;if(session.isDoctor())return !Set.of("management").contains(key);if(session.isReception())return !Set.of("examination","health","wellness","assistant").contains(key);if(session.isPatient())return Set.of("dashboard","appointments","labs","health","history","calendar","wellness","assistant","doctors","departments","chief","profiles","reviews","news","medicines","dermo","supplements","library","about","contact").contains(key);return true;}
    /** LAF bağımsız gezinme düğmesi: Windows açık/koyu teması metin rengini ezemez. */
    private final class SidebarNavButton extends JButton {
        private final String pageKey, caption, code;
        private boolean hovered;
        SidebarNavButton(String pageKey,String caption){
            this.pageKey=pageKey;this.caption=caption;this.code=navCode(pageKey);
            setText(caption);setToolTipText(caption);setFont(new Font("Segoe UI",Font.BOLD,12));
            setForeground(Tema.sidebarText());setOpaque(false);setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);
            setFocusable(true);setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);setHorizontalAlignment(SwingConstants.LEFT);
            setPreferredSize(new Dimension(228,46));setMinimumSize(new Dimension(205,46));setMaximumSize(new Dimension(Integer.MAX_VALUE,46));
            addMouseListener(new MouseAdapter(){
                @Override public void mouseEntered(MouseEvent e){hovered=true;repaint();}
                @Override public void mouseExited(MouseEvent e){hovered=false;repaint();}
            });
        }
        @Override protected void paintComponent(Graphics graphics){
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            boolean selected=pageKey.equals(activePage);
            Color base=selected?Tema.navSelected():hovered?(Tema.koyuMu()?new Color(255,255,255,24):new Color(25,45,70,13)):Tema.yanMenu();
            g.setColor(base);g.fillRoundRect(1,1,getWidth()-3,getHeight()-2,10,10);
            if(selected){g.setColor(Tema.yavruAgzi());g.fillRoundRect(1,5,4,getHeight()-10,4,4);}
            int chipX=11,chipY=(getHeight()-27)/2;
            g.setColor(selected?(Tema.koyuMu()?new Color(255,255,255,218):new Color(255,255,255,235)):(Tema.koyuMu()?new Color(255,255,255,32):new Color(35,55,80,18)));
            g.fillRoundRect(chipX,chipY,30,27,8,8);
            g.setColor(selected?Tema.navIconText():Tema.sidebarText());
            g.setFont(new Font("Segoe UI",Font.BOLD,9));FontMetrics cf=g.getFontMetrics();
            g.drawString(code,chipX+(30-cf.stringWidth(code))/2,(getHeight()-cf.getHeight())/2+cf.getAscent());
            g.setColor(Tema.sidebarText());g.setFont(new Font("Segoe UI",Font.BOLD,12));
            int tx=chipX+41, maxW=getWidth()-tx-9;String shown=caption;FontMetrics fm=g.getFontMetrics();
            while(!shown.isEmpty()&&fm.stringWidth(shown)>maxW)shown=shown.substring(0,shown.length()-1);
            if(!shown.equals(caption)&&shown.length()>2){while(shown.length()>1&&fm.stringWidth(shown+"…")>maxW)shown=shown.substring(0,shown.length()-1);shown+="…";}
            g.drawString(shown,tx,(getHeight()-fm.getHeight())/2+fm.getAscent());
            if(isFocusOwner()){g.setColor(Tema.yavruAgzi());g.drawRoundRect(2,2,getWidth()-5,getHeight()-4,9,9);}
            g.dispose();
        }
    }
    private JButton navButton(String key,String icon,String text){
        JButton b=new SidebarNavButton(key,text);
        b.addActionListener(e->showPage(key));nav.put(key,b);return b;
    }
    private JPanel buildTopbar(){
        JPanel top=new JPanel(new BorderLayout(12,0));top.setBackground(surface());top.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,Tema.kenarlik()),new EmptyBorder(8,16,8,14)));
        JPanel title=new JPanel();title.setOpaque(false);title.setLayout(new BoxLayout(title,BoxLayout.Y_AXIS));
        pageTitle=new JLabel(titleFor(activePage));pageTitle.setForeground(fg());pageTitle.setFont(new Font("Segoe UI",Font.BOLD,18));
        JLabel date=new JLabel(java.time.LocalDate.now().toString()+"   |   Klinik operasyon merkezi");date.setForeground(muted());date.setFont(new Font("Segoe UI",Font.PLAIN,10));title.add(pageTitle);title.add(Box.createVerticalStrut(3));title.add(date);top.add(title,BorderLayout.WEST);
        JToolBar tools=new JToolBar();tools.setFloatable(false);tools.setRollover(true);tools.setOpaque(false);tools.setBorderPainted(false);tools.setBackground(surface());
        JTextField search=new MetinKutusuTasarimi(18);search.setToolTipText("Hasta veya doktor arayın");search.setText("Hasta / doktor ara");search.setForeground(muted());search.setPreferredSize(new Dimension(210,32));search.setMaximumSize(new Dimension(210,32));search.addFocusListener(new FocusAdapter(){public void focusGained(FocusEvent e){if(search.getText().equals("Hasta / doktor ara")){search.setText("");search.setForeground(fg());}}public void focusLost(FocusEvent e){if(search.getText().isBlank()){search.setText("Hasta / doktor ara");search.setForeground(muted());}}});search.addActionListener(e->{String q=search.getText().trim();if(!q.isBlank()&&!q.equals("Hasta / doktor ara")){showPage("patients");}});search.setVisible(!preview);if(!preview){tools.add(new JLabel("Ara: "));tools.add(search);tools.addSeparator(new Dimension(10,1));}
        JButton home=toolButton("Ana Sayfa");home.addActionListener(e->showPage("dashboard"));tools.add(home);
        JButton theme=toolButton(Tema.koyuMu()?"Açık Tema":"Koyu Tema");theme.addActionListener(e->{Tema.koyuTema(!Tema.koyuMu());rebuild();});tools.add(theme);
        if(preview){JButton signIn=toolButton("Giriş Yap");signIn.addActionListener(e->openAccessDialog(null,false));tools.add(signIn);}
        else{JButton bell=toolButton("Bildirimler");bell.addActionListener(e->JOptionPane.showMessageDialog(this,"Şu anda yeni bildiriminiz bulunmuyor.","Bildirimler",JOptionPane.INFORMATION_MESSAGE));tools.add(bell);JLabel signed=new JLabel("  "+session.fullName()+"  ");signed.setForeground(Tema.turkuaz());signed.setFont(new Font("Segoe UI",Font.BOLD,11));tools.add(signed);}
        top.add(tools,BorderLayout.EAST);return top;
    }
    private JButton toolButton(String text){JButton b=new JButton(text);b.setFont(new Font("Segoe UI",Font.PLAIN,12));b.setForeground(fg());b.setBackground(soft());b.setOpaque(true);b.setContentAreaFilled(true);b.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik()),new EmptyBorder(7,11,7,11)));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}

    private JPanel buildStatusbar(){JPanel p=new JPanel(new BorderLayout());p.setBackground(surface());p.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Tema.kenarlik()),new EmptyBorder(7,17,7,17)));statusLabel=new JLabel(preview?"●  Ziyaretçi görünümü · İşlemler için Giriş Yap":"●  Güvenli oturum açık · MySQL / JDBC bağlantısı");statusLabel.setFont(new Font("Segoe UI",Font.PLAIN,10));statusLabel.setForeground(muted());JLabel right=new JLabel("VitaCore Desktop 5.18 · Java Swing");right.setForeground(muted());right.setFont(new Font("Segoe UI",Font.PLAIN,10));right.setText("VitaCore Desktop 5.18 · Java Swing");p.add(statusLabel,BorderLayout.WEST);p.add(right,BorderLayout.EAST);return p;}
    private void status(String s){if(statusLabel!=null)statusLabel.setText("●  "+s);}

    /** Test/preview harness icin sayfa degistirme girisi. */
    public void showPreviewPage(String key){ if(!preview) throw new IllegalStateException("Yalnizca onizleme penceresinde kullanilabilir."); captureMode=true;try{activePage=key;rebuild();showPage(key);}finally{captureMode=false;} }

    private void showPage(String key){if(!publicPage(key)&&!allowed(key)){openAccessDialog(key,false);return;}activePage=key;if(sidebar!=null)sidebar.setVisible(true);for(Map.Entry<String,JButton> e:nav.entrySet()){e.getValue().repaint();}contentHost.removeAll();JPanel page;
        switch(key){case "patients":page=patientsPage();break;case "doctors":page=doctorsPage();break;case "departments":page=departmentsPage();break;case "appointments":page=appointmentsPage();break;case "queue":page=queuePage();break;case "schedule":page=schedulePage();break;case "examination":page=examinationPage();break;case "labs":page=labsPage();break;case "health":page=healthPage();break;case "history":page=healthHistoryPage();break;case "profiles":page=doctorProfilesPage();break;case "reviews":page=reviewsPage();break;case "news":page=knowledgePage("Sağlık Gündemi","Dünya Sağlık Örgütü, Sağlık Bakanlığı ve güvenilir kuruluşların duyurularını takip edin.","news");break;case "medicines":page=knowledgePage("İlaç Rehberi","Etken madde, kullanım amacı ve güvenlik bilgileri. İlaç başlama veya doz önerisi vermez.","medicine");break;case "dermo":page=knowledgePage("Dermokozmetik Rehberi","Cilt bakım içerikleri, ürün kategorileri ve güvenli kullanım bilgilendirmeleri.","dermo");break;case "supplements":page=knowledgePage("Vitamin ve Takviye Rehberi","Vitamin ve mineraller hakkında NIH ODS kaynaklı genel bilgiler; kişisel takviye önerisi değildir.","supplement");break;case "library":page=knowledgeLibraryPage();break;case "calendar":page=patientCalendarPage();break;case "faq":page=faqPage();break;case "audit":page=auditPage();break;case "assistant":page=smartAssistantPage();break;case "wellness":page=wellnessPage();break;case "management":page=managementPage();break;case "about":page=aboutPage();break;case "contact":page=contactPage();break;case "settings":page=settingsPage();break;default:page=dashboardPage();key="dashboard";}
        pageTitle.setText(titleFor(key));
        applyThemeTree(page);
        JScrollPane pageScroll=new JScrollPane(page);
        pageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.getViewport().setBackground(bg());
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        page.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        contentHost.add(pageScroll,BorderLayout.CENTER);contentHost.revalidate();contentHost.repaint();SwingUtilities.invokeLater(()->pageScroll.getViewport().setViewPosition(new Point(0,0)));}

    /** Her sayfa oluşturulduktan sonra bütün Swing alt bileşenlerini aktif temaya bağlar. */
    private void applyThemeTree(Component component){
        if(component instanceof JComboBox<?> combo) styleCombo(combo);
        if(component instanceof JPopupMenu popup){popup.setBackground(Tema.yuzey());popup.setForeground(Tema.metin());popup.setBorder(new LineBorder(Tema.kenarlik(),1,true));}
        if(component instanceof JMenuItem item){item.setOpaque(true);item.setBackground(Tema.yuzey());item.setForeground(Tema.metin());}
        if(component instanceof JRadioButton radio){radio.setForeground(Tema.metin());radio.setBackground(Tema.arkaPlan());radio.setOpaque(false);radio.setFocusPainted(false);}
        if(component instanceof JCheckBox check){check.setForeground(Tema.metin());check.setBackground(Tema.arkaPlan());check.setOpaque(false);check.setFocusPainted(false);}
        if(component instanceof JButton button && !(button instanceof ModernButon) && !(button instanceof SidebarActionButton) && !(button instanceof ThemeActionButton)){
            button.setForeground(Tema.metin());button.setBackground(Tema.yuzey());button.setOpaque(true);button.setContentAreaFilled(true);button.setFocusPainted(false);
        }
        if(component instanceof JTextArea area && !area.isOpaque()){area.setForeground(Tema.metin());area.setCaretColor(Tema.turkuaz());}
        if(component instanceof JList<?> list){list.setBackground(Tema.yuzey());list.setForeground(Tema.metin());list.setSelectionBackground(Tema.turkuazSoluk());list.setSelectionForeground(Tema.metin());}
        if(component instanceof JScrollPane scroll){scroll.getViewport().setBackground(Tema.arkaPlan());scroll.setBackground(Tema.arkaPlan());scroll.getVerticalScrollBar().setBackground(Tema.arkaPlan());scroll.getHorizontalScrollBar().setBackground(Tema.arkaPlan());}
        if(component instanceof Container container){for(Component child:container.getComponents())applyThemeTree(child);}
    }

    private String titleFor(String key){return switch(key){case "dashboard"->"Klinik Operasyon Merkezi";case "patients"->"Hasta Yönetimi";case "doctors"->"Doktor Kadromuz";case "departments"->"Poliklinikler";case "appointments"->"Randevu Yönetimi";case "queue"->"Hasta Sıra & Çağrı";case "schedule"->"Doktor Çalışma Takvimi";case "examination"->"Muayene Kayıtları";case "labs"->"Laboratuvar";case "health"->"Hasta Sağlık Dosyası";case "history"->"Sağlık Geçmişim";case "profiles"->"Doktor Uzmanlık Profilleri";case "chief"->"Başhekimlik";case "reviews"->"Hasta Değerlendirmeleri";case "news"->"Sağlık Gündemi";case "medicines"->"İlaç Rehberi";case "dermo"->"Dermokozmetik Rehberi";case "supplements"->"Vitamin ve Takviyeler";case "library"->"Sağlık Kütüphanesi";case "calendar"->"Sağlık Takvimim";case "audit"->"Erişim ve Denetim";case "assistant"->"Akıllı Sağlık Asistanı";case "wellness"->"Sağlıklı Yaşam";case "management"->"Klinik Yönetimi";case "about"->"Hakkımızda";case "contact"->"İletişim";case "faq"->"Sıkça Sorulan Sorular";case "settings"->"Bağlantı Ayarları";default->"Genel Bakış";};}
    private JPanel pageBase(String title,String subtitle){
        JPanel p=new ResponsivePagePanel();p.setBackground(bg());int pad=availableContentWidth()<760?14:22;p.setBorder(new EmptyBorder(pad,pad,pad+5,pad+34));p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,Integer.MAX_VALUE));
        JLabel h=new JLabel(title);h.setFont(Tema.baslik());h.setForeground(fg());h.setHorizontalAlignment(SwingConstants.LEFT);h.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        JTextArea sub=new JTextArea(subtitle);sub.setFont(F);sub.setForeground(muted());sub.setBackground(bg());sub.setOpaque(false);sub.setEditable(false);sub.setFocusable(false);sub.setLineWrap(true);sub.setWrapStyleWord(true);sub.setBorder(null);sub.setMaximumSize(new Dimension(Math.max(260,availableContentWidth()-25),46));
        p.add(h);p.add(Box.createVerticalStrut(5));p.add(sub);p.add(Box.createVerticalStrut(17));return p;
    }
    private KartPanelTasarimi card(){KartPanelTasarimi p=new KartPanelTasarimi();p.setBackground(surface());return p;}
    private JLabel label(String t,int size,boolean bold){JLabel l=new JLabel(t);l.setForeground(fg());l.setFont(new Font("Segoe UI",bold?Font.BOLD:Font.PLAIN,Math.max(11,size)));return l;}
    private JButton primary(String t){ModernButon b=new ModernButon(t,accent(),Tema.primaryHover());b.setForeground(Tema.koyuMu()?new Color(25,39,43):Color.WHITE);return b;}
    private JButton secondary(String t){return new ThemeActionButton(t);}
    /** Look-and-Feel bağımsız ikincil buton: her iki temada da metin ve yüzey kontrastını kendisi çizer. */
    private final class ThemeActionButton extends JButton {
        private boolean hovered;
        ThemeActionButton(String text){
            super(text);setFont(Tema.medium());setForeground(Tema.metin());setBackground(Tema.yuzey());
            setOpaque(false);setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);
            setBorder(new EmptyBorder(7,11,7,11));setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){hovered=true;repaint();}public void mouseExited(MouseEvent e){hovered=false;repaint();}});
        }
        @Override protected void paintComponent(Graphics graphics){
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color fill=hovered?Tema.yuzey2():Tema.yuzey();
            g.setColor(fill);g.fillRoundRect(1,1,getWidth()-3,getHeight()-2,9,9);
            g.setColor(Tema.kenarlik());g.drawRoundRect(1,1,getWidth()-3,getHeight()-2,9,9);
            g.dispose();super.paintComponent(graphics);
        }
    }
    private JTextField field(int cols){return new MetinKutusuTasarimi(cols);}
    private JTextArea area(int rows){JTextArea a=new JTextArea(rows,22);a.setFont(F);a.setForeground(fg());a.setBackground(soft());a.setCaretColor(accent());a.setLineWrap(true);a.setWrapStyleWord(true);a.setBorder(new EmptyBorder(9,10,9,10));return a;}
    private JPanel formField(String caption,JComponent component){JPanel p=new JPanel(new BorderLayout(0,5));p.setOpaque(false);JLabel l=label(caption,11,true);l.setForeground(muted());p.add(l,BorderLayout.NORTH);p.add(component,BorderLayout.CENTER);return p;}
    private void styleCombo(JComboBox<?> combo){
        combo.setFont(F); combo.setForeground(fg()); combo.setBackground(surface());
        combo.setBorder(new LineBorder(Tema.kenarlik(),1,true)); combo.setFocusable(false);
        combo.setOpaque(true); combo.setMaximumRowCount(12);
        combo.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                JLabel cell=(JLabel)super.getListCellRendererComponent(list,value,index,selected,focus);
                cell.setOpaque(true); cell.setFont(F);
                cell.setBackground(selected?Tema.turkuazSoluk():Tema.yuzey());
                cell.setForeground(Tema.metin());
                cell.setBorder(new EmptyBorder(6,9,6,9));
                return cell;
            }
        });
    }
    private DefaultTableModel tableModel(String... cols){return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};}
    private TabloTasarimi table(DefaultTableModel m){return new TabloTasarimi(m);}
    private void setRows(DefaultTableModel m,List<Map<String,Object>> rows,String...keys){m.setRowCount(0);for(Map<String,Object> r:rows){Object[] data=new Object[keys.length];for(int i=0;i<keys.length;i++){Object v=r.get(keys[i]);data[i]=v==null?"":v;}m.addRow(data);}}
    private List<Map<String,Object>> getRows(String type,String query){try{if(db!=null&&!preview){return switch(type){case "patients"->session.isDoctor()?(session.doctorId()==null?List.of():db.patientsForDoctor(session.doctorId(),query)):db.patients(query);case "doctors"->db.doctors(query);case "departments"->db.departments();case "appointments"->session.isPatient()?(session.patientId()==null?List.of():db.patientAppointments(session.patientId(),"Tümü")):session.isDoctor()?(session.doctorId()==null?List.of():db.doctorAppointments(session.doctorId(),"Tümü")):db.appointments(null,"Tümü");case "labs"->session.isPatient()?(session.patientId()==null?List.of():db.patientLabs(session.patientId())):session.isDoctor()?(session.doctorId()==null?List.of():db.doctorLabs(session.doctorId())):db.labs();default->List.of();};}}catch(Exception ex){status("Veri okunamadı: "+ex.getMessage());}return previewRows(type);}
    private List<Map<String,Object>> previewRows(String type){List<Map<String,Object>> l=new ArrayList<>();if(type.equals("patients")){String[][] a={{"1","Ayşe Yılmaz","***********","05** *** ** **","A Rh+","Standart","168","62","Yok","-"},{"2","Mehmet Demir","***********","05** *** ** **","0 Rh+","Standart","175","81","Penisilin","Hipertansiyon"},{"3","Ece Kaya","***********","05** *** ** **","B Rh+","Standart","120","28","Yok","-"}};for(String[] x:a)l.add(map("id",x[0],"ad_soyad",x[1],"tc_no",x[2],"telefon",x[3],"kan_grubu",x[4],"acil_durum",x[5],"boy_cm",x[6],"kilo_kg",x[7],"alerji_durumu",x[8],"kronik_not",x[9]));}
        if(type.equals("appointments")){
            l.add(map("id",1,"randevu_tarihi",LocalDate.now(),"randevu_saati","09:00","hasta","Ayşe Yılmaz","doktor","Uzm. Dr. Elif Kaya","poliklinik","Dahiliye","durum","bekliyor","notlar","Genel kontrol"));
            l.add(map("id",2,"randevu_tarihi",LocalDate.now(),"randevu_saati","09:30","hasta","Mehmet Demir","doktor","Doç. Dr. Kerem Demir","poliklinik","Kardiyoloji","durum","muayenede","notlar","Kontrol muayenesi"));
            l.add(map("id",3,"randevu_tarihi",LocalDate.now(),"randevu_saati","10:00","hasta","Zeynep Arslan","doktor","Prof. Dr. Aylin Demir","poliklinik","Dermatoloji","durum","tamamlandi","notlar","Cilt değerlendirmesi"));
            l.add(map("id",4,"randevu_tarihi",LocalDate.now(),"randevu_saati","10:30","hasta","Can Yıldız","doktor","Uzm. Dr. Selin Aras","poliklinik","Göz Hastalıkları","durum","bekliyor","notlar","Göz kontrolü"));
            l.add(map("id",5,"randevu_tarihi",LocalDate.now(),"randevu_saati","11:00","hasta","Elif Koç","doktor","Doç. Dr. Barış Aydın","poliklinik","Nöroloji","durum","iptal","notlar","Hasta talebiyle iptal"));
            l.add(map("id",6,"randevu_tarihi",LocalDate.now(),"randevu_saati","11:30","hasta","Mert Akın","doktor","Uzm. Dr. Derya Şahin","poliklinik","Dahiliye","durum","tamamlandi","notlar","Takip kontrolü"));
        }
        if(type.equals("doctors")){int i=1;String[] universities={"Kuzeykent Sağlık Üniversitesi","Marmara Bilim Üniversitesi","Anadolu Yaşam Üniversitesi","İstanbul Bilim ve Sağlık Üniversitesi"};String[] centers={"Kent Araştırma ve Eğitim Merkezi","Mavişehir Tıp Eğitim Enstitüsü","Anadolu Klinik Bilimler Merkezi","Vita Akademi Eğitim Hastanesi"};for(DoktorKatalogu.DoktorSeed d:DoktorKatalogu.all()){int n=i++;l.add(map("id",n,"ad_soyad",d.ad(),"unvan",d.unvan(),"poliklinik",d.poliklinik(),"biyografi",d.poliklinik()+" alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.","universite",universities[(n-1)%universities.length],"mezuniyet_yili",2003+(n%12),"uzmanlik_kurumu",centers[(n-1)%centers.length],"uzmanlik_yili",2008+(n%8),"onceki_gorevler",centers[n%centers.length]+" · Uzman hekim · "+(2012+(n%7))+"–"+(2016+(n%7)),"vita_core_baslangic",(2019+(n%7))+"-01-15","calisma_saatleri","Pzt–Cum 09:00–17:00"));}}
        if(type.equals("departments")){int i=1;for(String d:DEPT_NAMES)l.add(map("id",i++,"ad",d,"konum","Klinik ana bina","gunluk_kapasite",24,"doktor_sayisi",3));}
        if(type.equals("labs")){l.add(map("id",1,"hasta","Ayşe Yılmaz","tahlil_adi","Tam Kan Sayımı","sonuc_degeri","13.8 g/dL","referans_araligi","12.0–16.0 g/dL","birim","g/dL","durum","Normal","tarih",LocalDate.now()));l.add(map("id",2,"hasta","Mehmet Demir","tahlil_adi","Açlık Kan Şekeri","sonuc_degeri","118 mg/dL","referans_araligi","70–100 mg/dL","birim","mg/dL","durum","Yüksek","tarih",LocalDate.now()));}
        return l;}
    private Map<String,Object> map(Object...kv){Map<String,Object> m=new LinkedHashMap<>();for(int i=0;i<kv.length;i+=2)m.put(String.valueOf(kv[i]),kv[i+1]);return m;}
    private int intVal(Map<String,Object> m,String k){Object v=m.get(k);return v instanceof Number n?n.intValue():0;}
    private String str(Map<String,Object> m,String k){Object v=m.get(k);return v==null?"":String.valueOf(v);}
    private ImageIcon doctorPhoto(Map<String,Object> row,int w,int h){String name=str(row,"ad_soyad");Optional<DoktorKatalogu.DoktorSeed> seed=DoktorKatalogu.byName(name);if(seed.isPresent())return loadImage("assets/doctors/doctor-"+seed.get().fotoNo()+".jpg",w,h);String path=str(row,"fotograf_yolu");if(!path.isBlank())return loadImage(path,w,h);return initialsImage(name,w,h);}
    private ImageIcon initialsImage(String name,int w,int h){java.awt.image.BufferedImage im=new java.awt.image.BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();g.setColor(Tema.turkuazSoluk());g.fillRoundRect(0,0,w,h,18,18);g.setColor(accent());g.setFont(new Font("Segoe UI",Font.BOLD,Math.max(18,w/5)));String s=initials(name);FontMetrics fm=g.getFontMetrics();g.drawString(s,(w-fm.stringWidth(s))/2,(h+fm.getAscent())/2-4);g.dispose();return new ImageIcon(im);}
    private ImageIcon loadImage(String path,int w,int h){return AssetImages.load(path,w,h,"VK");}
    private String initials(String s){if(s==null||s.isBlank())return "VK";String[] a=s.trim().split("\\s+");return (a[0].substring(0,1)+(a.length>1?a[a.length-1].substring(0,1):"")).toUpperCase(new Locale("tr","TR"));}
    private String roleText(String r){return switch(r.toLowerCase(Locale.ROOT)){case "admin"->"Yönetici";case "doktor"->"Doktor";case "danisma"->"Danışma";case "hasta"->"Hasta";default->r;};}
    private void error(String title,Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),title,JOptionPane.ERROR_MESSAGE);}
    private void openExternal(String url){try{if(!Desktop.isDesktopSupported())throw new IllegalStateException("Bu bilgisayarda varsayılan tarayıcı açılamıyor.");Desktop.getDesktop().browse(java.net.URI.create(url));}catch(Exception ex){JOptionPane.showMessageDialog(this,"Kaynak açılamadı: "+ex.getMessage(),"Bağlantı",JOptionPane.WARNING_MESSAGE);}}

    /** Ana ekran: web vitrini yerine gerçek Swing masaüstü operasyon konsolu. */
    private JPanel dashboardPage(){
        JPanel p=pageBase("Klinik Operasyon Merkezi",preview?"VitaCore Klinik masaüstü otomasyonuna hoş geldiniz. Sağlık bilgi merkezi, klinik hizmetleri ve günlük operasyonlar tek ekranda.":"Klinik hizmetleri, sağlık bilgi merkezi ve günlük operasyonları tek masaüstü panelinden takip edin.");
        p.add(Box.createVerticalStrut(2));

        // Large clinic photograph: hospital/department imagery is preferred over doctor portraits.
        JPanel identity=new JPanel(new BorderLayout(18,0));identity.setBackground(Tema.accentSurface(Tema.turkuaz()));
        identity.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik()),new EmptyBorder(10,10,10,14)));
        JLabel hospitalPhoto=new JLabel(loadImage("assets/brand/vitacore-clinic-exterior.png",390,190));
        hospitalPhoto.setPreferredSize(new Dimension(390,190));hospitalPhoto.setBorder(new LineBorder(Tema.kenarlik(),1,true));
        identity.add(hospitalPhoto,BorderLayout.WEST);
        JPanel identityText=new JPanel();identityText.setOpaque(false);identityText.setLayout(new BoxLayout(identityText,BoxLayout.Y_AXIS));
        JLabel clinicName=label("VitaCore Klinik",24,true);clinicName.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel clinicSub=label("KLİNİK OTOMASYON SİSTEMİ  ·  SAĞLIK VE YAŞAM MERKEZİ",10,true);clinicSub.setForeground(Tema.turkuaz());clinicSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea clinicDesc=new JTextArea("Modern klinik hizmetleri, koruyucu sağlık bilgileri ve hasta odaklı dijital süreçler.");clinicDesc.setEditable(false);clinicDesc.setFocusable(false);clinicDesc.setLineWrap(true);clinicDesc.setWrapStyleWord(true);clinicDesc.setOpaque(false);clinicDesc.setForeground(muted());clinicDesc.setFont(new Font("Segoe UI",Font.PLAIN,12));clinicDesc.setBorder(null);clinicDesc.setRows(2);clinicDesc.setMaximumSize(new Dimension(520,52));clinicDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        identityText.add(Box.createVerticalGlue());identityText.add(clinicName);identityText.add(Box.createVerticalStrut(4));identityText.add(clinicSub);identityText.add(Box.createVerticalStrut(10));identityText.add(clinicDesc);identityText.add(Box.createVerticalStrut(12));
        JPanel commands=new JPanel(new FlowLayout(FlowLayout.LEFT,7,0));commands.setOpaque(false);
        JButton appt=primary("Randevu Planla");appt.addActionListener(e->showPage("appointments"));
        JButton departments=secondary("Poliklinikleri Gör");departments.addActionListener(e->showPage("departments"));
        JButton wellness=secondary("Sağlıklı Yaşam");wellness.addActionListener(e->showPage("wellness"));
        commands.add(appt);commands.add(departments);commands.add(wellness);identityText.add(commands);identityText.add(Box.createVerticalGlue());identity.add(identityText,BorderLayout.CENTER);
        p.add(identity);p.add(Box.createVerticalStrut(13));

        Map<String,Integer> stats=new LinkedHashMap<>();
        if(db!=null&&!preview){try{if(session.isPatient())stats=session.patientId()==null?Map.of():db.dashboardStatsForPatient(session.patientId());else if(session.isDoctor())stats=session.doctorId()==null?Map.of():db.dashboardStatsForDoctor(session.doctorId());else stats=db.dashboardStats();}catch(Exception e){status("İstatistikler yüklenemedi: "+e.getMessage());}}
        else{stats.put("patients",session.isPatient()?1:session.isDoctor()?18:1284);stats.put("today",session.isPatient()?1:session.isDoctor()?6:42);stats.put("waiting",session.isPatient()?1:session.isDoctor()?3:8);stats.put("completed",session.isPatient()?2:session.isDoctor()?3:27);stats.put("doctors",30);stats.put("departments",10);}
        JPanel metrics=new JPanel(new GridLayout(0,adaptiveColumns(155,6),8,8));metrics.setOpaque(false);
        if(preview){metrics.add(kpi("TOPLAM HASTA","1.284","Kayıtlı hasta",Tema.mavi(),"HS"));metrics.add(kpi("GÜNLÜK RANDEVU","42","Günlük plan",Tema.mercan(),"RN"));metrics.add(kpi("UZMAN HEKİM","30","Klinik kadrosu",Tema.turkuaz(),"DR"));metrics.add(kpi("POLİKLİNİK","10","Hizmet alanı",Tema.mor(),"PL"));metrics.add(kpi("ALERJİ UYARISI","08","Alerji kaydı",Tema.danger(),"!"));metrics.add(kpi("LAB. İŞLEMİ","58","Laboratuvar",Tema.amber(),"LB"));}
        else{metrics.add(kpi(session.isPatient()?"SAĞLIK DOSYANIZ":session.isDoctor()?"HASTALARIM":"KAYITLI HASTA",String.valueOf(stats.getOrDefault("patients",0)),"Kayıt özeti",Tema.turkuaz(),"HS"));metrics.add(kpi("BUGÜNKÜ RANDEVU",String.valueOf(stats.getOrDefault("today",0)),"Günlük plan",Tema.mavi(),"RN"));metrics.add(kpi("BEKLEYEN",String.valueOf(stats.getOrDefault("waiting",0)),"İşlem bekliyor",Tema.mor(),"BK"));metrics.add(kpi("TAMAMLANAN",String.valueOf(stats.getOrDefault("completed",0)),"Bugünkü işlemler",Tema.mercan(),"✓"));metrics.add(kpi("UZMAN HEKİM",String.valueOf(getRows("doctors","").size()),"Klinik kadrosu",Tema.camgobegi(),"DR"));metrics.add(kpi("POLİKLİNİK",String.valueOf(getRows("departments","").size()),"Hizmet alanı",Tema.amber(),"PL"));}
        p.add(metrics);p.add(Box.createVerticalStrut(14));

        // Chief physician block is deliberately a clinic-management panel, not a large portrait tile.
        JPanel leadership=new JPanel(new BorderLayout(14,0));leadership.setBackground(surface());leadership.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik()),new EmptyBorder(12,14,12,14)));
        JPanel chiefMark=new JPanel(new GridBagLayout());chiefMark.setPreferredSize(new Dimension(64,64));chiefMark.setBackground(Tema.softLila());JLabel chiefInitials=label("BA",20,true);chiefInitials.setForeground(Tema.mor());chiefMark.add(chiefInitials);leadership.add(chiefMark,BorderLayout.WEST);
        JPanel chiefCopy=new JPanel();chiefCopy.setOpaque(false);chiefCopy.setLayout(new BoxLayout(chiefCopy,BoxLayout.Y_AXIS));
        JLabel chiefLabel=label("BAŞHEKİMLİK",10,true);chiefLabel.setForeground(Tema.mor());
        JLabel chiefName=label("Prof. Dr. Aylin Demir",16,true);
        JLabel chiefInfo=label("Kardiyoloji · Klinik yönetimi ve hasta güvenliği koordinasyonu",11,false);chiefInfo.setForeground(muted());
        chiefCopy.add(chiefLabel);chiefCopy.add(Box.createVerticalStrut(3));chiefCopy.add(chiefName);chiefCopy.add(Box.createVerticalStrut(3));chiefCopy.add(chiefInfo);leadership.add(chiefCopy,BorderLayout.CENTER);
        JButton chiefOpen=secondary("Başhekimliği Gör  →");chiefOpen.addActionListener(e->showPage("chief"));leadership.add(chiefOpen,BorderLayout.EAST);
        p.add(leadership);p.add(Box.createVerticalStrut(15));

        // Compact previews for the knowledge modules: each opens its full Swing panel with the Gör button.
        JPanel sectionHeading=new JPanel(new BorderLayout());sectionHeading.setOpaque(false);sectionHeading.add(label("SAĞLIK BİLGİ MERKEZİ",16,true),BorderLayout.WEST);
        JLabel sectionHint=label("Güncel başlıklar ve rehberlere hızlı erişim",10,false);sectionHint.setForeground(muted());sectionHeading.add(sectionHint,BorderLayout.EAST);p.add(sectionHeading);p.add(Box.createVerticalStrut(8));
        JPanel knowledge=new JPanel(responsiveGrid(215,5,9,9));knowledge.setOpaque(false);
        knowledge.add(knowledgeMiniCard("WHO / Dünya Sağlık Gündemi","Küresel sağlık öncelikleri, koruyucu sağlık ve uluslararası kampanyalar.","assets/brand/vitacore-clinic-exterior.png","news",Tema.mavi(),"Gör"));
        knowledge.add(knowledgeMiniCard("İlaç Rehberi","Etken madde, resmî kullanma talimatı ve ilaç güvenliği. Kişisel doz önerisi vermez.","assets/brand/medicine-safety-feature.png","medicines",Tema.mercan(),"Gör"));
        knowledge.add(knowledgeMiniCard("Dermokozmetik","Cilt tipleri, içerik sözlüğü, temel rutin ve güneşten korunma bilgileri.","assets/brand/dermo-editorial-hero.png","dermo",Tema.mor(),"Gör"));
        knowledge.add(knowledgeMiniCard("Vitamin & Takviyeler","D, B12, demir, magnezyum ve diğer mikro besinler için bilgi kartları.","assets/brand/vitamin-nutrition-feature.png","supplements",Tema.amber(),"Gör"));
        knowledge.add(knowledgeMiniCard("Sağlıklı Yaşam","Hareket, uyku, beslenme ve günlük yaşam hedefleri için etkileşimli panel.","assets/departments/consultation.jpg","wellness",Tema.yesil(),"Gör"));
        p.add(knowledge);p.add(Box.createVerticalStrut(13));

        JPanel calendarStrip=new JPanel(new BorderLayout(12,0));calendarStrip.setBackground(Tema.softMavi());calendarStrip.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik()),new EmptyBorder(10,13,10,13)));
        JPanel calendarCopy=new JPanel();calendarCopy.setOpaque(false);calendarCopy.setLayout(new BoxLayout(calendarCopy,BoxLayout.Y_AXIS));
        JLabel calendarTitle=label("SAĞLIK TAKVİMİ",11,true);calendarTitle.setForeground(Tema.mavi());
        JLabel calendarEvent=label("12 Aralık · Evrensel Sağlık Kapsayıcılığı Günü",14,true);
        JLabel calendarDesc=label("WHO küresel sağlık günleri takvimi · etkinlik ayrıntıları için takvimi açın",10,false);calendarDesc.setForeground(muted());
        calendarCopy.add(calendarTitle);calendarCopy.add(Box.createVerticalStrut(3));calendarCopy.add(calendarEvent);calendarCopy.add(Box.createVerticalStrut(3));calendarCopy.add(calendarDesc);calendarStrip.add(calendarCopy,BorderLayout.CENTER);
        JButton calendarButton=secondary("Takvimi Gör  →");calendarButton.addActionListener(e->showPage("calendar"));calendarStrip.add(calendarButton,BorderLayout.EAST);p.add(calendarStrip);p.add(Box.createVerticalStrut(14));

        // Existing operation and analytics workspace remains available below the expanded home overview.
        JTabbedPane workTabs=new JTabbedPane();workTabs.setFont(new Font("Segoe UI",Font.PLAIN,12));workTabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        JPanel operations=new JPanel(new BorderLayout(10,10));operations.setOpaque(false);operations.setBorder(new EmptyBorder(10,8,10,8));
        JPanel appointmentPanel=card();appointmentPanel.setLayout(new BorderLayout(0,8));
        JPanel appointmentHeader=new JPanel(new BorderLayout());appointmentHeader.setOpaque(false);appointmentHeader.add(label("Günün Randevu Akışı",14,true),BorderLayout.WEST);
        JButton allAppointments=secondary("Tüm Randevular  →");allAppointments.addActionListener(e->showPage("appointments"));appointmentHeader.add(allAppointments,BorderLayout.EAST);appointmentPanel.add(appointmentHeader,BorderLayout.NORTH);
        DefaultTableModel appointmentModel=tableModel("SAAT","HASTA","DOKTOR","POLİKLİNİK","DURUM");TabloTasarimi appointmentTable=table(appointmentModel);appointmentTable.setAutoCreateRowSorter(true);appointmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        List<Map<String,Object>> appointmentRows=getRows("appointments","");
        int shownAppointments=0;for(Map<String,Object> row:appointmentRows){String statusText=str(row,"durum");if(statusText.toLowerCase(Locale.ROOT).contains("iptal"))continue;if(shownAppointments++>=18)break;appointmentModel.addRow(new Object[]{str(row,"randevu_saati").isBlank()?str(row,"saat"):str(row,"randevu_saati"),maskedPatientName(str(row,"hasta")),str(row,"doktor"),str(row,"poliklinik"),statusText});}
        appointmentPanel.add(new JScrollPane(appointmentTable),BorderLayout.CENTER);
        JPanel right=new JPanel(new GridLayout(2,1,0,9));right.setOpaque(false);
        KartPanelTasarimi statusPanel=card();statusPanel.setLayout(new BorderLayout(0,7));statusPanel.add(label("İşlem Durumları",13,true),BorderLayout.NORTH);
        DefaultListModel<String> statusModel=new DefaultListModel<>();int waitingCount=0,inExam=0,completedCount=0,allCount=0;
        for(Map<String,Object> row:appointmentRows){String st=str(row,"durum").toLowerCase(Locale.ROOT);if(st.contains("iptal"))continue;allCount++;if(st.contains("bekle"))waitingCount++;else if(st.contains("muayene"))inExam++;else if(st.contains("tamam"))completedCount++;}
        statusModel.addElement("Beklemede: "+waitingCount);statusModel.addElement("Muayenede: "+inExam);statusModel.addElement("Tamamlandı: "+completedCount);statusModel.addElement("Toplam aktif: "+allCount);
        JList<String> statusList=new JList<>(statusModel);statusList.setFont(new Font("Segoe UI",Font.PLAIN,12));statusList.setBackground(surface());statusList.setForeground(fg());statusList.setSelectionBackground(Tema.turkuazSoluk());statusList.setSelectionForeground(fg());statusPanel.add(new JScrollPane(statusList),BorderLayout.CENTER);
        KartPanelTasarimi safety=card();safety.setLayout(new BoxLayout(safety,BoxLayout.Y_AXIS));safety.add(label("Hasta Güvenliği",13,true));safety.add(Box.createVerticalStrut(7));
        int allergyCount=0;for(Map<String,Object> row:getRows("patients","")){String al=str(row,"alerji_durumu");if(!al.isBlank()&&!al.equalsIgnoreCase("yok"))allergyCount++;}
        safety.add(dashboardBullet("Alerji kayıtları",allergyCount+" hasta kaydında alerji bilgisi mevcut",Tema.mercan()));safety.add(Box.createVerticalStrut(6));
         safety.add(dashboardBullet("İlaç alerjisi uyarısı","Reçete ve ilaç kaydı öncesinde hasta alerji alanı kontrol edilmelidir.",Tema.danger()));safety.add(Box.createVerticalStrut(6));
         safety.add(dashboardBullet("Acil reaksiyon","Nefes darlığı, boğaz şişmesi veya bayılmada acil yardım çağrılmalıdır.",Tema.amber()));safety.add(Box.createVerticalStrut(6));
        JButton healthButton=secondary("Hasta Sağlık Dosyası");healthButton.addActionListener(e->showPage("health"));safety.add(healthButton);right.add(statusPanel);right.add(safety);
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,appointmentPanel,right);split.setResizeWeight(.70);split.setBorder(null);split.setOpaque(false);split.setDividerSize(7);split.setPreferredSize(new Dimension(Math.max(620,availableContentWidth()),350));split.setMinimumSize(new Dimension(580,300));operations.add(split,BorderLayout.CENTER);
        workTabs.addTab("Günlük Operasyon",operations);
        JPanel analytics=new JPanel(new GridLayout(1,2,12,12));analytics.setOpaque(false);analytics.setBorder(new EmptyBorder(12,8,12,8));
        KartPanelTasarimi weekly=card();weekly.setLayout(new BorderLayout(0,7));weekly.add(label("Haftalık Hasta Yoğunluğu",14,true),BorderLayout.NORTH);JLabel weeklyNote=label("Haftalık yoğunluk görünümü",10,false);weeklyNote.setForeground(muted());weekly.add(weeklyNote,BorderLayout.SOUTH);weekly.add(new WeeklyChart(),BorderLayout.CENTER);
        KartPanelTasarimi deptBars=card();deptBars.setLayout(new BorderLayout(0,7));deptBars.add(label("Klinik Operasyon Dağılımı",14,true),BorderLayout.NORTH);
        int doctorCount=preview?30:getRows("doctors","").size();int departmentCount=preview?10:getRows("departments","").size();
        DashboardBars bars=new DashboardBars(new String[]{"Uzman hekim","Poliklinik","Randevu","Hasta kaydı"},new int[]{doctorCount,departmentCount,Math.max(1,stats.getOrDefault("today",0)),Math.max(1,stats.getOrDefault("patients",0))},new Color[]{Tema.mavi(),Tema.turkuaz(),Tema.mercan(),Tema.mor()});
        deptBars.add(bars,BorderLayout.CENTER);JLabel dataNote=label("Kayıt sayıları klinik verilerinden derlenir.",10,false);dataNote.setForeground(muted());deptBars.add(dataNote,BorderLayout.SOUTH);analytics.add(weekly);analytics.add(deptBars);workTabs.addTab("İstatistik ve Grafikler",analytics);
        JPanel info=new JPanel(new BorderLayout(12,12));info.setOpaque(false);info.setBorder(new EmptyBorder(12,8,12,8));
        JPanel infoLeft=card();infoLeft.setLayout(new BorderLayout(10,8));infoLeft.add(new JLabel(loadImage("assets/brand/dermo-editorial-hero.png",300,180)),BorderLayout.WEST);
        JPanel infoCopy=new JPanel();infoCopy.setOpaque(false);infoCopy.setLayout(new BoxLayout(infoCopy,BoxLayout.Y_AXIS));infoCopy.add(label("Sağlık Bilgi Merkezi",16,true));infoCopy.add(Box.createVerticalStrut(6));infoCopy.add(label("WHO, sağlık duyuruları, ilaç bilgileri ve dermokozmetik rehberi.",11,false));infoCopy.add(Box.createVerticalStrut(10));
        JButton who=secondary("WHO / Sağlık Gündemi");who.addActionListener(e->showPage("news"));JButton dermo=secondary("Dermokozmetik Merkezi");dermo.addActionListener(e->showPage("dermo"));JButton meds=secondary("İlaç Rehberi");meds.addActionListener(e->showPage("medicines"));JButton supplements=secondary("Vitamin & Takviyeler");supplements.addActionListener(e->showPage("supplements"));JButton healthy=secondary("Sağlıklı Yaşam");healthy.addActionListener(e->showPage("wellness"));
        for(JButton b:List.of(who,dermo,meds,supplements,healthy)){infoCopy.add(b);infoCopy.add(Box.createVerticalStrut(4));}infoLeft.add(infoCopy,BorderLayout.CENTER);
        JPanel infoRight=card();infoRight.setLayout(new BoxLayout(infoRight,BoxLayout.Y_AXIS));infoRight.add(label("Klinik Modülleri",14,true));infoRight.add(Box.createVerticalStrut(8));
        String[][] links={{"Hasta Sağlık Dosyası","health"},{"Laboratuvar Sonuçları","labs"},{"Doktor Uzmanlık Profilleri","profiles"},{"Hasta Değerlendirmeleri","reviews"},{"Sağlık Takvimim","calendar"},{"Akıllı Sağlık Asistanı","assistant"}};
        for(String[] link:links){JButton b=secondary(link[0]);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.addActionListener(e->showPage(link[1]));infoRight.add(b);infoRight.add(Box.createVerticalStrut(5));}
        info.add(infoLeft,BorderLayout.CENTER);info.add(infoRight,BorderLayout.EAST);workTabs.addTab("Klinik Bilgi ve Modüller",info);
        p.add(workTabs);p.add(Box.createVerticalStrut(10));
        JLabel footer=label("VitaCore Klinik · Masaüstü klinik otomasyonu",10,false);footer.setForeground(muted());p.add(footer);return p;
    }

    private JPanel knowledgeMiniCard(String title,String description,String imagePath,String page,Color tint,String buttonText){
        KartPanelTasarimi c=card();c.setLayout(new BorderLayout(9,7));c.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(8,8,8,8)));
        JLabel photo=new JLabel(loadImage(imagePath,190,76));photo.setPreferredSize(new Dimension(190,76));photo.setBorder(new LineBorder(Tema.kenarlik(),1,true));c.add(photo,BorderLayout.NORTH);
        JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));JLabel h=label(title,12,true);h.setForeground(tint);JTextArea d=new JTextArea(description);d.setFont(new Font("Segoe UI",Font.PLAIN,10));d.setForeground(muted());d.setOpaque(false);d.setEditable(false);d.setFocusable(false);d.setLineWrap(true);d.setWrapStyleWord(true);d.setBorder(null);d.setRows(3);d.setAlignmentX(Component.LEFT_ALIGNMENT);copy.add(h);copy.add(Box.createVerticalStrut(4));copy.add(d);c.add(copy,BorderLayout.CENTER);
        JButton open=secondary(buttonText+"  →");open.setAlignmentX(Component.LEFT_ALIGNMENT);open.addActionListener(e->showPage(page));c.add(open,BorderLayout.SOUTH);return c;
    }

    /** Fotoğraflı modül kısayolu: görsel, başlık ve eylem tamamen Java Swing bileşenlerinden oluşur. */
    private JPanel photoModuleCard(String title,String description,String imagePath,String page,Color tint){
        KartPanelTasarimi card=card();card.setLayout(new BorderLayout(0,7));card.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(8,8,8,8)));
        JLabel photo=new JLabel(loadImage(imagePath,220,86));photo.setPreferredSize(new Dimension(220,86));photo.setHorizontalAlignment(SwingConstants.CENTER);photo.setBorder(new LineBorder(Tema.kenarlik(),1,true));card.add(photo,BorderLayout.NORTH);
        JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));
        JLabel h=label(title,13,true);h.setForeground(tint);h.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel d=label(description,10,false);d.setForeground(muted());d.setAlignmentX(Component.LEFT_ALIGNMENT);
        copy.add(h);copy.add(Box.createVerticalStrut(3));copy.add(d);card.add(copy,BorderLayout.CENTER);
        JButton open=secondary("Paneli Aç  →");open.setAlignmentX(Component.LEFT_ALIGNMENT);open.addActionListener(e->showPage(page));card.add(open,BorderLayout.SOUTH);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));card.addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){if(e.getClickCount()==1 && !(e.getSource() instanceof JButton))showPage(page);}});
        return card;
    }

    private JPanel websiteFooter(){
        JPanel footer=new JPanel(new BorderLayout(18,14));footer.setBackground(new Color(43,53,73));footer.setBorder(new EmptyBorder(22,22,16,22));
        JPanel columns=new JPanel(responsiveGrid(145,4,18,8));columns.setOpaque(false);
        columns.add(footerColumn("VITACORE KLİNİK","Sağlığınız her zaman önceliğimiz.",new String[][]{{"Hakkımızda","about"},{"Misyon ve değerler","about"},{"Doktor kadromuz","doctors"}}));
        columns.add(footerColumn("HİZMETLER","Uzmanlık alanlarımız",new String[][]{{"Poliklinikler","departments"},{"Randevu al","appointments"},{"Sağlık bilgi merkezi","news"}}));
        columns.add(footerColumn("HASTALARIMIZ","Dijital hizmetler",new String[][]{{"Hasta sağlık dosyası","health"},{"Tahlil sonuçları","labs"},{"Sıkça sorulan sorular","faq"}}));
        columns.add(footerColumn("İLETİŞİM","Bize ulaşın",new String[][]{{"İletişim bilgileri","contact"},{"İletişim formu","contact"},{"Geri bildirim","reviews"}}));
        footer.add(columns,BorderLayout.CENTER);
        JLabel legal=new JLabel("© 2026 VitaCore Klinik  ·  Gizlilik  ·  Kişisel Verilerin Korunması  ·  Kullanım Koşulları");legal.setForeground(new Color(215,220,231));legal.setFont(new Font("Segoe UI",Font.PLAIN,10));legal.setBorder(new MatteBorder(1,0,0,0,new Color(91,101,123)));footer.add(legal,BorderLayout.SOUTH);return footer;
    }
    private JPanel footerColumn(String heading,String intro,String[][] links){
        JPanel c=new JPanel();c.setOpaque(false);c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));
        JButton toggle=new JButton(heading+"  ▾");toggle.setHorizontalAlignment(SwingConstants.LEFT);toggle.setForeground(new Color(190,202,222));toggle.setFont(new Font("Segoe UI",Font.BOLD,12));toggle.setBorder(new EmptyBorder(4,0,5,0));toggle.setContentAreaFilled(false);toggle.setFocusPainted(false);toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));c.add(toggle);
        JLabel d=new JLabel(intro);d.setForeground(new Color(213,222,232));d.setFont(new Font("Segoe UI",Font.PLAIN,10));c.add(d);
        JPanel linkPanel=new JPanel();linkPanel.setOpaque(false);linkPanel.setLayout(new BoxLayout(linkPanel,BoxLayout.Y_AXIS));
        for(String[] link:links){JButton b=new JButton(link[0]+"  →");b.setHorizontalAlignment(SwingConstants.LEFT);b.setForeground(Color.WHITE);b.setBackground(new Color(43,53,73));b.setBorder(new EmptyBorder(4,0,4,0));b.setFont(new Font("Segoe UI",Font.PLAIN,11));b.setFocusPainted(false);b.setContentAreaFilled(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->showPage(link[1]));linkPanel.add(b);}
        linkPanel.setVisible(false);c.add(linkPanel);toggle.addActionListener(e->{boolean open=!linkPanel.isVisible();linkPanel.setVisible(open);toggle.setText(heading+(open?"  ▴":"  ▾"));c.revalidate();c.repaint();});return c;
    }
    private JPanel sourceFeature(String title,String detail,Color accent,Runnable action){
        JPanel row=new JPanel(new BorderLayout(10,4));row.setOpaque(true);row.setBackground(soft());row.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(9,10,9,10)));
        JPanel marker=new JPanel();marker.setBackground(accent);marker.setPreferredSize(new Dimension(5,38));row.add(marker,BorderLayout.WEST);
        JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));JLabel h=label(title,12,true);h.setAlignmentX(Component.LEFT_ALIGNMENT);JLabel d=label(detail,10,false);d.setForeground(muted());d.setAlignmentX(Component.LEFT_ALIGNMENT);copy.add(h);copy.add(Box.createVerticalStrut(3));copy.add(d);row.add(copy,BorderLayout.CENTER);
        JButton open=new JButton("→");open.setForeground(accent);open.setFont(new Font("Segoe UI",Font.BOLD,17));open.setBorderPainted(false);open.setContentAreaFilled(false);open.setFocusPainted(false);open.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));open.addActionListener(e->action.run());row.add(open,BorderLayout.EAST);row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));row.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){action.run();}});return row;
    }
    private JPanel dashboardBullet(String title,String detail,Color accent){
        JPanel row=new JPanel(new BorderLayout(10,2));row.setOpaque(false);
        JLabel mark=new JLabel("●");mark.setForeground(accent);mark.setFont(new Font("Segoe UI",Font.BOLD,15));row.add(mark,BorderLayout.WEST);
        JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));
        JLabel h=label(title,12,true);h.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel d=label(detail,10,false);d.setForeground(muted());d.setAlignmentX(Component.LEFT_ALIGNMENT);
        copy.add(h);copy.add(Box.createVerticalStrut(2));copy.add(d);row.add(copy,BorderLayout.CENTER);return row;
    }
    /** Swing/Graphics2D ile çizilen, yeniden boyutlanabilir çok renkli yatay istatistik grafiği. */
    private static final class DashboardBars extends JPanel {
        private final String[] labels; private final int[] values; private final Color[] colors;
        DashboardBars(String[] labels,int[] values,Color[] colors){
            this.labels=labels.clone();this.values=values.clone();this.colors=colors.clone();
            setOpaque(false);setPreferredSize(new Dimension(280,158));setMinimumSize(new Dimension(190,145));
            setToolTipText("Grafik değerleri üst başlıktaki veri kaynağı etiketiyle birlikte değerlendirilmelidir.");
        }
        @Override protected void paintComponent(Graphics graphics){
            super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int left=8, labelW=Math.min(102,Math.max(78,getWidth()/3)), right=35;
            int barX=left+labelW, barW=Math.max(28,getWidth()-barX-right), rowH=Math.max(25,(getHeight()-12)/Math.max(1,labels.length));
            int max=1;for(int v:values)max=Math.max(max,v);
            for(int i=0;i<labels.length;i++){
                int y=8+i*rowH;g.setFont(new Font("Segoe UI",Font.PLAIN,10));g.setColor(Tema.ikincil());
                String text=labels[i];FontMetrics fm=g.getFontMetrics();while(text.length()>3&&fm.stringWidth(text)>labelW-8){text=text.substring(0,text.length()-2)+"…";}
                g.drawString(text,left,y+14);
                int by=y+3,bh=12;g.setColor(Tema.yuzey2());g.fillRoundRect(barX,by,barW,bh,8,8);
                int fill=(int)(barW*Math.max(0,values[i])/(double)max);g.setColor(colors[i%colors.length]);g.fillRoundRect(barX,by,Math.max(3,fill),bh,8,8);
                g.setFont(new Font("Segoe UI",Font.BOLD,10));g.setColor(Tema.metin());g.drawString(String.valueOf(values[i]),barX+barW+7,y+14);
            }
            g.dispose();
        }
    }

    /** Sofistike, yüksek kontrastlı haftalık sütun grafiği. */
    private static final class WeeklyChart extends JPanel {
        private final int[] values={42,58,49,76,63,88,71};
        private final String[] days={"Pzt","Sal","Çar","Per","Cum","Cmt","Paz"};
        WeeklyChart(){
            setOpaque(false);
            setPreferredSize(new Dimension(390,166));
            setMinimumSize(new Dimension(250,145));
            setToolTipText("Haftalık hasta ve randevu yoğunluğu");
        }
        @Override protected void paintComponent(Graphics graphics){
            super.paintComponent(graphics);
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int left=34, right=12, top=19, bottom=getHeight()-31;
            int usableH=Math.max(55,bottom-top), plotW=Math.max(100,getWidth()-left-right);
            int max=100;
            // Y ekseni etiketleri ve ince yatay kılavuzlar
            g.setFont(new Font("Segoe UI",Font.PLAIN,9));
            for(int tick=0;tick<=100;tick+=25){
                int y=bottom-(usableH*tick/max);
                g.setColor(Tema.kenarlik());
                g.setStroke(new BasicStroke(tick==0?1.3f:0.8f));
                g.drawLine(left,y,left+plotW,y);
                g.setColor(Tema.ikincil());
                String label=String.valueOf(tick);
                g.drawString(label,Math.max(2,left-24),y+3);
            }
            int slot=plotW/values.length;
            int barW=Math.max(10,Math.min(29,(int)(slot*.48)));
            Color[] palette={Tema.mavi(),Tema.turkuaz(),Tema.camgobegi(),Tema.mor(),Tema.mercan(),Tema.amber(),Tema.yesil()};
            for(int i=0;i<values.length;i++){
                int x=left+i*slot+(slot-barW)/2;
                int h=Math.max(3,usableH*values[i]/max), y=bottom-h;
                Color c=palette[i];
                g.setColor(Tema.accentSurface(c));
                g.fillRoundRect(x,y,barW,h,10,10);
                g.setColor(c);
                g.fillRoundRect(x,y,barW,Math.min(8,h),9,9);
                g.setFont(new Font("Segoe UI",Font.BOLD,9));
                g.setColor(Tema.metin());
                String value=String.valueOf(values[i]);
                FontMetrics fm=g.getFontMetrics();
                g.drawString(value,x+(barW-fm.stringWidth(value))/2,Math.max(11,y-5));
                g.setFont(new Font("Segoe UI",Font.PLAIN,10));
                g.setColor(Tema.ikincil());
                fm=g.getFontMetrics();
                g.drawString(days[i],x+(barW-fm.stringWidth(days[i]))/2,bottom+18);
            }
            // Zirve gün vurgusu
            int peak=5, peakX=left+peak*slot+(slot-barW)/2;
            g.setColor(Tema.amber());
            g.fillOval(peakX+barW/2-2,Math.max(2,bottom-usableH*values[peak]/max-13),5,5);
            g.dispose();
        }
    }

    private JPanel infoPill(String number,String text,Color tint){JPanel p=new JPanel(new BorderLayout(4,3));p.setOpaque(true);p.setBackground(Tema.accentSurface(tint));p.setBorder(new EmptyBorder(7,8,7,8));JLabel n=label(number,12,true);n.setForeground(tint);JLabel t=label(text,9,true);t.setForeground(fg());p.add(n,BorderLayout.NORTH);p.add(t,BorderLayout.CENTER);return p;}

    private JPanel homeStoryCard(String title,String description,String imagePath,Color tint,String action,Runnable click){
        KartPanelTasarimi c=card();c.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(9,9,10,9)));c.setLayout(new BorderLayout(0,8));
        JLabel image=new JLabel(loadImage(imagePath,250,138));image.setPreferredSize(new Dimension(250,138));image.setHorizontalAlignment(SwingConstants.CENTER);c.add(image,BorderLayout.NORTH);
        JPanel body=new JPanel();body.setOpaque(false);body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));JLabel h=label(title,14,true);h.setAlignmentX(Component.LEFT_ALIGNMENT);JTextArea d=new JTextArea(description);d.setFont(new Font("Segoe UI",Font.PLAIN,10));d.setForeground(muted());d.setOpaque(false);d.setEditable(false);d.setFocusable(false);d.setLineWrap(true);d.setWrapStyleWord(true);d.setBorder(null);d.setMaximumSize(new Dimension(240,48));d.setAlignmentX(Component.LEFT_ALIGNMENT);body.add(h);body.add(Box.createVerticalStrut(5));body.add(d);body.add(Box.createVerticalStrut(8));JButton b=secondary(action+"  →");b.setForeground(tint);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.addActionListener(e->click.run());body.add(b);c.add(body,BorderLayout.CENTER);return c;
    }

    private JButton heroOutline(String text){JButton b=new JButton(text);b.setFont(new Font("Segoe UI",Font.BOLD,12));b.setForeground(Color.WHITE);b.setBackground(Tema.heroStart());b.setBorder(new LineBorder(Tema.heroAccent(),1,true));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}

    private JPanel kpi(String title,String value,String desc,Color accent,String icon){
        KartPanelTasarimi c=card();c.setBorder(new CompoundBorder(new MatteBorder(3,0,0,0,accent),new EmptyBorder(13,15,13,15)));
        c.setLayout(new BorderLayout(0,5));JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        JLabel a=label(title,9,true);a.setForeground(muted());JLabel i=label(icon,20,true);i.setForeground(accent);top.add(a,BorderLayout.WEST);top.add(i,BorderLayout.EAST);
        JLabel v=label(value,27,true);JLabel d=label(desc,10,false);d.setForeground(muted());c.add(top,BorderLayout.NORTH);c.add(v,BorderLayout.CENTER);c.add(d,BorderLayout.SOUTH);return c;
    }
    private JPanel actionTile(String icon,String title,String sub,Runnable r){
        KartPanelTasarimi c=card();c.setBorder(new EmptyBorder(13,13,13,13));c.setLayout(new BorderLayout(0,5));
        String code=switch(icon){case "▦"->"RN";case "♡"->"HS";case "⚗"->"LB";case "✦"->"SY";case "✚"->"MY";case "＋"->"+";default->"VK";};
        JLabel i=label(code,16,true);i.setForeground(accent());c.add(i,BorderLayout.NORTH);c.add(label(title,13,true),BorderLayout.CENTER);JLabel s=label(sub,10,false);s.setForeground(muted());c.add(s,BorderLayout.SOUTH);c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));c.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){r.run();}});return c;
    }

    private JPanel patientsPage(){JPanel p=pageBase("Hasta Yönetimi","Hasta kayıtlarını arayın, düzenleyin ve temel sağlık bilgilerini yönetin.");JPanel tools=new JPanel(new BorderLayout(9,0));tools.setOpaque(false);JTextField search=field(25);search.setToolTipText("Ad, soyad, T.C. veya telefon");JCheckBox allergyOnly=new JCheckBox("Alerjisi olanlar");allergyOnly.setOpaque(false);allergyOnly.setForeground(fg());allergyOnly.setFont(new Font("Segoe UI",Font.BOLD,11));JButton add=primary("＋ Yeni Hasta");add.setVisible(!preview&&!session.isDoctor());JPanel searchArea=new JPanel(new BorderLayout(10,0));searchArea.setOpaque(false);searchArea.add(search,BorderLayout.CENTER);searchArea.add(allergyOnly,BorderLayout.EAST);tools.add(searchArea,BorderLayout.CENTER);if(!session.isDoctor())tools.add(add,BorderLayout.EAST);p.add(tools);p.add(Box.createVerticalStrut(12));DefaultTableModel m=tableModel("ID","HASTA","T.C. KİMLİK NO","TELEFON","KAN GRUBU","ÖNCELİK","BOY","KİLO","ALERJİ","KRONİK DURUM");TabloTasarimi t=table(m);t.getColumnModel().getColumn(8).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer(){@Override public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int column){Component c=super.getTableCellRendererComponent(table,value,selected,focus,row,column);String allergy=value==null?"":value.toString().trim();boolean has=!allergy.isBlank()&&!allergy.equalsIgnoreCase("yok")&&!allergy.equals("-");if(!selected&&has){c.setBackground(Tema.softMercan());c.setForeground(Tema.mercan());setFont(getFont().deriveFont(Font.BOLD));setToolTipText("DİKKAT: Hasta alerji kaydı mevcut – işlem öncesi kontrol edin.");}else{if(!selected){c.setBackground(table.getBackground());c.setForeground(table.getForeground());}setFont(table.getFont());setToolTipText(null);}return c;}});JScrollPane sc=new JScrollPane(t);sc.setPreferredSize(new Dimension(950,430));p.add(sc);Runnable reload=()->{List<Map<String,Object>> r=new ArrayList<>(getRows("patients",search.getText()));if(allergyOnly.isSelected())r.removeIf(row->{String a=str(row,"alerji_durumu");return a.isBlank()||a.equalsIgnoreCase("yok")||a.equals("-");});setRows(m,r,"id","ad_soyad","tc_no","telefon","kan_grubu","acil_durum","boy_cm","kilo_kg","alerji_durumu","kronik_not");};allergyOnly.addActionListener(e->reload.run());search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){reload.run();}public void removeUpdate(DocumentEvent e){reload.run();}public void changedUpdate(DocumentEvent e){reload.run();}});if(!session.isDoctor())add.addActionListener(e->openPatientDialog(reload));JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setOpaque(false);JButton edit=secondary("Seçili Kaydı Düzenle");edit.addActionListener(e->{int row=t.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Önce bir hasta seçin.");return;}int id=Integer.parseInt(String.valueOf(m.getValueAt(t.convertRowIndexToModel(row),0)));try{if(preview){JOptionPane.showMessageDialog(this,"Önizleme modunda düzenleme kapalıdır. Gerçek MySQL bağlantısıyla giriş yapın.");return;}Map<String,Object> record=db==null?null:db.queryOne("SELECT * FROM hastalar WHERE id=?",id);openPatientDialogWithRecord(record,reload);}catch(Exception ex){error("Hasta yüklenemedi",ex);}});edit.setVisible(!session.isDoctor());actions.add(edit);JButton visits=secondary("Geçmiş Başvuruları Gör");visits.addActionListener(e->{int row=t.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Önce bir hasta seçin.");return;}int id=Integer.parseInt(String.valueOf(m.getValueAt(t.convertRowIndexToModel(row),0)));showPatientVisits(id);});actions.add(visits);p.add(actions);reload.run();return p;}
    private void openPatientDialog(Runnable after){if(preview){JOptionPane.showMessageDialog(this,"Önizleme modunda kayıt işlemleri devre dışıdır.");return;}openPatientDialogWithRecord(null,after);}
    private void openPatientDialogWithRecord(Map<String,Object> record,Runnable after){JTextField tc=field(18),ad=field(18),soyad=field(18),birth=field(18),phone=field(18),height=field(18),weight=field(18),allergy=field(18),chronic=field(18);JComboBox<String> gender=new JComboBox<>(new String[]{"K","E"}),blood=new JComboBox<>(new String[]{"A Rh+","A Rh-","B Rh+","B Rh-","AB Rh+","AB Rh-","0 Rh+","0 Rh-"}),priority=new JComboBox<>(new String[]{"Standart","Öncelikli","Acil"});
        if(record!=null){tc.setText(str(record,"tc_no"));ad.setText(str(record,"ad"));soyad.setText(str(record,"soyad"));birth.setText(str(record,"dogum_tarihi"));phone.setText(str(record,"telefon"));height.setText(str(record,"boy_cm"));weight.setText(str(record,"kilo_kg"));allergy.setText(str(record,"alerji_durumu"));chronic.setText(str(record,"kronik_not"));gender.setSelectedItem(str(record,"cinsiyet"));blood.setSelectedItem(str(record,"kan_grubu"));priority.setSelectedItem(str(record,"acil_durum"));}
        JPanel form=new JPanel(new GridLayout(0,2,12,9));form.setPreferredSize(new Dimension(550,400));form.add(formField("T.C. Kimlik No",tc));form.add(formField("Telefon",phone));form.add(formField("Ad",ad));form.add(formField("Soyad",soyad));form.add(formField("Doğum Tarihi (YYYY-AA-GG)",birth));form.add(formField("Cinsiyet",gender));form.add(formField("Kan Grubu",blood));form.add(formField("Acil Durum",priority));form.add(formField("Boy (cm)",height));form.add(formField("Kilo (kg)",weight));form.add(formField("Alerjiler",allergy));form.add(formField("Kronik Durum",chronic));int res=JOptionPane.showConfirmDialog(this,new JScrollPane(form),record==null?"Yeni Hasta Kaydı":"Hasta Kaydını Düzenle",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);if(res!=JOptionPane.OK_OPTION)return;
        try{if(db==null||preview){JOptionPane.showMessageDialog(this,"Önizleme modunda kayıt yapılamaz.");return;}if(tc.getText().trim().length()!=11||ad.getText().isBlank()||soyad.getText().isBlank()||birth.getText().isBlank()||phone.getText().isBlank())throw new IllegalArgumentException("T.C. no 11 haneli; ad, soyad, doğum tarihi ve telefon zorunludur.");if(record==null)db.addPatient(tc.getText().trim(),ad.getText().trim(),soyad.getText().trim(),birth.getText().trim(),String.valueOf(gender.getSelectedItem()),phone.getText().trim(),String.valueOf(blood.getSelectedItem()),height.getText(),weight.getText(),allergy.getText(),chronic.getText(),String.valueOf(priority.getSelectedItem()));else db.updatePatient(intVal(record,"id"),tc.getText().trim(),ad.getText().trim(),soyad.getText().trim(),birth.getText().trim(),String.valueOf(gender.getSelectedItem()),phone.getText().trim(),String.valueOf(blood.getSelectedItem()),height.getText(),weight.getText(),allergy.getText(),chronic.getText(),String.valueOf(priority.getSelectedItem()));status("Hasta kaydı kaydedildi.");if(after!=null)after.run();}catch(Exception ex){error("Hasta kaydedilemedi",ex);}}
    private void showPatientVisits(int id){try{List<Map<String,Object>> visits=(db==null||preview)?List.of(map("tarih",LocalDate.now(),"poliklinik","Dahiliye","doktor","Uzm. Dr. Elif Kaya","tani","Kontrol değerlendirmesi")):db.patientVisits(id);StringBuilder b=new StringBuilder();for(Map<String,Object> v:visits)b.append(str(v,"tarih")).append("  ·  ").append(str(v,"poliklinik")).append("  ·  ").append(str(v,"doktor")).append("\nTeşhis: ").append(str(v,"tani")).append("\n\n");JTextArea a=area(15);a.setText(b.length()==0?"Geçmiş başvuru bulunamadı.":b.toString());a.setEditable(false);JOptionPane.showMessageDialog(this,new JScrollPane(a),"Hasta Başvuru Geçmişi",JOptionPane.INFORMATION_MESSAGE);}catch(Exception ex){error("Geçmiş yüklenemedi",ex);}}

    private JPanel chiefPhysicianFeature(){
        List<Map<String,Object>> doctors=getRows("doctors","");
        Map<String,Object> chief=doctors.stream().filter(d->str(d,"ad_soyad").equals("Aylin Demir")).findFirst().orElse(doctors.isEmpty()?Map.of():doctors.get(0));
        if(chief.isEmpty())return card();
        Color accent=Tema.turkuaz();KartPanelTasarimi panel=card();panel.setLayout(new BorderLayout(16,0));panel.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(12,14,12,14)));
        JLabel portrait=new JLabel(doctorPhoto(chief,158,174));portrait.setPreferredSize(new Dimension(158,174));panel.add(portrait,BorderLayout.WEST);
        JPanel info=new JPanel();info.setOpaque(false);info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
        JLabel eyebrow=label("VITACORE KLİNİK  ·  YÖNETİM",10,true);eyebrow.setForeground(accent);info.add(eyebrow);info.add(Box.createVerticalStrut(5));
        info.add(label("Başhekimimiz",19,true));info.add(Box.createVerticalStrut(3));info.add(label(str(chief,"unvan")+" "+str(chief,"ad_soyad"),16,true));
        JLabel specialty=label(str(chief,"poliklinik")+" Uzmanı",12,true);specialty.setForeground(accent);info.add(specialty);info.add(Box.createVerticalStrut(8));
        JTextArea bio=area(3);bio.setText("Klinik hizmetlerin koordinasyonu, hasta güvenliği ve multidisipliner sağlık yaklaşımının geliştirilmesinden sorumludur. "+str(chief,"biyografi"));bio.setEditable(false);bio.setLineWrap(true);bio.setWrapStyleWord(true);bio.setOpaque(false);info.add(bio);
        info.add(profileFact("Mezuniyet",str(chief,"universite"),str(chief,"mezuniyet_yili")));
        info.add(profileFact("Uzmanlık",str(chief,"uzmanlik_kurumu"),str(chief,"uzmanlik_yili")));
        info.add(profileFact("Önceki görev",str(chief,"onceki_gorevler"),""));
        info.add(profileFact("VitaCore görevi",str(chief,"vita_core_baslangic"),""));
        JButton profile=secondary("Başhekim profilini incele  →");profile.setAlignmentX(Component.LEFT_ALIGNMENT);profile.addActionListener(e->doctorProfile(chief));info.add(Box.createVerticalStrut(7));info.add(profile);
        panel.add(info,BorderLayout.CENTER);return panel;
    }

    private String normalizeDepartment(String value){
        if(value==null)return "";
        return java.text.Normalizer.normalize(value.toLowerCase(new Locale("tr","TR"))
                .replace("ı","i").replace("ş","s").replace("ğ","g").replace("ü","u").replace("ö","o").replace("ç","c"),
                java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").replaceAll("[^a-z0-9 ]"," ").replaceAll("\\s+"," ").trim();
    }
    private List<Map<String,Object>> doctorsForDepartment(List<Map<String,Object>> all,String selectedDepartment){
        if(selectedDepartment==null||selectedDepartment.equals("Tüm Branşlar"))return new ArrayList<>(all);
        String wanted=normalizeDepartment(selectedDepartment);
        List<Map<String,Object>> result=new ArrayList<>();
        for(Map<String,Object> doctor:all){
            String actual=normalizeDepartment(str(doctor,"poliklinik"));
            if(!actual.isBlank()&&!wanted.isBlank()&&(actual.equals(wanted)||actual.contains(wanted)||wanted.contains(actual)))result.add(doctor);
        }
        return result;
    }

    private JPanel doctorsPage(){
        JPanel p=pageBase("Doktor Kadromuz","Uzmanlık alanlarına göre hekimleri keşfedin, profillerini inceleyin ve randevunuzu planlayın.");
        KartPanelTasarimi intro=card();intro.setBackground(Tema.accentSurface(Tema.turkuaz()));intro.setLayout(new BorderLayout(14,0));
        JLabel introPhoto=new JLabel(loadImage("assets/brand/home-clinic.jpg",availableContentWidth()<760?112:190,116));introPhoto.setPreferredSize(new Dimension(availableContentWidth()<760?112:190,116));intro.add(introPhoto,BorderLayout.WEST);
        JPanel introText=new JPanel();introText.setOpaque(false);introText.setLayout(new BoxLayout(introText,BoxLayout.Y_AXIS));
        introText.add(label("Doğru uzman, güven veren bakım.",17,true));introText.add(Box.createVerticalStrut(7));
        JLabel blurb=label("Farklı uzmanlık alanlarında deneyimli hekim kadromuzla tanışın.",11,false);blurb.setForeground(muted());introText.add(blurb);
        introText.add(Box.createVerticalStrut(9));JLabel stat=label("30 hekim  ·  10 poliklinik",11,true);stat.setForeground(Tema.turkuaz());introText.add(stat);intro.add(introText,BorderLayout.CENTER);p.add(intro);p.add(Box.createVerticalStrut(14));
        JPanel filters=new JPanel(new GridLayout(0,1,0,8));filters.setOpaque(false);
        JTextField search=field(22);search.setToolTipText("Doktor adı, unvan, uzmanlık veya eğitim kurumu ara");search.setText("Doktor, uzmanlık veya kurum ara");search.setForeground(muted());
        search.addFocusListener(new FocusAdapter(){public void focusGained(FocusEvent e){if(search.getText().equals("Doktor, uzmanlık veya kurum ara")){search.setText("");search.setForeground(fg());}}public void focusLost(FocusEvent e){if(search.getText().isBlank()){search.setText("Doktor, uzmanlık veya kurum ara");search.setForeground(muted());}}});
        JPanel filterRow=new JPanel(new GridLayout(1,4,8,0));filterRow.setOpaque(false);
        JComboBox<String> dept=new JComboBox<>();dept.addItem("Tüm Branşlar");for(String d:DEPT_NAMES)dept.addItem(d);styleCombo(dept);
        if(requestedDoctorDepartment!=null){activeDoctorDepartment=requestedDoctorDepartment;requestedDoctorDepartment=null;}
        dept.setSelectedItem(activeDoctorDepartment);
        JComboBox<String> titleFilter=new JComboBox<>(new String[]{"Tüm Unvanlar","Prof. Dr.","Doç. Dr.","Uzm. Dr.","Op. Dr.","Uzm. Dyt.","Dyt."});styleCombo(titleFilter);
        JComboBox<String> availability=new JComboBox<>(new String[]{"Tüm müsaitlikler","Bugün müsait","Bugün uygun değil"});styleCombo(availability);
        JComboBox<String> sort=new JComboBox<>(new String[]{"Önerilen sıralama","Ada göre (A-Z)","Ada göre (Z-A)","Unvana göre","Branşa göre"});styleCombo(sort);
        filterRow.add(dept);filterRow.add(titleFilter);filterRow.add(availability);filterRow.add(sort);filters.add(search);filters.add(filterRow);p.add(filters);p.add(Box.createVerticalStrut(12));
        JPanel summary=new JPanel(new BorderLayout());summary.setOpaque(false);JLabel count=label("30 hekim listeleniyor",11,true);count.setForeground(Tema.turkuaz());summary.add(count,BorderLayout.WEST);summary.add(label("Branş, unvan ve müsaitlik filtresi",10,false),BorderLayout.EAST);p.add(summary);p.add(Box.createVerticalStrut(8));
        JPanel grid=new JPanel(responsiveGrid(availableContentWidth()<760?265:390,3,14,14));grid.setOpaque(false);
        List<Map<String,Object>> all=getRows("doctors","");
        Runnable filter=()->{grid.removeAll();String q=search.getText().trim().toLowerCase(new Locale("tr","TR"));if(q.equals("doktor, uzmanlık veya kurum ara"))q="";String selected=String.valueOf(dept.getSelectedItem());String selectedTitle=String.valueOf(titleFilter.getSelectedItem());
            List<Map<String,Object>> shown=new ArrayList<>();for(Map<String,Object> d:doctorsForDepartment(all,selected)){String name=(str(d,"unvan")+" "+str(d,"ad_soyad")+" "+str(d,"poliklinik")+" "+str(d,"universite")+" "+str(d,"uzmanlik_kurumu")).toLowerCase(new Locale("tr","TR"));boolean textOk=q.isBlank()||name.contains(q);boolean titleOk=selectedTitle.equals("Tüm Unvanlar")||str(d,"unvan").equalsIgnoreCase(selectedTitle);boolean availOk=availability.getSelectedIndex()==0||(availability.getSelectedIndex()==1?((intVal(d,"id")%5)!=0):((intVal(d,"id")%5)==0));if(textOk&&titleOk&&availOk)shown.add(d);}
            String order=String.valueOf(sort.getSelectedItem());Comparator<Map<String,Object>> cmp=Comparator.comparing(d->str(d,"ad_soyad"),String.CASE_INSENSITIVE_ORDER);if(order.equals("Ada göre (Z-A)"))cmp=cmp.reversed();else if(order.equals("Unvana göre"))cmp=Comparator.comparing((Map<String,Object> d)->str(d,"unvan"));else if(order.equals("Branşa göre"))cmp=Comparator.comparing((Map<String,Object> d)->str(d,"poliklinik"));else if(order.equals("Önerilen sıralama"))cmp=Comparator.<Map<String,Object>>comparingInt(d->str(d,"ad_soyad").equals("Aylin Demir")?-1:0).thenComparing(d->str(d,"ad_soyad"));shown.sort(cmp);
            for(Map<String,Object> d:shown)grid.add(doctorCard(d));count.setText(shown.size()+" / "+all.size()+" hekim listeleniyor");
            if(grid.getComponentCount()==0){JLabel empty=label("Aramanızla eşleşen hekim bulunamadı.",13,false);empty.setForeground(muted());grid.add(empty);}grid.revalidate();grid.repaint();};
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter.run();}public void removeUpdate(DocumentEvent e){filter.run();}public void changedUpdate(DocumentEvent e){filter.run();}});
        dept.addActionListener(e->{activeDoctorDepartment=String.valueOf(dept.getSelectedItem());filter.run();});titleFilter.addActionListener(e->filter.run());availability.addActionListener(e->filter.run());sort.addActionListener(e->filter.run());
        p.add(grid);filter.run();return p;
    }
    private JPanel doctorCard(Map<String,Object> d){
        Color[] accents={Tema.mor(),Tema.turkuaz(),Tema.mercan(),Tema.mavi(),Tema.amber(),Tema.yesil()};
        int accentIndex=Math.floorMod(str(d,"poliklinik").hashCode(),accents.length);Color doctorAccent=accents[accentIndex];
        KartPanelTasarimi c=card();c.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(9,9,10,9)));c.setLayout(new BorderLayout(0,9));
        JPanel visual=new JPanel(new BorderLayout());visual.setBackground(Tema.accentSurface(doctorAccent));visual.setBorder(new EmptyBorder(8,8,8,8));
        JLabel photo=new JLabel(doctorPhoto(d,availableContentWidth()<760?190:230,164));photo.setHorizontalAlignment(SwingConstants.CENTER);photo.setPreferredSize(new Dimension(230,164));visual.add(photo,BorderLayout.CENTER);
        JLabel specialty=label(str(d,"poliklinik").toUpperCase(new Locale("tr","TR")),10,true);specialty.setForeground(doctorAccent);specialty.setBorder(new EmptyBorder(5,2,1,2));visual.add(specialty,BorderLayout.SOUTH);
        c.add(visual,BorderLayout.NORTH);
        JPanel info=new JPanel();info.setOpaque(false);info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
        JLabel title=label(str(d,"unvan"),10,false);title.setForeground(muted());title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel name=label(str(d,"ad_soyad"),16,true);name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel institution=label("VitaCore Klinik · Uzman Hekim",10,false);institution.setForeground(muted());institution.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(title);info.add(Box.createVerticalStrut(2));info.add(name);info.add(Box.createVerticalStrut(5));info.add(institution);c.add(info,BorderLayout.CENTER);
        JPanel actions=new JPanel(new GridLayout(1,2,7,0));actions.setOpaque(false);
        JButton profile=secondary("Profili İncele");profile.addActionListener(e->doctorProfile(d));
        JButton book=primary("Randevu Al");book.addActionListener(e->showPage("appointments"));actions.add(profile);actions.add(book);c.add(actions,BorderLayout.SOUTH);
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return c;
    }
    private void doctorProfile(Map<String,Object> d){
        JPanel panel=new JPanel(new BorderLayout(16,0));panel.setPreferredSize(new Dimension(Math.min(700,Math.max(580,getWidth()-140)),Math.min(390,Math.max(330,getHeight()-230))));
        JPanel photoWrap=card();photoWrap.setLayout(new BorderLayout());photoWrap.add(new JLabel(doctorPhoto(d,205,245)),BorderLayout.NORTH);
        photoWrap.add(label(str(d,"poliklinik"),12,true),BorderLayout.SOUTH);panel.add(photoWrap,BorderLayout.WEST);
        JPanel details=new JPanel();details.setOpaque(false);details.setLayout(new BoxLayout(details,BoxLayout.Y_AXIS));
        details.add(label(str(d,"unvan")+" "+str(d,"ad_soyad"),21,true));details.add(Box.createVerticalStrut(5));
        JLabel specialty=label(str(d,"poliklinik"),14,true);specialty.setForeground(Tema.turkuaz());details.add(specialty);details.add(Box.createVerticalStrut(14));
        details.add(profileFact("Üniversite",str(d,"universite"),str(d,"mezuniyet_yili")));
        details.add(profileFact("Uzmanlık kurumu",str(d,"uzmanlik_kurumu"),str(d,"uzmanlik_yili")));
        details.add(profileFact("Önceki görev",str(d,"onceki_gorevler"),""));
        details.add(profileFact("VitaCore'a katılım",str(d,"vita_core_baslangic"),""));
        details.add(profileFact("Çalışma saatleri",str(d,"calisma_saatleri"),""));
        details.add(Box.createVerticalStrut(10));details.add(label("Hakkında",13,true));
        JTextArea bio=area(5);bio.setText(str(d,"biyografi").isBlank()?"Hasta odaklı, bilimsel ve güvenilir sağlık hizmeti sunar.":str(d,"biyografi"));bio.setEditable(false);bio.setLineWrap(true);bio.setWrapStyleWord(true);bio.setBackground(Tema.yuzey2());
        JScrollPane bioScroll=new JScrollPane(bio);bioScroll.setPreferredSize(new Dimension(430,100));details.add(bioScroll);
        JScrollPane sc=new JScrollPane(details);sc.setBorder(BorderFactory.createEmptyBorder());sc.getVerticalScrollBar().setUnitIncrement(14);panel.add(sc,BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this,panel,"Doktor Profili",JOptionPane.PLAIN_MESSAGE);
    }
    private JPanel profileFact(String title,String value,String suffix){JPanel row=new JPanel(new BorderLayout(10,0));row.setOpaque(false);row.setBorder(new EmptyBorder(4,0,4,0));JLabel key=label(title,11,true);key.setPreferredSize(new Dimension(145,26));row.add(key,BorderLayout.WEST);String text=value==null||value.isBlank()?"Bilgi girilmemiş":value;if(suffix!=null&&!suffix.isBlank())text+=" · "+suffix;row.add(label(text,11,false),BorderLayout.CENTER);return row;}

    private JPanel departmentsPage(){
        JPanel p=pageBase("Polikliniklerimiz","İhtiyacınıza uygun uzmanlık alanını keşfedin; ilgili hekimlere ve randevu işlemlerine kolayca ulaşın.");
        ArkaPlanTasarimi hero=new ArkaPlanTasarimi(Tema.heroStart(),Tema.heroEnd());hero.setLayout(new BorderLayout(18,0));hero.setBorder(new EmptyBorder(15,18,15,18));
        JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));
        JLabel title=label("Sağlığınız için doğru bölüm burada.",17,true);title.setForeground(Color.WHITE);copy.add(title);copy.add(Box.createVerticalStrut(7));
        JLabel sub=label("10 uzmanlık alanı · Hekim kadrosu · Randevu planlama",11,false);sub.setForeground(Tema.heroSubtle());copy.add(sub);
        hero.add(copy,BorderLayout.CENTER);hero.add(new JLabel(loadImage("assets/brand/home-clinic.jpg",170,96)),BorderLayout.EAST);p.add(hero);p.add(Box.createVerticalStrut(14));
        int deptMinWidth=availableContentWidth()<760?260:300;int deptColumns=adaptiveColumns(deptMinWidth,3);
        int deptPhotoWidth=Math.max(220,Math.min(390,(availableContentWidth()-(deptColumns-1)*14)/deptColumns-40));
        JPanel grid=new JPanel(responsiveGrid(deptMinWidth,3,14,14));grid.setOpaque(false);
        Color[] deptAccents={Tema.mercan(),Tema.turkuaz(),Tema.mor(),Tema.mavi(),Tema.amber(),Tema.yesil()};int deptIndex=0;
        for(Map<String,Object> d:getRows("departments","")){
            String name=str(d,"ad");Color deptAccent=deptAccents[deptIndex++%deptAccents.length];KartPanelTasarimi c=card();c.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(9,9,10,9)));c.setLayout(new BorderLayout(0,9));
            JPanel photoFrame=new JPanel(new BorderLayout());photoFrame.setBackground(Tema.accentSurface(deptAccent));photoFrame.setBorder(new EmptyBorder(7,7,7,7));
            JLabel photo=new JLabel(loadImage("assets/departments/"+departmentAsset(name),deptPhotoWidth,150));photo.setPreferredSize(new Dimension(deptPhotoWidth,150));photo.setHorizontalAlignment(SwingConstants.CENTER);photoFrame.add(photo,BorderLayout.CENTER);c.add(photoFrame,BorderLayout.NORTH);
            JPanel body=new JPanel();body.setOpaque(false);body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));
            JTextArea deptTitle=area(name.length()>23?2:1);deptTitle.setText(name);deptTitle.setFont(new Font("Segoe UI",Font.BOLD,15));deptTitle.setForeground(fg());deptTitle.setOpaque(false);deptTitle.setEditable(false);deptTitle.setFocusable(false);deptTitle.setBorder(new EmptyBorder(0,0,0,0));body.add(deptTitle);body.add(Box.createVerticalStrut(5));JTextArea desc=area(2);desc.setText(departmentDescription(name));desc.setFont(new Font("Segoe UI",Font.PLAIN,10));desc.setForeground(muted());desc.setOpaque(false);desc.setEditable(false);desc.setFocusable(false);desc.setBorder(new EmptyBorder(0,0,0,0));body.add(desc);body.add(Box.createVerticalStrut(8));
            JPanel facts=new JPanel(new GridLayout(1,2,8,0));facts.setOpaque(false);JLabel doctors=label(str(d,"doktor_sayisi")+" hekim",10,true);doctors.setForeground(Tema.mavi());JLabel cap=label("Günlük "+str(d,"gunluk_kapasite")+" hasta",10,true);cap.setForeground(deptAccent);facts.add(doctors);facts.add(cap);body.add(facts);c.add(body,BorderLayout.CENTER);
            JPanel actions=new JPanel(new GridLayout(1,2,8,0));actions.setOpaque(false);JButton see=secondary("Bölüm Bilgisi");see.addActionListener(e->showDepartmentDetails(name,d));JButton appt=primary("Randevu Al");appt.addActionListener(e->showPage("appointments"));actions.add(see);actions.add(appt);c.add(actions,BorderLayout.SOUTH);grid.add(c);
        }
        p.add(grid);return p;
    }

    private JPanel appointmentMetric(String title,String desc,Color color,String icon,JLabel value){
        KartPanelTasarimi c=card();c.setBorder(new CompoundBorder(new MatteBorder(3,0,0,0,color),new EmptyBorder(12,14,12,14)));c.setLayout(new BorderLayout(0,5));
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);JLabel cap=label(title,10,true);cap.setForeground(muted());JLabel glyph=label(icon,18,true);glyph.setForeground(color);top.add(cap,BorderLayout.WEST);top.add(glyph,BorderLayout.EAST);
        value.setForeground(fg());value.setFont(new Font("Segoe UI",Font.BOLD,25));JLabel foot=label(desc,10,false);foot.setForeground(muted());c.add(top,BorderLayout.NORTH);c.add(value,BorderLayout.CENTER);c.add(foot,BorderLayout.SOUTH);return c;
    }
    private JPanel appointmentsPage(){
        JPanel p=pageBase("Randevu Yönetimi","Günlük planı izleyin, durumları takip edin ve hasta-doktor randevularını tek ekrandan yönetin.");
        JPanel banner=new ArkaPlanTasarimi(Tema.accentSurface(Tema.turkuaz()),Tema.accentSurface(Tema.mavi()));banner.setLayout(new BorderLayout(14,0));banner.setBorder(new EmptyBorder(14,18,14,18));
        JPanel bannerText=new JPanel();bannerText.setOpaque(false);bannerText.setLayout(new BoxLayout(bannerText,BoxLayout.Y_AXIS));
        JLabel planTitle=label("Randevu planınız",16,true);bannerText.add(planTitle);bannerText.add(Box.createVerticalStrut(5));JLabel todayLabel=label("Haftalık takvim · Gün seçerek randevularınızı filtreleyin",11,false);todayLabel.setForeground(muted());bannerText.add(todayLabel);
        banner.add(bannerText,BorderLayout.CENTER);JButton add=primary("+ Yeni Randevu");banner.add(add,BorderLayout.EAST);p.add(banner);p.add(Box.createVerticalStrut(12));
        JPanel metrics=new JPanel(responsiveGrid(availableContentWidth()<820?250:185,4,10,10));metrics.setOpaque(false);
        JLabel totalValue=label("0",24,true),waitingValue=label("0",24,true),progressValue=label("0",24,true),doneValue=label("0",24,true);
        metrics.add(appointmentMetric("GÜNÜN RANDEVUSU","Seçili tarih",Tema.mavi(),"01",totalValue));
        metrics.add(appointmentMetric("BEKLEYEN","Onay / sıra bekliyor",Tema.amber(),"02",waitingValue));
        metrics.add(appointmentMetric("MUAYENEDE","İşlemi devam eden",Tema.mor(),"03",progressValue));
        metrics.add(appointmentMetric("TAMAMLANAN","İşlemi biten",Tema.yesil(),"04",doneValue));p.add(metrics);p.add(Box.createVerticalStrut(12));

        List<Map<String,Object>> all=new ArrayList<>(getRows("appointments",""));
        all.sort(java.util.Comparator.comparing((Map<String,Object> r)->String.valueOf(r.get("randevu_tarihi"))).thenComparing(r->String.valueOf(r.get("randevu_saati"))));
        LocalDate[] selectedDay={LocalDate.now()};
        JPanel weekWrap=card();weekWrap.setLayout(new BorderLayout(0,8));
        JPanel weekHead=new JPanel(new BorderLayout());weekHead.setOpaque(false);weekHead.add(label("Haftalık Görünüm",14,true),BorderLayout.WEST);
        JLabel weekCaption=label("Önümüzdeki 7 gün",10,false);weekCaption.setForeground(muted());weekHead.add(weekCaption,BorderLayout.EAST);weekWrap.add(weekHead,BorderLayout.NORTH);
        JPanel weekStrip=new JPanel(new GridLayout(1,7,7,0));weekStrip.setOpaque(false);JButton[] dateButtons=new JButton[7];LocalDate[] dates=new LocalDate[7];
        for(int i=0;i<7;i++){
            final LocalDate day=LocalDate.now().plusDays(i);dates[i]=day;
            JButton dayButton=new JButton();dayButton.setFont(new Font("Segoe UI",Font.PLAIN,10));dayButton.setFocusPainted(false);dayButton.setContentAreaFilled(true);dayButton.setOpaque(true);dayButton.setBorder(new LineBorder(Tema.kenarlik(),1,true));dayButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            dateButtons[i]=dayButton;weekStrip.add(dayButton);
        }
        weekWrap.add(weekStrip,BorderLayout.CENTER);p.add(weekWrap);p.add(Box.createVerticalStrut(12));

        JPanel filterBar=new JPanel(new BorderLayout(10,0));filterBar.setOpaque(false);JComboBox<String> statusFilter=new JComboBox<>(new String[]{"Tümü","bekliyor","muayenede","tamamlandi","iptal"});styleCombo(statusFilter);
        JButton refresh=secondary("Yenile");JPanel controls=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));controls.setOpaque(false);controls.add(label("Durum",11,true));controls.add(statusFilter);controls.add(refresh);filterBar.add(controls,BorderLayout.EAST);p.add(filterBar);p.add(Box.createVerticalStrut(10));
        DefaultTableModel m=tableModel("ID","TARİH","SAAT","HASTA","DOKTOR","POLİKLİNİK","DURUM","NOT");TabloTasarimi t=table(m);
        int[] apptWidths={46,104,70,130,150,125,95,160};for(int ci=0;ci<Math.min(apptWidths.length,t.getColumnModel().getColumnCount());ci++)t.getColumnModel().getColumn(ci).setPreferredWidth(apptWidths[ci]);
        KartPanelTasarimi listCard=card();listCard.setLayout(new BorderLayout(0,10));JPanel listHead=new JPanel(new BorderLayout());listHead.setOpaque(false);listHead.add(label("Randevu Listesi",16,true),BorderLayout.WEST);JLabel total=label("Kayıtlar",10,false);total.setForeground(muted());listHead.add(total,BorderLayout.EAST);listCard.add(listHead,BorderLayout.NORTH);
        JScrollPane scroll=new JScrollPane(t);scroll.setPreferredSize(new Dimension(Math.max(420,availableContentWidth()),360));scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);scroll.setBorder(new LineBorder(Tema.kenarlik(),1,true));listCard.add(scroll,BorderLayout.CENTER);p.add(listCard);

        Runnable refreshWeek=()->{
            for(int i=0;i<7;i++){
                LocalDate day=dates[i];long count=all.stream().filter(row->String.valueOf(row.get("randevu_tarihi")).startsWith(day.toString())).count();
                String dayName=day.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT,new Locale("tr","TR"));
                dateButtons[i].setText("<html><center><b>"+dayName+"</b><br><font size='5'>"+day.getDayOfMonth()+"</font><br>"+count+" randevu</center></html>");
                boolean selected=day.equals(selectedDay[0]);dateButtons[i].setBackground(selected?Tema.accentSurface(Tema.turkuaz()):surface());dateButtons[i].setForeground(selected?Tema.turkuaz():fg());
            }
        };
        Runnable reload=()->{
            List<Map<String,Object>> dayRows=new ArrayList<>();String dateKey=selectedDay[0].toString();int waiting=0,progress=0,done=0;
            for(Map<String,Object> row:all){if(!String.valueOf(row.get("randevu_tarihi")).startsWith(dateKey))continue;dayRows.add(row);String state=str(row,"durum").toLowerCase(Locale.ROOT);if(state.contains("bekliyor"))waiting++;else if(state.contains("muayene"))progress++;else if(state.contains("tamam"))done++;}
            totalValue.setText(String.valueOf(dayRows.size()));waitingValue.setText(String.valueOf(waiting));progressValue.setText(String.valueOf(progress));doneValue.setText(String.valueOf(done));
            String selected=String.valueOf(statusFilter.getSelectedItem());List<Map<String,Object>> shown=new ArrayList<>();for(Map<String,Object> row:dayRows){String state=str(row,"durum");if(selected.equals("Tümü")||state.equalsIgnoreCase(selected))shown.add(row);}
            setRows(m,shown,"id","randevu_tarihi","randevu_saati","hasta","doktor","poliklinik","durum","notlar");total.setText(shown.size()+" kayıt gösteriliyor · "+dateKey);
            refreshWeek.run();
        };
        for(int i=0;i<7;i++){final LocalDate day=dates[i];dateButtons[i].addActionListener(e->{selectedDay[0]=day;reload.run();});}
        refresh.addActionListener(e->{all.clear();all.addAll(getRows("appointments",""));all.sort(java.util.Comparator.comparing((Map<String,Object> r)->String.valueOf(r.get("randevu_tarihi"))).thenComparing(r->String.valueOf(r.get("randevu_saati"))));reload.run();});statusFilter.addActionListener(e->reload.run());
        add.setVisible(!session.isDoctor()&&!session.isReception()||session.isReception()||session.isPatient());add.addActionListener(e->openAppointmentDialog(()->{all.clear();all.addAll(getRows("appointments",""));all.sort(java.util.Comparator.comparing((Map<String,Object> r)->String.valueOf(r.get("randevu_tarihi"))).thenComparing(r->String.valueOf(r.get("randevu_saati"))));reload.run();}));
        JPanel action=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));action.setOpaque(false);JButton update=secondary("Durumu Güncelle");update.setVisible(!session.isPatient());
        update.addActionListener(e->{int row=t.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Önce randevu seçin.");return;}int id=Integer.parseInt(String.valueOf(m.getValueAt(t.convertRowIndexToModel(row),0)));String[] options={"bekliyor","muayenede","tamamlandi","iptal"};String chosen=(String)JOptionPane.showInputDialog(this,"Yeni durum:","Randevu Durumu",JOptionPane.QUESTION_MESSAGE,null,options,options[0]);if(chosen!=null)try{if(preview)throw new IllegalStateException("Önizleme modunda durum değiştirilemez.");db.updateAppointmentStatus(id,chosen,session==null?null:session.userId());all.clear();all.addAll(getRows("appointments",""));all.sort(java.util.Comparator.comparing((Map<String,Object> r)->String.valueOf(r.get("randevu_tarihi"))).thenComparing(r->String.valueOf(r.get("randevu_saati"))));reload.run();}catch(Exception ex){error("Durum güncellenemedi",ex);}});
        action.add(update);p.add(Box.createVerticalStrut(9));p.add(action);refreshWeek.run();reload.run();return p;
    }
    private void openAppointmentDialog(Runnable after){
        try{
            List<Secenek> patients=(db==null||preview)?List.of(new Secenek(1,"Ayşe Yılmaz"),new Secenek(2,"Mehmet Demir")):session.isPatient()?(session.patientId()==null?List.of():db.patientOptions(session.patientId())):session.isDoctor()&&session.doctorId()!=null?db.patientOptionsForDoctor(session.doctorId()):db.patientOptions();
            List<Secenek> doctors=(db==null||preview)?List.of(new Secenek(1,"Uzm. Dr. Elif Kaya · Kardiyoloji"),new Secenek(2,"Doç. Dr. Kerem Demir · Dahiliye")):db.doctorOptions();
            if(patients.isEmpty())throw new IllegalStateException("Randevu oluşturmak için önce hasta kaydı bulunmalıdır.");
            if(doctors.isEmpty())throw new IllegalStateException("Randevu oluşturmak için aktif doktor kaydı bulunmalıdır.");
            JComboBox<Secenek> patient=new JComboBox<>(patients.toArray(new Secenek[0]));if(session.isPatient())patient.setEnabled(false);
            JComboBox<Secenek> doctor=new JComboBox<>(doctors.toArray(new Secenek[0]));
            java.util.Date initial=java.util.Date.from(LocalDate.now().plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
            JSpinner date=new JSpinner(new SpinnerDateModel(initial,null,null,java.util.Calendar.DAY_OF_MONTH));date.setEditor(new JSpinner.DateEditor(date,"dd.MM.yyyy"));
            java.util.List<String> times=new ArrayList<>();for(int h=8;h<18;h++)for(int m=0;m<60;m+=30)if(!(h==8&&m==0))times.add(String.format(java.util.Locale.ROOT,"%02d:%02d",h,m));
            JComboBox<String> time=new JComboBox<>(times.toArray(new String[0]));time.setSelectedItem("09:00");JTextArea note=area(3);note.setLineWrap(true);note.setWrapStyleWord(true);
            JPanel form=new JPanel(new GridBagLayout());form.setBorder(new EmptyBorder(8,8,8,8));form.setPreferredSize(new Dimension(540,300));GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(7,7,7,7);c.fill=GridBagConstraints.HORIZONTAL;c.weightx=1;c.gridx=0;c.gridy=0;c.gridwidth=2;
            JLabel tip=label("Randevu planlama · Tarih ve saat uygunluğu kontrol edilir",12,true);tip.setForeground(Tema.turkuaz());form.add(tip,c);
            c.gridwidth=1;c.gridy++;c.gridx=0;form.add(formField("Hasta",patient),c);c.gridx=1;form.add(formField("Doktor / Poliklinik",doctor),c);
            c.gridy++;c.gridx=0;form.add(formField("Randevu tarihi",date),c);c.gridx=1;form.add(formField("Uygun saat",time),c);
            c.gridy++;c.gridx=0;c.gridwidth=2;form.add(formField("Randevu notu (isteğe bağlı)",new JScrollPane(note)),c);
            JLabel hours=label("Çalışma saatleri: 08:30–17:30 · Pazar günleri kapalı",10,false);hours.setForeground(muted());c.gridy++;form.add(hours,c);
            if(JOptionPane.showConfirmDialog(this,new JScrollPane(form),"Yeni Randevu Oluştur",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
                if(db==null||preview)throw new IllegalStateException( "Ziyaretçi görünümünde kayıt yapılamaz. İşlem için giriş yapın ve MySQL bağlantısını kontrol edin.");
                if(patient.getSelectedItem()==null||doctor.getSelectedItem()==null)throw new IllegalArgumentException("Hasta ve doktor seçmelisiniz.");
                java.util.Date picked=(java.util.Date)date.getValue();LocalDate day=picked.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                if(day.isBefore(LocalDate.now()))throw new IllegalArgumentException("Geçmiş tarihe randevu verilemez.");
                if(day.getDayOfWeek()==java.time.DayOfWeek.SUNDAY)throw new IllegalArgumentException("Pazar günleri klinik kapalıdır. Başka bir gün seçin.");
                Secenek selectedPatient=(Secenek)patient.getSelectedItem(),selectedDoctor=(Secenek)doctor.getSelectedItem();
                db.addAppointment(selectedPatient.id(),selectedDoctor.id(),day.toString(),String.valueOf(time.getSelectedItem()),note.getText().trim());
                status("Randevu kaydedildi.");JOptionPane.showMessageDialog(this,"Randevunuz başarıyla oluşturuldu. Randevu listesi güncellendi.","İşlem başarılı",JOptionPane.INFORMATION_MESSAGE);if(after!=null)after.run();
            }
        }catch(Exception ex){error("Randevu oluşturulamadı",ex);}
    }


    private JPanel examinationPage(){JPanel p=pageBase("Muayene Kayıtları","Hastanın şikâyetini, klinik değerlendirmeyi, teşhis ve takip planını kaydedin.");JPanel form=card();form.setLayout(new GridBagLayout());GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(7,7,7,7);c.fill=GridBagConstraints.HORIZONTAL;c.weightx=1;JComboBox<Secenek> appointment=new JComboBox<>();try{List<Secenek> opts=(db==null||preview)?List.of(new Secenek(1,"#1 · Ayşe Yılmaz · Bugün 09:00")):session.isDoctor()&&session.doctorId()!=null?db.appointmentOptionsForDoctor(session.doctorId()):db.appointmentOptions();for(Secenek s:opts)appointment.addItem(s);}catch(Exception e){status(e.getMessage());}JTextArea complaint=area(3),diagnosis=area(3),assessment=area(3),prescription=area(3),followup=area(3);addGrid(form,c,0,0,"Randevu / Hasta",appointment);addGrid(form,c,0,1,"Hasta Şikâyeti",new JScrollPane(complaint));addGrid(form,c,1,0,"Teşhis",new JScrollPane(diagnosis));addGrid(form,c,1,1,"Klinik Değerlendirme",new JScrollPane(assessment));addGrid(form,c,2,0,"Reçete / İlaç Planı",new JScrollPane(prescription));addGrid(form,c,2,1,"Takip Notu",new JScrollPane(followup));JButton save=primary("Muayeneyi Kaydet ve Tamamla");c.gridx=0;c.gridy=3;c.gridwidth=2;form.add(save,c);save.addActionListener(e->{try{if(db==null||preview)throw new IllegalStateException("Önizleme modunda kayıt yapılamaz.");Secenek s=(Secenek)appointment.getSelectedItem();if(s==null||complaint.getText().isBlank()||diagnosis.getText().isBlank())throw new IllegalArgumentException("Randevu, şikâyet ve teşhis alanları zorunludur.");db.addExamination(s.id(),complaint.getText(),diagnosis.getText(),prescription.getText(),assessment.getText(),followup.getText());JOptionPane.showMessageDialog(this,"Muayene kaydı tamamlandı.");showPage("examination");}catch(Exception ex){error("Muayene kaydedilemedi",ex);}});p.add(form);return p;}
    private void addGrid(JPanel panel,GridBagConstraints c,int x,int y,String label,JComponent cmp){c.gridx=x;c.gridy=y;c.gridwidth=1;c.weightx=1;c.weighty=1;JPanel f=formField(label,cmp);panel.add(f,c);}

    private String maskedPatientName(String full){String[] a=full==null?new String[0]:full.trim().split("\\s+");if(a.length==0)return "—";String first=a[0].isEmpty()?"":a[0].substring(0,1).toUpperCase(new Locale("tr","TR"));String last=a.length>1&&!a[a.length-1].isEmpty()?a[a.length-1].substring(0,1).toUpperCase(new Locale("tr","TR")):"";return first+"*** "+last+"***";}


    private JPanel queuePage(){
        JPanel p=pageBase("Hasta Sıra & Çağrı","Bekleyen hastaları yönetin, sıradaki hastayı çağırın ve muayene durumunu güncelleyin.");
        JPanel head=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));head.setOpaque(false);
        JComboBox<String> dept=new JComboBox<>(new String[]{"Tüm Poliklinikler"});for(String d:DEPT_NAMES)dept.addItem(d);styleCombo(dept);
        JButton refresh=secondary("Yenile");head.add(new JLabel("Poliklinik:"));head.add(dept);head.add(refresh);p.add(head);p.add(Box.createVerticalStrut(10));
        DefaultTableModel m=tableModel("SIRA","SAAT","HASTA","DOKTOR","POLİKLİNİK","DURUM","RANDEVU ID");
        TabloTasarimi table=table(m);table.setAutoCreateRowSorter(true);JScrollPane sc=new JScrollPane(table);sc.setPreferredSize(new Dimension(availableContentWidth(),350));p.add(sc);p.add(Box.createVerticalStrut(10));
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setOpaque(false);
        JButton call=primary("▶ Hastayı Çağır");JButton done=secondary("Muayeneyi Tamamla");actions.add(call);actions.add(done);p.add(actions);
        List<Map<String,Object>> rows=new ArrayList<>();
        try{rows.addAll(getRows("appointments",""));}catch(Exception ignored){}
        Runnable reload=()->{List<Map<String,Object>> shown=new ArrayList<>();int n=0;String selected=String.valueOf(dept.getSelectedItem());
            for(Map<String,Object> r:rows){String state=str(r,"durum").toLowerCase(Locale.ROOT);if(state.contains("iptal")||state.contains("tamam"))continue;String pol=str(r,"poliklinik");if(!selected.equals("Tüm Poliklinikler")&&!pol.equalsIgnoreCase(selected))continue;Map<String,Object> c=new LinkedHashMap<>(r);c.put("sira",++n);c.put("hasta",maskedPatientName(str(r,"hasta")));shown.add(c);}
            setRows(m,shown,"sira","randevu_saati","hasta","doktor","poliklinik","durum","id");};
        Runnable updateStatus=( )-> {int view=table.getSelectedRow();if(view<0){JOptionPane.showMessageDialog(this,"Önce listeden bir hasta seçin.");return;}int model=table.convertRowIndexToModel(view);int id=Integer.parseInt(String.valueOf(m.getValueAt(model,6)));String status=call.getModel().isPressed()?"muayenede":"tamamlandi";try{if(db==null||preview)throw new IllegalStateException("Ziyaretçi görünümünde işlem kaydedilemez.");db.updateAppointmentStatus(id,status);for(Map<String,Object> r:rows)if(intVal(r,"id")==id)r.put("durum",status);reload.run();}catch(Exception ex){error("Sıra durumu güncellenemedi",ex);}};
        call.addActionListener(e->{int view=table.getSelectedRow();if(view<0){JOptionPane.showMessageDialog(this,"Çağırmak için sıradan bir hasta seçin.");return;}int model=table.convertRowIndexToModel(view);int id=Integer.parseInt(String.valueOf(m.getValueAt(model,6)));try{if(db==null||preview)throw new IllegalStateException("Ziyaretçi görünümünde çağrı durumu kaydedilemez.");db.updateAppointmentStatus(id,"muayenede",session==null?null:session.userId());for(Map<String,Object> r:rows)if(intVal(r,"id")==id)r.put("durum","muayenede");reload.run();JOptionPane.showMessageDialog(this,"Hasta çağrıldı. Doktor ekranında muayenede olarak görünecek.");}catch(Exception ex){error("Hasta çağrılamadı",ex);}});
        done.addActionListener(e->{int view=table.getSelectedRow();if(view<0){JOptionPane.showMessageDialog(this,"Önce listeden bir hasta seçin.");return;}int model=table.convertRowIndexToModel(view);int id=Integer.parseInt(String.valueOf(m.getValueAt(model,6)));try{if(db==null||preview)throw new IllegalStateException("Ziyaretçi görünümünde işlem kaydedilemez.");db.updateAppointmentStatus(id,"tamamlandi",session==null?null:session.userId());for(Map<String,Object> r:rows)if(intVal(r,"id")==id)r.put("durum","tamamlandi");reload.run();}catch(Exception ex){error("Muayene tamamlanamadı",ex);}});
        refresh.addActionListener(e->reload.run());dept.addActionListener(e->reload.run());reload.run();
        JLabel note=label("Hasta adları gizlilik için baş harf + yıldız biçiminde gösterilir. Gerçek çağrı ekranı için klinik içi ekran/TV bağlantısı ayrıca yapılandırılabilir.",10,false);note.setForeground(muted());p.add(Box.createVerticalStrut(8));p.add(note);return p;
    }

    private JPanel schedulePage(){
        JPanel p=pageBase("Doktor Çalışma Takvimi","Hekimlerin çalışma günlerini ve randevu uygunluğunu görüntüleyin.");
        JPanel filters=new JPanel(new GridLayout(1,3,8,0));filters.setOpaque(false);
        JComboBox<String> dept=new JComboBox<>();dept.addItem("Tüm Branşlar");for(String d:DEPT_NAMES)dept.addItem(d);styleCombo(dept);
        JComboBox<String> day=new JComboBox<>(new String[]{"Tüm Günler","Pazartesi","Salı","Çarşamba","Perşembe","Cuma","Cumartesi"});styleCombo(day);
        JComboBox<String> availability=new JComboBox<>(new String[]{"Tüm doktorlar","Bugün müsait","Bugün uygun değil"});styleCombo(availability);
        filters.add(dept);filters.add(day);filters.add(availability);p.add(filters);p.add(Box.createVerticalStrut(10));
        DefaultTableModel m=tableModel("DOKTOR","POLİKLİNİK","ÇALIŞMA GÜNLERİ","SAATLER","BUGÜNÜN DURUMU");
        TabloTasarimi t=table(m);JScrollPane sc=new JScrollPane(t);sc.setPreferredSize(new Dimension(availableContentWidth(),400));p.add(sc);
        List<Map<String,Object>> doctors=getRows("doctors","");
        Runnable reload=()->{List<Map<String,Object>> shown=new ArrayList<>();int idx=0;for(Map<String,Object> d:doctors){idx++;String pol=str(d,"poliklinik");if(!"Tüm Branşlar".equals(dept.getSelectedItem())&&!pol.equals(dept.getSelectedItem()))continue;
            boolean availableToday=(idx%5!=0);String a=String.valueOf(availability.getSelectedItem());if(a.startsWith("Bugün müsait")&&!availableToday)continue;if(a.startsWith("Bugün uygun değil")&&availableToday)continue;
            String days=idx%4==0?"Pzt · Çrş · Cum":idx%4==1?"Pzt · Sal · Per · Cum":"Pzt · Sal · Çrş · Per · Cum";String hours=idx%6==0?"10:00–18:00":"09:00–17:00";String status=availableToday?"Müsait":"Program dışı";
            String selectedDay=String.valueOf(day.getSelectedItem());if(!selectedDay.equals("Tüm Günler")&&!days.contains(switch(selectedDay){case "Pazartesi"->"Pzt";case "Salı"->"Sal";case "Çarşamba"->"Çrş";case "Perşembe"->"Per";case "Cuma"->"Cum";case "Cumartesi"->"Cmt";default->"";}))continue;
            shown.add(Map.of("doktor",str(d,"unvan")+" "+str(d,"ad_soyad"),"poliklinik",pol,"gunler",days,"saatler",hours,"durum",status));}
            setRows(m,shown,"doktor","poliklinik","gunler","saatler","durum");};
        dept.addActionListener(e->reload.run());day.addActionListener(e->reload.run());availability.addActionListener(e->reload.run());reload.run();
        JLabel note=label("Çalışma saatleri ve uygunluklar doktor takvimi üzerinden yönetilir.",10,false);note.setForeground(muted());p.add(Box.createVerticalStrut(8));p.add(note);return p;
    }

    private JPanel labsPage(){JPanel p=pageBase("Laboratuvar Sonuçları","Tahlil sonuçlarını, referans aralıklarını ve değerlendirme durumlarını takip edin.");JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));top.setOpaque(false);JButton add=primary("＋ Tahlil Sonucu Ekle");add.setVisible(!session.isPatient());top.add(add);p.add(top);p.add(Box.createVerticalStrut(12));DefaultTableModel m=tableModel("ID","HASTA","TAHLİL","SONUÇ","REFERANS","BİRİM","DURUM","TARİH","NOT");TabloTasarimi t=table(m);p.add(new JScrollPane(t));Runnable reload=()->{List<Map<String,Object>> safe=new ArrayList<>();for(Map<String,Object> r:getRows("labs","")){Map<String,Object> c=new LinkedHashMap<>(r);c.put("hasta",maskedPatientName(str(r,"hasta")));safe.add(c);}setRows(m,safe,"id","hasta","tahlil_adi","sonuc_degeri","referans_araligi","birim","durum","tarih","notlar");};if(!session.isPatient())add.addActionListener(e->openLabDialog(reload));reload.run();return p;}
    private void openLabDialog(Runnable after){try{
        List<Secenek> opts=(db==null||preview)?List.of(new Secenek(1,"Ayşe Yılmaz")):session.isPatient()?(session.patientId()==null?List.of():db.patientOptions(session.patientId())):session.isDoctor()&&session.doctorId()!=null?db.patientOptionsForDoctor(session.doctorId()):db.patientOptions();
        JComboBox<Secenek> patient=new JComboBox<>(opts.toArray(new Secenek[0]));
        List<Secenek> appts=(db==null||preview)?List.of():session.isDoctor()&&session.doctorId()!=null?db.appointmentOptionsForDoctor(session.doctorId()):db.appointmentOptions();
        JComboBox<Secenek> appointment=new JComboBox<>();appointment.addItem(new Secenek(0,"Randevu ile ilişkilendirme (isteğe bağlı)"));for(Secenek a:appts)appointment.addItem(a);
        JTextField name=field(18),value=field(18),ref=field(18),unit=field(12),note=field(20);JComboBox<String> status=new JComboBox<>(new String[]{"Normal","Yüksek","Düşük","Beklemede"});
        JPanel form=new JPanel(new GridLayout(0,2,10,9));form.setPreferredSize(new Dimension(500,320));form.add(formField("Hasta",patient));form.add(formField("İlgili Randevu",appointment));form.add(formField("Tahlil Adı",name));form.add(formField("Sonuç Değeri",value));form.add(formField("Referans Aralığı",ref));form.add(formField("Birim",unit));form.add(formField("Durum",status));form.add(formField("Not",note));
        if(JOptionPane.showConfirmDialog(this,form,"Tahlil Sonucu Ekle",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            if(db==null||preview)throw new IllegalStateException("Önizleme modunda kayıt yapılamaz.");Secenek s=(Secenek)patient.getSelectedItem();if(s==null)throw new IllegalArgumentException("Hasta seçilmelidir.");Secenek a=(Secenek)appointment.getSelectedItem();Integer apptId=a==null||a.id()==0?null:a.id();
            db.addLab(s.id(),session==null?null:session.doctorId(),apptId,name.getText(),value.getText(),ref.getText(),unit.getText(),String.valueOf(status.getSelectedItem()),note.getText(),session==null?null:session.userId());if(after!=null)after.run();
        }
    }catch(Exception ex){error("Tahlil eklenemedi",ex);}}

    private List<Secenek> healthPatientOptions() throws Exception {
        if(db==null||preview)return List.of(new Secenek(1,"Ayşe Yılmaz"),new Secenek(2,"Mehmet Demir"));
        if(session.isPatient())return session.patientId()==null?List.of():db.patientOptions(session.patientId());
        if(session.isDoctor())return session.doctorId()==null?List.of():db.patientOptionsForDoctor(session.doctorId());
        return db.patientOptions();
    }
    private JPanel healthPage(){JPanel p=pageBase("Hasta Sağlık Dosyası","Alerji, kronik hastalık, aktif ilaçlar ve geçmiş başvuruları tek dosyada görüntüleyin.");JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));top.setOpaque(false);JComboBox<Secenek> patients=new JComboBox<>();try{List<Secenek> opts=healthPatientOptions();for(Secenek s:opts)patients.addItem(s);}catch(Exception e){status(e.getMessage());}JButton refresh=secondary("Dosyayı Görüntüle");JButton add=primary("＋ Sağlık Kaydı Ekle");if(session.isPatient())patients.setEnabled(false);top.add(new JLabel("Hasta:"));top.add(patients);top.add(refresh);if(!session.isPatient())top.add(add);p.add(top);p.add(Box.createVerticalStrut(12));DefaultTableModel m=tableModel("ID","TÜR","KAYIT","AÇIKLAMA","DOZ","SIKLIK","YOL","AKTİF");TabloTasarimi t=table(m);p.add(new JScrollPane(t));Runnable reload=()->{try{Secenek s=(Secenek)patients.getSelectedItem();List<Map<String,Object>> rows=(db==null||preview)?List.of(map("id",1,"tur","alerji","ad","Penisilin","aciklama","Alerjik reaksiyon öyküsü","ilac_dozu","","kullanim_sikligi","","kullanim_yolu","","aktif",1)):s==null?List.of():db.healthRecords(s.id());setRows(m,rows,"id","tur","ad","aciklama","ilac_dozu","kullanim_sikligi","kullanim_yolu","aktif");}catch(Exception ex){status(ex.getMessage());}};refresh.addActionListener(e->reload.run());patients.addActionListener(e->reload.run());if(!session.isPatient())add.addActionListener(e->openHealthDialog(patients,reload));reload.run();JButton visits=secondary("Başvuru Geçmişini Gör");visits.addActionListener(e->{Secenek s=(Secenek)patients.getSelectedItem();if(s!=null)showPatientVisits(s.id());});JPanel foot=new JPanel(new FlowLayout(FlowLayout.RIGHT));foot.setOpaque(false);foot.add(visits);p.add(foot);return p;}
    private void openHealthDialog(JComboBox<Secenek> patients,Runnable reload){if(preview||session.isPatient()){JOptionPane.showMessageDialog(this,"Bu işlem için klinik personeli yetkisi gerekir.");return;}try{Secenek s=(Secenek)patients.getSelectedItem();if(s==null)return;JComboBox<String> type=new JComboBox<>(new String[]{"alerji","kronik_hastalik","ilac"});JTextField name=field(18),dose=field(14),freq=field(14),route=field(14);JTextArea desc=area(3);JPanel form=new JPanel(new GridLayout(0,2,10,8));form.setPreferredSize(new Dimension(480,240));form.add(formField("Kayıt Türü",type));form.add(formField("Ad",name));form.add(formField("Açıklama",new JScrollPane(desc)));form.add(formField("Doz",dose));form.add(formField("Kullanım Sıklığı",freq));form.add(formField("Kullanım Yolu",route));if(JOptionPane.showConfirmDialog(this,form,"Sağlık Kaydı Ekle",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){if(db==null||preview)throw new IllegalStateException("Önizleme modunda kayıt yapılamaz.");db.addHealthRecord(s.id(),String.valueOf(type.getSelectedItem()),name.getText(),desc.getText(),dose.getText(),freq.getText(),route.getText());reload.run();}}catch(Exception ex){error("Sağlık kaydı eklenemedi",ex);}}

    private JPanel smartAssistantPage(){
        JPanel p=pageBase("Akıllı Sağlık Asistanı","Günlük şikâyetiniz için uygun poliklinik hakkında genel yönlendirme alın; bu ekran tanı koymaz.");
        ArkaPlanTasarimi hero=new ArkaPlanTasarimi(Tema.heroStart(),Tema.heroEnd());
        hero.setLayout(new BorderLayout(14,0));hero.setBorder(new EmptyBorder(20,22,20,22));hero.setPreferredSize(new Dimension(900,112));
        JPanel copy=new JPanel(new GridLayout(0,1,5,5));copy.setOpaque(false);
        JLabel h=new JLabel("Belirtinizi kendi kelimelerinizle anlatın.");h.setForeground(Color.WHITE);h.setFont(new Font("Segoe UI",Font.BOLD,21));
        JLabel sub=new JLabel("Asistan, verdiğiniz anahtar kelimelere göre ilgili polikliniği bulmanıza yardımcı olur.");sub.setForeground(Tema.heroSubtle());sub.setFont(F);copy.add(h);copy.add(sub);
        hero.add(copy,BorderLayout.CENTER);hero.add(new JLabel(loadImage("assets/brand/logo-mark.png",76,76)),BorderLayout.EAST);p.add(hero);p.add(Box.createVerticalStrut(14));
        KartPanelTasarimi input=card();input.setLayout(new BorderLayout(8,10));
        input.add(label("Nasıl hissediyorsunuz?",16,true),BorderLayout.NORTH);
        JTextArea symptoms=area(5);symptoms.setText("Örneğin: Boğazım ağrıyor ve yutkunurken zorlanıyorum.");JScrollPane symptomScroll=new JScrollPane(symptoms);symptomScroll.setPreferredSize(new Dimension(850,120));input.add(symptomScroll,BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));buttons.setOpaque(false);JButton analyze=primary("✦  Poliklinik Öner");JButton clear=secondary("Temizle");buttons.add(analyze);buttons.add(clear);input.add(buttons,BorderLayout.SOUTH);p.add(input);p.add(Box.createVerticalStrut(12));
        KartPanelTasarimi result=card();result.setLayout(new BorderLayout(8,8));JPanel resultBody=new JPanel(new GridLayout(0,1,6,6));resultBody.setOpaque(false);
        resultBody.add(label("Öneri alanı",15,true));JLabel department=label("Henüz bir belirti değerlendirilmedi.",18,true);department.setForeground(accent());resultBody.add(department);
        JTextArea explanation=area(3);explanation.setEditable(false);explanation.setText("Belirti metninizi yazıp Poliklinik Öner düğmesine basın.");JScrollPane explainScroll=new JScrollPane(explanation);explainScroll.setPreferredSize(new Dimension(850,85));resultBody.add(explainScroll);
        JTextArea safety=area(2);safety.setEditable(false);safety.setOpaque(false);safety.setLineWrap(true);safety.setWrapStyleWord(true);safety.setForeground(Tema.mercan());safety.setFont(new Font("Segoe UI",Font.BOLD,11));safety.setText("Şiddetli göğüs ağrısı, ciddi nefes darlığı, bayılma veya ani felç belirtisi gibi acil durumlarda 112'yi arayın.");JScrollPane safetyScroll=new JScrollPane(safety);safetyScroll.setPreferredSize(new Dimension(850,54));safetyScroll.setBorder(BorderFactory.createEmptyBorder());safetyScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);resultBody.add(safetyScroll);result.add(resultBody,BorderLayout.CENTER);
        analyze.addActionListener(e->{Map.Entry<String,String> suggestion=HealthCalculations.departmentSuggestion(symptoms.getText());department.setText(suggestion.getKey());explanation.setText(suggestion.getValue());});
        clear.addActionListener(e->{symptoms.setText("");department.setText("Henüz bir belirti değerlendirilmedi.");explanation.setText("Belirti metninizi yazıp Poliklinik Öner düğmesine basın.");});
        p.add(result);p.add(Box.createVerticalStrut(10));JLabel foot=label("Öneriler yalnızca ilk yönlendirme içindir; hekim değerlendirmesinin yerini tutmaz.",10,false);foot.setForeground(muted());p.add(foot);return p;
    }

    private JPanel wellnessPage(){
        JPanel p=pageBase("Sağlıklı Yaşam Asistanı","Yaş, boy, kilo ve hareket düzeyine göre yaklaşık hedefler oluşturun; yiyecek porsiyonlarının kalorisini tahmin edin.");
        KartPanelTasarimi profile=card();profile.setLayout(new BorderLayout(10,12));profile.setPreferredSize(new Dimension(900,590));profile.add(label("Kişisel günlük hedefler",16,true),BorderLayout.NORTH);
        JSpinner age=new JSpinner(new SpinnerNumberModel(28,1,100,1));JTextField height=field(10),weight=field(10);height.setText("168");weight.setText("65");
        JComboBox<String> activity=new JComboBox<>(new String[]{"Düşük (çoğunlukla oturarak)","Orta (günde 30–60 dk hareket)","Yüksek (düzenli egzersiz)"});activity.setPreferredSize(new Dimension(560,34));
        JRadioButton female=new JRadioButton("Kadın",true),male=new JRadioButton("Erkek");female.setOpaque(false);male.setOpaque(false);ButtonGroup gender=new ButtonGroup();gender.add(female);gender.add(male);JPanel gp=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));gp.setOpaque(false);gp.setPreferredSize(new Dimension(560,34));gp.add(female);gp.add(male);
        JCheckBox walk=new JCheckBox("En az 30 dk yürüyüş planla",true);walk.setOpaque(false);JCheckBox water=new JCheckBox("Su hedefini göster",true);water.setOpaque(false);JPanel toggles=new JPanel(new GridLayout(0,1,3,3));toggles.setOpaque(false);toggles.setPreferredSize(new Dimension(560,52));toggles.add(walk);toggles.add(water);
        JPanel fields=new JPanel(new GridLayout(0,1,10,9));fields.setOpaque(false);fields.setPreferredSize(new Dimension(900,355));fields.setMinimumSize(new Dimension(600,355));fields.add(formField("Yaş",age));fields.add(formField("Cinsiyet",gp));fields.add(formField("Boy (cm)",height));fields.add(formField("Kilo (kg)",weight));fields.add(formField("Günlük Aktivite",activity));fields.add(formField("Günlük Hedefler",toggles));profile.add(fields,BorderLayout.CENTER);
        JButton calc=primary("✦  Kişisel Önerilerimi Hesapla");JTextArea output=area(5);output.setEditable(false);output.setText("Yaş, boy, kilo ve hareket bilgilerinizi girip hesaplayın.");JPanel calcArea=new JPanel(new BorderLayout(0,8));calcArea.setOpaque(false);calcArea.add(calc,BorderLayout.NORTH);JScrollPane outputScroll=new JScrollPane(output);outputScroll.setPreferredSize(new Dimension(850,118));calcArea.add(outputScroll,BorderLayout.CENTER);profile.add(calcArea,BorderLayout.SOUTH);p.add(profile);p.add(Box.createVerticalStrut(14));
        KartPanelTasarimi weather=card();weather.setLayout(new BorderLayout(8,9));weather.setPreferredSize(new Dimension(900,205));weather.add(label("Hava koşuluna göre günlük öneri",16,true),BorderLayout.NORTH);
        JComboBox<String> weatherType=new JComboBox<>(new String[]{"Açık / ılıman","Yağışlı","Çok sıcak","Soğuk"});JTextArea weatherTip=area(3);weatherTip.setEditable(false);weatherTip.setText(HealthCalculations.weatherTip("Açık"));JPanel weatherBody=new JPanel(new BorderLayout(0,7));weatherBody.setOpaque(false);weatherBody.add(formField("Bugünkü koşulu seçin (canlı hava verisi değildir)",weatherType),BorderLayout.NORTH);JScrollPane weatherScroll=new JScrollPane(weatherTip);weatherScroll.setPreferredSize(new Dimension(850,88));weatherBody.add(weatherScroll,BorderLayout.CENTER);JLabel weatherNote=label("Not: Gerçek hava durumu için ayrıca hava servisi bağlantısı gerekir.",10,false);weatherNote.setForeground(muted());weatherBody.add(weatherNote,BorderLayout.SOUTH);weather.add(weatherBody,BorderLayout.CENTER);
        weatherType.addActionListener(e->{String v=String.valueOf(weatherType.getSelectedItem());String key=v.startsWith("Yağışlı")?"Yagisli":v.startsWith("Çok")?"Cok sicak":v.startsWith("Soğuk")?"Soguk":"Acik";weatherTip.setText(HealthCalculations.weatherTip(key));});p.add(weather);p.add(Box.createVerticalStrut(14));
        KartPanelTasarimi food=card();food.setLayout(new BorderLayout(8,10));food.setPreferredSize(new Dimension(900,135));food.add(label("Yediklerimin kalori tahmini",16,true),BorderLayout.NORTH);
        String[] foods={"Muz · 89 kcal / 100 g","Elma · 52 kcal / 100 g","Haşlanmış yumurta · 155 kcal / 100 g","Yoğurt · 61 kcal / 100 g","Ekmek · 265 kcal / 100 g","Pirinç pilavı · 130 kcal / 100 g","Tavuk göğsü · 165 kcal / 100 g","Badem · 579 kcal / 100 g"};double[] kcal={89,52,155,61,265,130,165,579};JComboBox<String> foodSelect=new JComboBox<>(foods);JSpinner grams=new JSpinner(new SpinnerNumberModel(100,1,1500,10));JLabel calorieResult=label("Tahmini enerji: — kcal",14,true);JButton calorie=primary("Kaloriyi Hesapla");
        JPanel foodBody=new JPanel(new BorderLayout(0,10));foodBody.setOpaque(false);JPanel row=new JPanel(new GridLayout(1,2,14,0));row.setOpaque(false);row.add(formField("Yiyecek",foodSelect));row.add(formField("Porsiyon (gram)",grams));foodBody.add(row,BorderLayout.NORTH);JPanel foodActions=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));foodActions.setOpaque(false);foodActions.add(calorie);foodActions.add(calorieResult);foodBody.add(foodActions,BorderLayout.CENTER);food.add(foodBody,BorderLayout.CENTER);
        calorie.addActionListener(e->{int i=foodSelect.getSelectedIndex();double val=HealthCalculations.calorieEstimate(kcal[i],((Number)grams.getValue()).doubleValue());calorieResult.setText(String.format(new Locale("tr","TR"),"Tahmini enerji: %.0f kcal",val));});p.add(food);p.add(Box.createVerticalStrut(12));
        KartPanelTasarimi note=card();note.setLayout(new GridLayout(0,1,6,6));note.setPreferredSize(new Dimension(900,160));note.add(label("Genel sağlık hatırlatmaları",15,true));note.add(label("💧  Su: Sıvı ihtiyacı sağlık durumu, beslenme, iklim ve aktiviteye göre değişir.",12,false));note.add(label("🚶  Hareket: Sağlık durumunuza uygunsa düzenli ve kademeli hareket hedefleyin.",12,false));note.add(label("🌙  Uyku: Yaşa göre genel uyku aralığı hesaplama sonucunda gösterilir.",12,false));JLabel disclaimer=label("Bu ekran genel bilgilendirmedir; tıbbi teşhis veya kişiye özel diyet reçetesi değildir.",10,false);disclaimer.setForeground(Tema.mercan());note.add(disclaimer);p.add(note);
        calc.addActionListener(e->{try{int a=((Number)age.getValue()).intValue();double h=Double.parseDouble(height.getText().replace(',','.')),w=Double.parseDouble(weight.getText().replace(',','.'));if(h<=0||w<=0)throw new IllegalArgumentException("Boy ve kilo sıfırdan büyük olmalıdır.");double bmi=HealthCalculations.bmi(h,w);double litres=HealthCalculations.waterLitres(w,activity.getSelectedIndex()==2?1.15:activity.getSelectedIndex()==1?1.05:1.0);String steps=HealthCalculations.stepsGoal(activity.getSelectedIndex());StringBuilder b=new StringBuilder();b.append(String.format(new Locale("tr","TR"),"VKİ (yaklaşık): %.1f%n",bmi));if(water.isSelected())b.append(String.format(new Locale("tr","TR"),"Yaklaşık su hedefi: %.1f L/gün%n",litres));b.append("Hareket hedefi: ").append(walk.isSelected()?"en az 30 dakika yürüyüş · ":"").append(steps).append("\n");b.append("Uyku önerisi: ").append(HealthCalculations.sleepGoal(a)).append("\n");b.append("Cinsiyet seçimi: ").append(female.isSelected()?"Kadın":"Erkek").append("\n");b.append("Küçük adımlarla ilerleyin; kronik hastalık veya sıvı kısıtlaması varsa sağlık profesyoneline danışın.");output.setText(b.toString());}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Bilgi",JOptionPane.WARNING_MESSAGE);}});
        return p;
    }

    private JPanel managementPage(){JPanel p=pageBase("Klinik Yönetimi","Poliklinik ve hekim kayıtlarını yönetim yetkisiyle düzenleyin.");JPanel row=new JPanel(new GridLayout(1,2,14,14));row.setOpaque(false);KartPanelTasarimi dep=card();dep.setLayout(new BoxLayout(dep,BoxLayout.Y_AXIS));dep.add(label("Yeni Poliklinik",16,true));JTextField dn=field(18),loc=field(18),cap=field(8);cap.setText("24");dep.add(formField("Poliklinik Adı",dn));dep.add(Box.createVerticalStrut(8));dep.add(formField("Konum",loc));dep.add(Box.createVerticalStrut(8));dep.add(formField("Günlük Kapasite",cap));JButton addDep=primary("Poliklinik Ekle");addDep.addActionListener(e->{try{if(preview)throw new IllegalStateException("Önizleme modunda yönetim kaydı eklenemez.");db.addDepartment(dn.getText(),loc.getText(),Integer.parseInt(cap.getText()));JOptionPane.showMessageDialog(this,"Poliklinik kaydedildi.");showPage("management");}catch(Exception ex){error("Poliklinik eklenemedi",ex);}});dep.add(Box.createVerticalStrut(12));dep.add(addDep);row.add(dep);
        KartPanelTasarimi doc=card();doc.setLayout(new BoxLayout(doc,BoxLayout.Y_AXIS));doc.add(label("Yeni Doktor",16,true));JComboBox<Secenek> departments=new JComboBox<>();try{for(Map<String,Object> d:getRows("departments",""))departments.addItem(new Secenek(intVal(d,"id"),str(d,"ad")));}catch(Exception ignored){}JComboBox<String> title=new JComboBox<>(new String[]{"Uzm. Dr.","Doç. Dr.","Prof. Dr.","Op. Dr.","Uzm. Dyt.","Dyt."});JTextField name=field(18);doc.add(formField("Poliklinik",departments));doc.add(Box.createVerticalStrut(8));doc.add(formField("Unvan",title));doc.add(Box.createVerticalStrut(8));doc.add(formField("Ad Soyad",name));JButton addDoc=primary("Doktor Ekle");addDoc.addActionListener(e->{try{if(preview)throw new IllegalStateException("Önizleme modunda yönetim kaydı eklenemez.");Secenek d=(Secenek)departments.getSelectedItem();db.addDoctor(d.id(),String.valueOf(title.getSelectedItem()),name.getText());JOptionPane.showMessageDialog(this,"Doktor kaydedildi. Fotoğraf eşlemesi yönetimden atanabilir; yeni doktor için otomatik tekrar fotoğraf kullanılmaz.");showPage("management");}catch(Exception ex){error("Doktor eklenemedi",ex);}});doc.add(Box.createVerticalStrut(12));doc.add(addDoc);row.add(doc);KartPanelTasarimi occupancy=card();occupancy.setLayout(new BoxLayout(occupancy,BoxLayout.Y_AXIS));occupancy.add(label("Klinik Yoğunluğu Simülatörü",16,true));occupancy.add(Box.createVerticalStrut(9));JLabel percent=label("Planlanan yoğunluk: %65",13,true);JSlider slider=new JSlider(0,100,65);slider.setOpaque(false);JProgressBar progress=new JProgressBar(0,100);progress.setValue(65);progress.setStringPainted(true);progress.setString("%65");slider.addChangeListener(e->{int value=slider.getValue();progress.setValue(value);progress.setString("%"+value);percent.setText("Planlanan yoğunluk: %"+value);});occupancy.add(percent);occupancy.add(slider);occupancy.add(progress);occupancy.add(Box.createVerticalStrut(7));occupancy.add(label("Eğitim amaçlı kapasite simülasyonudur; gerçek doluluk verisi değildir.",10,false));row.add(occupancy);p.add(row);return p;}

    private JPanel healthHistoryPage(){
        JPanel p=pageBase("Sağlık Geçmişim","Hastane ziyaretleri, doktor görüşmeleri ve geçmiş tahlilleriniz tek bir zaman çizelgesinde.");
        JPanel banner=card();banner.setLayout(new BorderLayout(12,0));banner.add(label("DİJİTAL SAĞLIK DOSYASI",17,true),BorderLayout.NORTH);banner.add(label("Her kayıt ilgili muayene, hekim ve tarih ile ilişkilendirilir. Erişim rol ve izinlerle sınırlandırılır.",11,false),BorderLayout.CENTER);p.add(banner);p.add(Box.createVerticalStrut(12));
        boolean livePatient=db!=null&&!preview&&session.isPatient()&&session.patientId()!=null;
        if(livePatient){
            try{
                List<Map<String,Object>> visits=db.patientVisits(session.patientId());
                List<Map<String,Object>> labs=db.patientLabs(session.patientId());
                JPanel metrics=new JPanel(responsiveGrid(160,3,9,9));metrics.setOpaque(false);
                metrics.add(kpi("HASTANE ZİYARETİ",String.valueOf(visits.size()),"Veritabanındaki kayıt",Tema.turkuaz(),"Z"));
                metrics.add(kpi("TAHLİL KAYDI",String.valueOf(labs.size()),"Veritabanındaki sonuç",Tema.mavi(),"LB"));
                metrics.add(kpi("SAĞLIK DOSYASI","Aktif","Kişisel hasta kaydı",Tema.mor(),"SD"));p.add(metrics);p.add(Box.createVerticalStrut(12));
                KartPanelTasarimi timeline=card();timeline.setLayout(new BoxLayout(timeline,BoxLayout.Y_AXIS));timeline.add(label("Hastane Ziyaretleriniz",17,true));
                if(visits.isEmpty())timeline.add(label("Henüz tamamlanmış hastane ziyareti kaydı bulunmuyor.",11,false));
                for(Map<String,Object> v:visits){JPanel item=new JPanel(new BorderLayout(10,4));item.setOpaque(false);JLabel dot=label("●",18,true);dot.setForeground(Tema.turkuaz());item.add(dot,BorderLayout.WEST);JPanel txt=new JPanel();txt.setOpaque(false);txt.setLayout(new BoxLayout(txt,BoxLayout.Y_AXIS));txt.add(label(str(v,"tarih")+" · "+str(v,"poliklinik"),13,true));txt.add(label(str(v,"doktor")+" · Tanı/değerlendirme: "+str(v,"tani"),11,false));txt.add(label("Durum: "+str(v,"durum"),10,false));item.add(txt,BorderLayout.CENTER);item.setBorder(new EmptyBorder(8,2,8,2));timeline.add(item);timeline.add(new JSeparator());}
                p.add(timeline);p.add(Box.createVerticalStrut(10));
                KartPanelTasarimi labCard=card();labCard.setLayout(new BoxLayout(labCard,BoxLayout.Y_AXIS));labCard.add(label("Geçmiş Tahlilleriniz",17,true));
                if(labs.isEmpty())labCard.add(label("Henüz kayıtlı tahlil bulunmuyor.",11,false));
                else {DefaultTableModel lm=tableModel("TARİH","TAHLİL","SONUÇ","REFERANS","DURUM");for(Map<String,Object> l:labs)lm.addRow(new Object[]{str(l,"tarih"),str(l,"tahlil_adi"),str(l,"sonuc_degeri")+" "+str(l,"birim"),str(l,"referans_araligi"),str(l,"durum")});labCard.add(new JScrollPane(table(lm)));}
                p.add(labCard);
            }catch(Exception ex){p.add(label("Sağlık geçmişi okunamadı: "+ex.getMessage(),11,false));}
        }else{
            JPanel metrics=new JPanel(responsiveGrid(160,4,9,9));metrics.setOpaque(false);metrics.add(kpi("HASTANE ZİYARETİ","8","Ziyaret kaydı",Tema.turkuaz(),"Z"));metrics.add(kpi("DOKTOR GÖRÜŞMESİ","5","Görüşme kaydı",Tema.mavi(),"DR"));metrics.add(kpi("TAHLİL KAYDI","14","Laboratuvar",Tema.mor(),"LB"));metrics.add(kpi("RAPOR","3","Rapor kaydı",Tema.mercan(),"RP"));p.add(metrics);p.add(Box.createVerticalStrut(12));
            KartPanelTasarimi timeline=card();timeline.setLayout(new BoxLayout(timeline,BoxLayout.Y_AXIS));timeline.add(label("Sağlık Zaman Çizelgesi",17,true));timeline.add(Box.createVerticalStrut(10));String[][] rows={{"12.11.2026 · Dahiliye","Uzm. Dr. Elif Kaya · Tam kan sayımı ve biyokimya istendi.","Tahlil sonuçları mevcut"},{"24.10.2026 · Dermatoloji","Uzm. Dr. Seda Ergin · Cilt muayenesi ve kontrol planı.","Muayene tamamlandı"},{"08.09.2026 · Dahiliye","Uzm. Dr. Can Arslan · Önceki laboratuvar sonuçları değerlendirildi.","Muayene tamamlandı"}};for(String[] r:rows){JPanel item=new JPanel(new BorderLayout(10,4));item.setOpaque(false);JLabel dot=label("●",18,true);dot.setForeground(Tema.turkuaz());item.add(dot,BorderLayout.WEST);JPanel txt=new JPanel();txt.setOpaque(false);txt.setLayout(new BoxLayout(txt,BoxLayout.Y_AXIS));txt.add(label(r[0],13,true));txt.add(label(r[1],11,false));JLabel status=label(r[2],10,true);status.setForeground(Tema.yesil());txt.add(status);item.add(txt,BorderLayout.CENTER);item.setBorder(new EmptyBorder(9,2,9,2));timeline.add(item);timeline.add(new JSeparator());}p.add(timeline);
            p.add(Box.createVerticalStrut(10));JLabel note=label("Sağlık geçmişi, hasta kayıtlarıyla ilişkilendirilerek görüntülenir.",10,false);note.setForeground(muted());p.add(note);
        }
        return p;
    }
    private JPanel chiefPhysicianPage(){
        JPanel p=pageBase("Başhekimlik","Klinik yönetimi, kalite süreçleri ve hasta güvenliği koordinasyonuna ilişkin yönetim profili.");
        KartPanelTasarimi hero=card();hero.setLayout(new BorderLayout(16,0));hero.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(12,12,12,12)));
        JLabel clinicPhoto=new JLabel(loadImage("assets/departments/cardiology.jpg",310,190));clinicPhoto.setPreferredSize(new Dimension(310,190));hero.add(clinicPhoto,BorderLayout.WEST);
        JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));
        JLabel badge=label("BAŞHEKİMLİK",10,true);badge.setForeground(Tema.mor());
        copy.add(badge);copy.add(Box.createVerticalStrut(7));copy.add(label("Prof. Dr. Aylin Demir",22,true));copy.add(Box.createVerticalStrut(5));
        copy.add(label("Kardiyoloji Uzmanı · Klinik yönetim profili",12,true));copy.add(Box.createVerticalStrut(9));
        JTextArea desc=new JTextArea("Başhekimlik; klinik hizmetlerin koordinasyonu, hasta güvenliği kültürü, kalite standartları, ekipler arası iletişim ve hizmet süreçlerinin sürekli iyileştirilmesi başlıklarında görev alır.");desc.setFont(F);desc.setForeground(muted());desc.setOpaque(false);desc.setEditable(false);desc.setFocusable(false);desc.setLineWrap(true);desc.setWrapStyleWord(true);desc.setBorder(null);desc.setRows(4);copy.add(desc);copy.add(Box.createVerticalStrut(8));
        hero.add(copy,BorderLayout.CENTER);p.add(hero);p.add(Box.createVerticalStrut(13));
        JPanel responsibilities=new JPanel(responsiveGrid(220,3,10,10));responsibilities.setOpaque(false);
        responsibilities.add(kpi("KLİNİK KALİTE","01","Süreç ve standartların izlenmesi",Tema.mavi(),"Q"));responsibilities.add(kpi("HASTA GÜVENLİĞİ","02","Risk ve güvenlik süreçleri",Tema.mercan(),"HS"));responsibilities.add(kpi("EKİP KOORDİNASYONU","03","Bölümler arası iletişim",Tema.turkuaz(),"EK"));p.add(responsibilities);p.add(Box.createVerticalStrut(12));
        KartPanelTasarimi actions=card();actions.setLayout(new FlowLayout(FlowLayout.LEFT,8,4));JButton doctors=secondary("Doktor Kadrosunu Gör");doctors.addActionListener(e->showPage("doctors"));JButton departments=secondary("Poliklinikleri Gör");departments.addActionListener(e->showPage("departments"));JButton contact=primary("Klinik İletişim");contact.addActionListener(e->showPage("contact"));actions.add(doctors);actions.add(departments);actions.add(contact);p.add(actions);return p;
    }

    private JPanel doctorProfilesPage(){
        JPanel p=pageBase("Doktor Uzmanlık Profilleri","Uzmanlık alanları, eğitim, mesleki başarılar ve doğrulanmış doktor profilleri.");
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT));filters.setOpaque(false);JTextField q=field(22);q.setToolTipText("Doktor veya uzmanlık ara");JComboBox<String> dept=new JComboBox<>(new String[]{"Tüm uzmanlıklar","Kardiyoloji","Dahiliye","Dermatoloji","Nöroloji","Ortopedi","Göz Hastalıkları"});filters.add(q);filters.add(dept);p.add(filters);
        String[][] data={{"Uzm. Dr. Elif Demir","Kardiyoloji","Kalp ve damar hastalıkları","Tıp Fakültesi · Uzmanlık eğitimi","Bilimsel kongre katılımı"},{"Uzm. Dr. Can Arslan","Dahiliye","İç hastalıkları ve metabolik sağlık","Tıp Fakültesi · Uzmanlık eğitimi","Akademik yayın kaydı"},{"Uzm. Dr. Seda Ergin","Dermatoloji","Cilt, saç ve tırnak sağlığı","Tıp Fakültesi · Uzmanlık eğitimi","Mesleki eğitimler"},{"Uzm. Dr. Derya Kılıç","Nöroloji","Sinir sistemi hastalıkları","Tıp Fakültesi · Uzmanlık eğitimi","Kongre ve sempozyum"}};
        JPanel cards=new JPanel(responsiveGrid(260,3,12,12));cards.setOpaque(false);for(String[] d:data){KartPanelTasarimi c=card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));JLabel name=label(d[0],15,true);name.setForeground(Tema.turkuaz());c.add(name);c.add(Box.createVerticalStrut(4));c.add(label(d[1],12,true));c.add(Box.createVerticalStrut(6));c.add(label(d[2],11,false));c.add(Box.createVerticalStrut(5));c.add(label(d[3],10,false));c.add(Box.createVerticalStrut(5));c.add(label("Başarılar: "+d[4],10,false));c.add(Box.createVerticalStrut(8));JButton detail=secondary("Profil ayrıntıları");detail.addActionListener(e->JOptionPane.showMessageDialog(this,d[0]+"\nUzmanlık: "+d[1]+"\nAlan: "+d[2]+"\n\nEğitim ve başarı kayıtları yönetici onayından sonra yayımlanmalıdır. Bu bilgiler kurum tarafından doğrulanarak yayımlanmalıdır."));c.add(detail);cards.add(c);}p.add(cards);p.add(Box.createVerticalStrut(10));JLabel disclaimer=label("Hekim özgeçmişleri ve uzmanlık bilgileri kurum tarafından doğrulanarak yayımlanmalıdır.",10,false);disclaimer.setForeground(muted());p.add(disclaimer);return p;
    }
    private JPanel reviewsPage(){JPanel p=pageBase("Hasta Değerlendirmeleri","Yalnızca tamamlanmış ve doğrulanmış ziyaretlerle ilişkilendirilen değerlendirmeler yayımlanmalıdır.");String[][] r={{"★★★★★","Muayene süreci açıklayıcı ve ilgiliydi.","Dr. Elif Demir · Kardiyoloji"},{"★★★★☆","Randevu süreci düzenli ilerledi.","Doç. Dr. Kerem Arslan · Dahiliye"},{"★★★★★","Sorularım anlaşılır şekilde yanıtlandı.","Uzm. Dr. Seda Ergin · Dermatoloji"}};for(String[] x:r){KartPanelTasarimi c=card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));JLabel stars=label(x[0],17,true);stars.setForeground(Tema.amber());c.add(stars);c.add(Box.createVerticalStrut(5));c.add(label("“"+x[1]+"”",12,false));JLabel by=label(x[2],10,false);by.setForeground(muted());c.add(by);p.add(c);p.add(Box.createVerticalStrut(8));}p.add(label("Değerlendirmeler hekim ve hizmet deneyimini yansıtır; tedavi sonucu garantisi olarak yorumlanmamalıdır.",10,false));return p;}
    private JPanel knowledgePage(String title,String subtitle,String kind){
        JPanel p=pageBase(title,subtitle);
        String heroImage=switch(kind){case "news"->"assets/brand/vitacore-clinic-exterior.png";case "dermo"->"assets/brand/dermo-editorial-hero.png";case "medicine"->"assets/brand/medicine-stilllife.png";default->"assets/departments/nutrition.jpg";};
        KartPanelTasarimi hero=card();hero.setLayout(new BorderLayout(14,0));hero.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(10,12,10,12)));
        JLabel heroPhoto=new JLabel(loadImage(heroImage,250,126));heroPhoto.setPreferredSize(new Dimension(250,126));hero.add(heroPhoto,BorderLayout.WEST);
        JPanel heroCopy=new JPanel();heroCopy.setOpaque(false);heroCopy.setLayout(new BoxLayout(heroCopy,BoxLayout.Y_AXIS));
        JLabel heroTitle=label(switch(kind){case "news"->"Global Sağlık ve Güvenilir Kaynaklar";case "dermo"->"Dermokozmetik ve Cilt Sağlığı";case "medicine"->"İlaç Bilgisi ve Hasta Güvenliği";default->"Vitamin, Mineral ve Sağlıklı Beslenme";},17,true);
        JLabel heroDesc=label(switch(kind){case "news"->"WHO · T.C. Sağlık Bakanlığı · TİTCK · Bilimsel yayınlar";case "dermo"->"Cilt tipleri · Aktif içerikler · Rutinler · Güneş koruması";case "medicine"->"Etken madde · Prospektüs · Alerji uyarısı · Güvenli kullanım";default->"Vitaminler · Mineraller · Beslenme · Güvenilir bilgi kaynakları";},11,false);heroDesc.setForeground(muted());
        heroCopy.add(heroTitle);heroCopy.add(Box.createVerticalStrut(7));heroCopy.add(heroDesc);heroCopy.add(Box.createVerticalStrut(7));
        hero.add(heroCopy,BorderLayout.CENTER);p.add(hero);p.add(Box.createVerticalStrut(12));

        JTextField search=field(28);search.setToolTipText("Başlık veya içerik ara");
        JPanel searchRow=new JPanel(new BorderLayout(8,0));searchRow.setOpaque(false);searchRow.add(label("Konu ara",11,true),BorderLayout.WEST);searchRow.add(search,BorderLayout.CENTER);p.add(searchRow);p.add(Box.createVerticalStrut(8));

        String[][] rows=switch(kind){
            case "news"->new String[][]{
                {"Dünya Sağlık Örgütü (WHO)","Küresel sağlık gündemi, kampanyalar, teknik rehberler ve halk sağlığı öncelikleri.","who.int","assets/brand/vitacore-clinic-exterior.png","Küresel gündem","WHO, ülkelerin sağlık sistemlerini güçlendirmeye yönelik rehberler, kampanyalar ve teknik yayınlar sunar. Bu kartta güncel duyuru başlıkları için resmî WHO sayfasına yönlendirme bulunur.","İçerik bilgilendirme amaçlıdır; yerel sağlık otoritelerinin güncel duyuruları ayrıca takip edilmelidir."},
                {"T.C. Sağlık Bakanlığı","Türkiye'deki koruyucu sağlık duyuruları, aşı bilgilendirmeleri ve halk sağlığı çalışmaları.","saglik.gov.tr","assets/departments/internal.jpg","Türkiye gündemi","Bakanlığın resmî duyuruları; koruyucu sağlık, hastalıkların önlenmesi, sağlık hizmetleri ve toplum bilgilendirmesi başlıklarını kapsar.","Tarih ve duyuru kapsamını resmî sayfadan kontrol edin."},
                {"TİTCK – İlaç Güvenliği","KÜB / Kullanma Talimatı, ilaç güvenliliği ve geri çekme duyuruları.","titck.gov.tr","assets/brand/medicine-stilllife.png","İlaç güvenliği","Türkiye İlaç ve Tıbbi Cihaz Kurumu; ilaçların ruhsatlandırılması, güvenlilik duyuruları ve ürün bilgileriyle ilgili resmî kaynaktır.","İlaç değişikliği veya doz kararı yalnızca sağlık profesyoneli tarafından verilmelidir."},
                {"Bilimsel Gelişmeler","Hakemli yayınlar, sistematik derlemeler ve klinik araştırma özetleri.","PubMed / yayıncılar","assets/departments/consultation.jpg","Bilimsel yayın","PubMed, biyomedikal literatüre erişim sağlayan bir bibliyografik veri tabanıdır. Yayınların yöntem ve kanıt düzeyi birlikte değerlendirilmelidir.","Tek bir araştırma, tek başına klinik öneri veya tedavi standardı anlamına gelmez."}
            };
            case "medicine"->new String[][]{
                {"Etken Madde Sözlüğü","İlaçların etken maddeleri, farmakolojik grupları ve temel kullanım alanları.","Bilgilendirme","assets/brand/medicine-safety-feature.png","Temel bilgiler","Etken madde, ilacın farmakolojik etkisinden sorumlu bileşendir. Aynı etken madde farklı ticari adlarla bulunabilir; doz ve formülasyonlar farklı olabilir.","Bu sözlük reçete veya kişisel ilaç seçimi önermez."},
                {"Prospektüs ve Kullanım Bilgisi","Onaylı ürün bilgisi, kullanım talimatı, uyarılar ve saklama koşulları.","Resmî ürün bilgisi","assets/brand/medicine-stilllife.png","Ürün bilgisi","Kullanma talimatı; ilacın onaylı kullanım alanı, uygulama şekli, uyarılar, yan etkiler ve saklama koşullarını içerir. Güncel belge için resmî ürün bilgisi kullanılmalıdır.","İnternetteki eski veya farklı ülkeye ait prospektüsler güncel ürünle eşleşmeyebilir."},
                {"Alerji ve İlaç Güvenliği","Hasta alerji kaydı, etken madde ve olası çapraz reaksiyonlar birlikte değerlendirilmelidir.","Hekim / eczacı değerlendirmesi","assets/departments/internal.jpg","Hasta güvenliği","İlaç alerjisi şüphesinde reaksiyonun adı, zamanı, belirtileri ve şiddeti sağlık kaydına işlenmelidir. Reçete öncesinde sağlık profesyoneli bu bilgiyi kontrol etmelidir.","Nefes darlığı, dil/boğaz şişmesi veya bayılma gibi ağır belirtilerde acil yardım gerekir."},
                {"İlaç Etkileşimleri","Birden fazla ilaç, takviye veya bitkisel ürünün birlikte kullanımında etkileşim olasılığı.","Profesyonel değerlendirme","assets/brand/medicine-safety-feature.png","Etkileşim kontrolü","Etkileşim; bir ürünün diğerinin etkisini, kandaki düzeyini veya yan etki olasılığını değiştirmesidir. Reçeteli, reçetesiz ve bitkisel ürünlerin tamamı birlikte değerlendirilmelidir.","İlaçları kendi kendinize kesmeyin veya dozlarını değiştirmeyin."},
                {"Yan Etkiler ve Bildirim","Beklenmeyen etkileri tanıma, kayıt altına alma ve sağlık profesyoneline bildirme.","İlaç güvenliği","assets/departments/internal.jpg","Hasta güvenliği","İlaç kullanımı sırasında ortaya çıkan yeni belirti, şiddeti, başlama zamanı ve kullanılan ürün bilgisiyle birlikte değerlendirilmelidir. Şüpheli yan etkiler hekim veya eczacıya bildirilmelidir.","Ciddi alerjik reaksiyon, solunum güçlüğü veya bilinç değişikliğinde acil yardım alın."},
                {"Antibiyotiklerin Doğru Kullanımı","Antibiyotiklerin yalnızca uygun klinik değerlendirme ve reçete ile kullanılması.","Akılcı ilaç kullanımı","assets/brand/medicine-stilllife.png","İlaç güvenliği","Antibiyotikler bakteriyel enfeksiyonlarda belirli koşullarda kullanılır; soğuk algınlığı gibi viral enfeksiyonlarda etkili değildir. Uygun ilaç, doz ve süre hekim tarafından belirlenir.","Başkasına ait antibiyotiği kullanmayın; tedaviyi hekiminizle görüşmeden değiştirmeyin."}
            };
            case "dermo"->new String[][]{
                {"Cilt Tipleri","Kuru, yağlı, karma ve hassas cilt özellikleri; günlük bakım yaklaşımını etkileyen temel farklar.","Cilt analizi","assets/brand/dermo-editorial-hero.png","Cilt temelleri","Kuru ciltte gerginlik ve pullanma; yağlı ciltte parlama; karma ciltte bölgesel farklılık; hassas ciltte yanma, batma veya kızarıklık görülebilir. Cilt tipi mevsim, yaş ve kullanılan ürünlerle değişebilir.","Belirgin, kalıcı veya yeni başlayan kızarıklık, kaşıntı ve lezyonlarda dermatoloji değerlendirmesi alın."},
                {"Niasinamid","Cilt bakımında kullanılan B3 vitamini türevi; bariyer ve ton görünümü hakkında genel bilgi.","İçerik sözlüğü","assets/brand/dermo-clinic-feature.png","Aktif içerik","Niasinamid kozmetik formüllerde farklı konsantrasyonlarda bulunabilir. Ürün formülü, diğer içerikler ve kişinin toleransı deneyimi etkiler. Önce küçük bir alanda deneme yapılması tahriş riskini fark etmeye yardımcı olabilir.","Yanma veya tahriş gelişirse ürünü bırakıp sağlık profesyoneline danışın."},
                {"Hyalüronik Asit","Nem tutucu içerik; nemlendirici formüllerde cildin daha dolgun ve nemli görünmesini desteklemek amacıyla kullanılır.","İçerik sözlüğü","assets/departments/dermatology.jpg","Nemlendirme","Hyalüronik asit su tutabilen bir moleküldür ve serum, krem gibi farklı ürün formlarında bulunur. Nemlendirici bakım genellikle cilt bariyerini destekleyen uygun bir kremle birlikte planlanır.","Tek başına bir cilt hastalığını tedavi etmez."},
                {"Retinoidler","Retinol ve benzeri içerikler; tolerans, ürün seçimi ve kullanım uyarıları.","Dermatoloji","assets/brand/home-consultation.png","Aktif içerik","Retinoid içeren kozmetik ürünler ciltte kuruluk, kızarıklık ve hassasiyet oluşturabilir. Ürün seçimi ve kullanım sıklığı kişinin cilt durumuna göre değişir; dermatoloji uzmanı önerisi önemlidir.","Gebelikte veya gebelik planında retinoid kullanımı konusunda hekim görüşü alın; tahriş gelişirse kullanımı durdurun."},
                {"Sabah ve Akşam Rutinleri","Temizleme, nemlendirme ve gündüz güneşten korunma adımlarını düzenleme.","Bakım rutini","assets/departments/consultation.jpg","Günlük bakım","Basit bir rutin genellikle nazik temizleme ve cilt tipine uygun nemlendirme adımlarından oluşur. Gündüz geniş spektrumlu güneş koruyucu kullanımı temel koruyucu bakım adımlarındandır.","Yeni ürünleri aynı anda rutine eklemek tahrişin kaynağını anlamayı zorlaştırabilir."},
                {"Güneş Koruyucular","SPF, geniş spektrum koruma, ürün miktarı ve dış ortamda yenileme ilkeleri.","Koruyucu bakım","assets/brand/dermo-clinic-feature.png","Güneşten korunma","Güneş koruyucular UVA ve UVB ışınlarına karşı koruma sağlamak üzere formüle edilir. Geniş spektrum ibaresi ve SPF değeri ürün etiketinden kontrol edilmelidir. Şapka, gölge ve uygun giysi de korunmanın parçasıdır.","Ürün etiketindeki uygulama ve yenileme talimatlarına uyun; hiçbir güneş koruyucu tam koruma sağlamaz."},
                {"Seramidler ve Cilt Bariyeri","Cilt bariyerini destekleyen nemlendirici içerikler ve bakım yaklaşımı.","Nemlendirme","assets/brand/dermo-editorial-hero.png","Bariyer bakımı","Seramidler cildin doğal bariyer yapısında bulunan lipitlerdir. Seramid içeren nemlendiriciler kuruluk hissini azaltmaya ve bariyer bakımına yardımcı olmak amacıyla formüle edilir. Temizleyici ve nemlendirici seçimi cilt toleransına göre yapılmalıdır.","Egzama veya kalıcı bariyer sorunlarında dermatoloji uzmanına danışın."},
                {"Salisilik Asit","Gözenek görünümü ve yağlı cilt bakımında kullanılan BHA içerik hakkında genel bilgi.","Aktif içerik","assets/departments/dermatology.jpg","Aktif içerik","Salisilik asit bazı temizleyici ve bakım ürünlerinde kullanılan beta hidroksi asittir. Ürünün formülü ve kullanım sıklığı tahriş riskini etkiler. Birden fazla aktif içeriği aynı rutine eklerken dikkatli olunmalıdır.","Aşırı kuruluk, yanma veya tahriş gelişirse kullanımı durdurun ve uzman görüşü alın."}
            };
            default->new String[][]{
                {"D Vitamini","Kemik ve kas fonksiyonlarıyla ilişkili; ölçüm ve eksiklik değerlendirmesi hekim tarafından yapılır.","Vitamin","assets/brand/vitamin-nutrition-feature.png","Vitaminler","D vitamini kalsiyum emilimi ve kemik sağlığında rol oynar. Gereksinim; yaş, sağlık durumu, beslenme ve güneş maruziyeti gibi etkenlere göre değişir.","Yüksek doz takviye zararlı olabilir; ölçüm ve doz kararı hekim tarafından değerlendirilmelidir."},
                {"B12 Vitamini","Sinir sistemi ve kan hücrelerinin normal işlevleri için gerekli bir vitamindir.","Vitamin","assets/departments/internal.jpg","Vitaminler","B12 vitamini sinir sistemi ve kırmızı kan hücresi oluşumunda rol oynar. Eksiklik; beslenme biçimi, emilim sorunları ve bazı ilaçlarla ilişkili olabilir.","Uyuşma, denge sorunu veya kansızlık şüphesinde tetkik ve değerlendirme gerekir."},
                {"Demir","Hemoglobin üretimi ve oksijen taşınmasında görev alan temel mineraldir.","Mineral","assets/departments/nutrition.jpg","Mineraller","Demir, hemoglobinin önemli bileşenidir. Demir eksikliği değerlendirmesinde kan sayımı ve uygun demir parametreleri birlikte ele alınır.","Demir takviyesi gereksiz alındığında zararlı olabilir; laboratuvar ve hekim değerlendirmesi olmadan başlanmamalıdır."},
                {"Magnezyum","Kas ve sinir fonksiyonları ile enerji metabolizmasında rol alan mineraldir.","Mineral","assets/departments/nutrition.jpg","Mineraller","Magnezyum birçok hücresel süreçte görev alır ve farklı besinlerde bulunur. Takviye gereksinimi kişinin beslenme ve sağlık durumuna bağlıdır.","Böbrek hastalığı olanlar ve düzenli ilaç kullananlar takviye öncesi sağlık profesyoneline danışmalıdır."},
                {"Omega-3","Balık ve bazı bitkisel kaynaklarda bulunan çoklu doymamış yağ asitleri hakkında bilgi.","Beslenme","assets/brand/vitamin-nutrition-feature.png","Beslenme","Omega-3 ailesindeki yağ asitleri beslenmede yer alır. Balık, ceviz ve bazı tohumlar farklı omega-3 türlerini içerir; ürünler ve miktarlar birbirinden farklıdır.","Kan sulandırıcı kullananlar veya ameliyat planı olanlar takviye kullanmadan önce hekimlerine danışmalıdır."},
                {"Folat (B9)","Hücre bölünmesi ve normal kan hücresi oluşumunda görev alan B grubu vitamini.","Vitamin","assets/departments/womens-health.jpg","Vitaminler","Folat yeşil yapraklı sebzeler, baklagiller ve bazı zenginleştirilmiş besinlerde bulunur. Gebelik planlayan kişilerde folat gereksinimi özel önem taşır; destek ihtiyacı sağlık profesyoneli tarafından değerlendirilmelidir.","Gebelik planında folik asit desteğinin zamanı ve miktarı için hekim görüşü alın."},
                {"Kalsiyum","Kemik ve diş yapısında, kas kasılması ve sinir iletiminde rol alan mineral.","Mineral","assets/departments/nutrition.jpg","Mineraller","Kalsiyum süt ürünleri, bazı yeşil sebzeler ve zenginleştirilmiş besinlerden alınabilir. Gereksinim yaşa ve sağlık durumuna göre değişir; beslenme kaynakları öncelikle değerlendirilir.","Böbrek taşı veya böbrek hastalığı öyküsünde takviye kararı hekimle verilmelidir."},
                {"Çinko","Bağışıklık sistemi ve yara iyileşmesi dahil birçok biyolojik süreçte görev alan mineral.","Mineral","assets/departments/pediatrics.jpg","Mineraller","Çinko et, deniz ürünleri, baklagiller, kuruyemiş ve tam tahıllarda bulunur. Uzun süre yüksek doz çinko alımı bakır dengesini etkileyebilir.","Yüksek doz ve uzun süreli takviyeler sağlık profesyoneli önerisi olmadan kullanılmamalıdır."}
            };
        };

        String[] categories;
        if(kind.equals("dermo"))categories=new String[]{"Tümü","Cilt temelleri","Aktif içerik","Nemlendirme","Bakım rutini","Koruyucu bakım"};
        else if(kind.equals("supplement"))categories=new String[]{"Tümü","Vitaminler","Mineraller","Beslenme"};
        else if(kind.equals("medicine"))categories=new String[]{"Tümü","Temel bilgiler","Ürün bilgisi","Hasta güvenliği","Etkileşim kontrolü"};
        else categories=new String[]{"Tümü","Küresel gündem","Türkiye gündemi","İlaç güvenliği","Bilimsel yayın"};

        JPanel categoryBar=new JPanel(new FlowLayout(FlowLayout.LEFT,8,2));categoryBar.setOpaque(false);
        ButtonGroup group=new ButtonGroup();List<JRadioButton> radios=new ArrayList<>();
        for(String cat:categories){JRadioButton rb=new JRadioButton(cat);rb.setFont(new Font("Segoe UI",Font.BOLD,11));rb.setForeground(fg());rb.setOpaque(false);rb.setFocusPainted(false);rb.setSelected(cat.equals("Tümü"));group.add(rb);categoryBar.add(rb);radios.add(rb);}
        p.add(categoryBar);p.add(Box.createVerticalStrut(8));

        JPanel grid=new JPanel(responsiveGrid(350,2,10,10));grid.setOpaque(false);List<JPanel> cards=new ArrayList<>();
        for(String[] r:rows){
            KartPanelTasarimi c=card();c.setLayout(new BorderLayout(10,5));c.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(8,8,8,8)));
            JLabel photo=new JLabel(loadImage(r[3],132,104));photo.setPreferredSize(new Dimension(132,104));photo.setBorder(new LineBorder(Tema.kenarlik(),1,true));c.add(photo,BorderLayout.WEST);
            JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));
            JLabel heading=label(r[0],13,true);heading.setAlignmentX(Component.LEFT_ALIGNMENT);
            JTextArea desc=area(3);desc.setText(r[1]);desc.setFont(new Font("Segoe UI",Font.PLAIN,11));desc.setForeground(muted());desc.setOpaque(false);desc.setEditable(false);desc.setFocusable(false);desc.setBorder(new EmptyBorder(0,0,0,0));desc.setLineWrap(true);desc.setWrapStyleWord(true);desc.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel source=label("Kategori: "+r[4],10,false);source.setForeground(Tema.turkuaz());source.setAlignmentX(Component.LEFT_ALIGNMENT);
            copy.add(heading);copy.add(Box.createVerticalStrut(5));copy.add(desc);copy.add(Box.createVerticalStrut(6));copy.add(source);copy.add(Box.createVerticalStrut(8));
            JButton more=secondary("Ayrıntıyı Gör");more.setAlignmentX(Component.LEFT_ALIGNMENT);more.addActionListener(e->showKnowledgeDetail(kind,r));
            String sourceUrl=switch(kind){case "news"->r[2].contains("who.int")?"https://www.who.int/":r[2].contains("saglik.gov")?"https://www.saglik.gov.tr/":r[2].contains("titck")?"https://titck.gov.tr/duyuru":"https://pubmed.ncbi.nlm.nih.gov/";case "medicine"->"https://www.titck.gov.tr/faaliyetalanlari/ilac";case "dermo"->"https://www.aad.org/public/everyday-care/skin-care-basics";default->"https://ods.od.nih.gov/factsheets/list-VitaminsMinerals/";};
            JButton sourceButton=secondary("Kaynağı Aç");sourceButton.setAlignmentX(Component.LEFT_ALIGNMENT);sourceButton.addActionListener(e->openExternal(sourceUrl));
            JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));actions.setOpaque(false);actions.add(more);actions.add(sourceButton);copy.add(actions);
            c.add(copy,BorderLayout.CENTER);grid.add(c);cards.add(c);
        }
        Runnable filter=()->{
            String q=search.getText().trim().toLowerCase(new Locale("tr","TR"));
            String selected=radios.stream().filter(AbstractButton::isSelected).map(AbstractButton::getText).findFirst().orElse("Tümü");
            for(int i=0;i<cards.size();i++){
                String hay=(rows[i][0]+" "+rows[i][1]+" "+rows[i][2]+" "+rows[i][4]).toLowerCase(new Locale("tr","TR"));
                boolean textOk=q.isBlank()||hay.contains(q);
                boolean catOk=selected.equals("Tümü")||rows[i][4].equals(selected);
                cards.get(i).setVisible(textOk&&catOk);
            }
            grid.revalidate();grid.repaint();
        };
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter.run();}public void removeUpdate(DocumentEvent e){filter.run();}public void changedUpdate(DocumentEvent e){filter.run();}});
        for(JRadioButton rb:radios)rb.addActionListener(e->filter.run());
        p.add(grid);p.add(Box.createVerticalStrut(10));
        JLabel disclaimer=label( "İçerikler genel bilgilendirme amaçlıdır; kişisel tanı, tedavi, ilaç veya takviye önerisi değildir. Güncel ürün bilgileri için resmî kaynakları kontrol edin.",10,false);disclaimer.setForeground(muted());p.add(disclaimer);return p;
    }

    private void showKnowledgeDetail(String kind,String[] item){
        JDialog dialog=new JDialog(this,item[0]+" | VitaCore Sağlık Bilgi Merkezi",true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(12,12));root.setBackground(bg());root.setBorder(new EmptyBorder(16,16,16,16));
        JPanel hero=new JPanel(new BorderLayout(12,0));hero.setOpaque(false);
        JLabel photo=new JLabel(loadImage(item[3],190,145));photo.setPreferredSize(new Dimension(190,145));hero.add(photo,BorderLayout.WEST);
        JPanel heading=new JPanel();heading.setOpaque(false);heading.setLayout(new BoxLayout(heading,BoxLayout.Y_AXIS));
        JLabel title=label(item[0],19,true);title.setForeground(Tema.turkuaz());heading.add(title);heading.add(Box.createVerticalStrut(7));
        JLabel category=label(item[4]+"  ·  "+item[2],11,true);category.setForeground(Tema.mor());heading.add(category);
        JTextArea summary=area(4);summary.setText(item[1]);summary.setEditable(false);summary.setBackground(Tema.yuzey2());heading.add(Box.createVerticalStrut(8));heading.add(summary);
        hero.add(heading,BorderLayout.CENTER);root.add(hero,BorderLayout.NORTH);

        JPanel detail=card();detail.setLayout(new BoxLayout(detail,BoxLayout.Y_AXIS));
        JLabel detailTitle=label("Detaylı Bilgi",14,true);detailTitle.setForeground(Tema.turkuaz());detail.add(detailTitle);detail.add(Box.createVerticalStrut(6));
        JTextArea body=area(5);body.setText(item[5]);body.setEditable(false);body.setBackground(Tema.yuzey2());detail.add(body);detail.add(Box.createVerticalStrut(10));
        if(kind.equals("dermo") && item[0].equals("Cilt Tipleri")){
            JLabel chooserTitle=label("Cilt tipini seçerek kısa açıklamayı inceleyin",12,true);chooserTitle.setForeground(Tema.mor());detail.add(chooserTitle);
            JPanel skinChoices=new JPanel(new FlowLayout(FlowLayout.LEFT,8,2));skinChoices.setOpaque(false);ButtonGroup skinGroup=new ButtonGroup();
            String[][] skinInfo={{"Kuru","Gerginlik, pütürlü doku veya pullanma hissi görülebilir. Nazik temizleyici ve cilt bariyerini destekleyen nemlendirici tercihleri değerlendirilebilir."},{"Yağlı","Parlama ve belirgin sebum üretimi görülebilir. Cildi aşırı kurutmayan nazik temizleme ve hafif nemlendirme yaklaşımı önemlidir."},{"Karma","Yüzün bazı bölgeleri daha yağlı, bazı bölgeleri daha kuru olabilir. Bölgesel ihtiyaçlara göre dengeli ürün seçimi yapılabilir."},{"Hassas","Yanma, batma veya kızarıklık hissi görülebilir. Parfümsüz ve az bileşenli ürünler tercih edilebilir; kalıcı şikâyette dermatoloji görüşü alınmalıdır."}};
            for(String[] option:skinInfo){JRadioButton rb=new JRadioButton(option[0]);rb.setOpaque(false);rb.setForeground(fg());rb.setFont(new Font("Segoe UI",Font.BOLD,11));skinGroup.add(rb);skinChoices.add(rb);rb.addActionListener(e->body.setText(option[1]));if(option[0].equals("Kuru"))rb.setSelected(true);}
            detail.add(skinChoices);detail.add(Box.createVerticalStrut(8));
        }
        if(kind.equals("dermo")){
            JCheckBox sunReminder=new JCheckBox("Güneşten korunma hatırlatıcısını göster");sunReminder.setOpaque(false);sunReminder.setForeground(fg());
            JLabel sunNote=label("Gündüz geniş spektrumlu güneş koruyucu kullanımı ve ürün etiketindeki yenileme talimatlarına uyulması önerilir.",10,false);sunNote.setForeground(muted());sunNote.setVisible(false);
            sunReminder.addActionListener(e->sunNote.setVisible(sunReminder.isSelected()));detail.add(sunReminder);detail.add(sunNote);detail.add(Box.createVerticalStrut(8));
        }
        JLabel cautionTitle=label("Dikkat edilmesi gerekenler",13,true);cautionTitle.setForeground(Tema.mercan());detail.add(cautionTitle);detail.add(Box.createVerticalStrut(5));
        JTextArea caution=area(3);caution.setText(item[6]);caution.setEditable(false);caution.setBackground(Tema.yuzey2());detail.add(caution);
        root.add(detail,BorderLayout.CENTER);

        JPanel footer=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));footer.setOpaque(false);
        JButton source=secondary("Resmî / Bilimsel Kaynağa Git");
        String url=switch(kind){case "news"->item[2].contains("who.int")?"https://www.who.int/":item[2].contains("saglik.gov")?"https://www.saglik.gov.tr/":item[2].contains("titck")?"https://titck.gov.tr/duyuru":"https://pubmed.ncbi.nlm.nih.gov/";case "medicine"->"https://www.titck.gov.tr/faaliyetalanlari/ilac";case "dermo"->"https://www.aad.org/public/everyday-care/skin-care-basics";default->"https://ods.od.nih.gov/factsheets/list-VitaminsMinerals/";};
        source.addActionListener(e->openExternal(url));
        JButton close=primary("Kapat");close.addActionListener(e->dialog.dispose());footer.add(source);footer.add(close);root.add(footer,BorderLayout.SOUTH);
        dialog.setContentPane(root);dialog.setSize(760,520);dialog.setMinimumSize(new Dimension(650,480));dialog.setLocationRelativeTo(this);applyThemeTree(root);dialog.setVisible(true);
    }
    private JPanel knowledgeLibraryPage(){
        JPanel p=pageBase("Sağlık Kütüphanesi","Koruyucu sağlık, hastalık farkındalığı, beslenme ve yaşam kalitesi hakkında rehber içerikler.");
        String[][] topics={{"Kalp ve damar sağlığı","Tansiyon, kolesterol, hareket ve kalp sağlığını koruma","assets/departments/cardiology.jpg","news"},
                {"Diyabet ve metabolik sağlık","Kan şekeri, metabolik riskler ve düzenli takip","assets/departments/internal.jpg","wellness"},
                {"Cilt sağlığı","Cilt bariyeri, güneşten korunma ve dermatoloji","assets/departments/dermatology.jpg","dermo"},
                {"Uyku ve stres yönetimi","Uyku hijyeni, stres yönetimi ve günlük rutinler","assets/departments/consultation.jpg","wellness"},
                {"Ağız ve diş sağlığı","Günlük ağız bakımı ve koruyucu kontroller","assets/departments/ophthalmology.jpg","news"},
                {"Çocuk sağlığı","Büyüme, aşı takvimi ve çocuklarda koruyucu sağlık","assets/departments/pediatrics.jpg","news"},
                {"Kadın sağlığı","Düzenli kontroller ve yaşam evrelerine göre sağlık","assets/departments/womens-health.jpg","news"},
                {"İlk yardım ve acil durum","Temel ilk yardım farkındalığı ve acil durumda doğru adımlar","assets/departments/consultation.jpg","wellness"}};
        JPanel grid=new JPanel(responsiveGrid(260,3,10,10));grid.setOpaque(false);
        for(String[] t:topics){KartPanelTasarimi c=card();c.setLayout(new BorderLayout(9,7));JLabel photo=new JLabel(loadImage(t[2],220,105));photo.setPreferredSize(new Dimension(220,105));c.add(photo,BorderLayout.NORTH);
            JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));copy.add(label(t[0],13,true));copy.add(Box.createVerticalStrut(4));copy.add(label(t[1],10,false));c.add(copy,BorderLayout.CENTER);
            JButton open=secondary("İçeriği Aç  →");open.addActionListener(e->showLibraryDetail(t));c.add(open,BorderLayout.SOUTH);
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));c.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){if(!(e.getSource() instanceof JButton))showLibraryDetail(t);}});grid.add(c);}
        p.add(grid);return p;
    }
    private void showLibraryDetail(String[] topic){
        String body=switch(topic[0]){
            case "Kalp ve damar sağlığı"->"Kalp ve damar sağlığını korumada düzenli fiziksel aktivite, dengeli beslenme, tütün ürünlerinden uzak durma, kan basıncı ve kolesterol takibi önemlidir.\n\nGöğüs ağrısı, ani nefes darlığı veya bayılma gibi acil belirtiler varsa randevu beklemeyin; acil yardım alın.";
            case "Diyabet ve metabolik sağlık"->"Kan şekeri izlemi, kişiye uygun beslenme, hareket, uyku ve düzenli sağlık kontrolleri metabolik sağlığın yönetiminde birlikte ele alınır.\n\nİlaç veya insülin dozları hekim önerisi olmadan değiştirilmemelidir.";
            case "Cilt sağlığı"->"Cilt bakımında nazik temizleme, cilt tipine uygun nemlendirme ve gündüz güneşten korunma temel adımlardır. Yeni veya değişen benler, geçmeyen döküntüler ve tekrarlayan tahriş dermatoloji değerlendirmesi gerektirebilir.";
            case "Uyku ve stres yönetimi"->"Düzenli uyku saatleri, yatmadan önce ekran ve kafein kullanımını azaltma, gün içinde hareket ve gevşeme alışkanlıkları uyku düzenini destekleyebilir. Uzun süren uykusuzluk veya yoğun kaygı için sağlık profesyonelinden destek alın.";
            case "Ağız ve diş sağlığı"->"Düzenli diş fırçalama, diş aralarının temizliği, şeker tüketiminin sınırlandırılması ve periyodik diş hekimi kontrolleri ağız sağlığının korunmasına yardımcı olur. Ağrı, şişlik veya kanama devam ederse diş hekimine başvurun.";
            case "Çocuk sağlığı"->"Çocuklarda büyüme-gelişme izlemi, aşı takviminin takibi, dengeli beslenme ve yaşa uygun uyku düzeni koruyucu sağlık yaklaşımının parçalarıdır. Aşı ve takip tarihleri için çocuk sağlığı uzmanına danışın.";
            case "Kadın sağlığı"->"Yaşa ve kişisel risklere uygun düzenli kontroller, gebelik öncesi danışmanlık ve belirtilerin erken değerlendirilmesi önemlidir. Tarama sıklığı ve testler kişisel sağlık öyküsüne göre hekim tarafından planlanmalıdır.";
            default->"İlk yardımda öncelik olay yeri güvenliğidir. Bilinç kaybı, solunum güçlüğü, ciddi kanama veya ağır yaralanmada 112 Acil Çağrı Merkezi aranmalıdır. Eğitim alınmadan riskli müdahaleler yapılmamalıdır.";
        };
        JDialog dialog=new JDialog(this,topic[0]+" | Sağlık Kütüphanesi",true);dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(12,12));root.setBackground(bg());root.setBorder(new EmptyBorder(16,16,16,16));
        JPanel hero=new JPanel(new BorderLayout(14,0));hero.setOpaque(false);JLabel photo=new JLabel(loadImage(topic[2],230,150));photo.setPreferredSize(new Dimension(230,150));hero.add(photo,BorderLayout.WEST);
        JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));JLabel title=label(topic[0],20,true);title.setForeground(Tema.turkuaz());copy.add(title);copy.add(Box.createVerticalStrut(8));copy.add(label(topic[1],12,false));hero.add(copy,BorderLayout.CENTER);root.add(hero,BorderLayout.NORTH);
        JTextArea content=area(8);content.setText(body);content.setEditable(false);content.setLineWrap(true);content.setWrapStyleWord(true);content.setBackground(Tema.yuzey2());content.setBorder(new EmptyBorder(12,12,12,12));root.add(new JScrollPane(content),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setOpaque(false);JButton related=secondary("İlgili sağlık rehberini aç");related.addActionListener(e->{dialog.dispose();showPage(topic[3]);});JButton close=primary("Kapat");close.addActionListener(e->dialog.dispose());actions.add(related);actions.add(close);root.add(actions,BorderLayout.SOUTH);
        dialog.setContentPane(root);dialog.setSize(760,470);dialog.setMinimumSize(new Dimension(640,420));dialog.setLocationRelativeTo(this);applyThemeTree(root);dialog.setVisible(true);
    }

    private JPanel patientCalendarPage(){
        JPanel p=pageBase("Sağlık Takvimim","Randevularınızı, kontrollerinizi ve sağlık farkındalık günlerini aylık takvim görünümünde takip edin.");
        final java.time.YearMonth[] month={java.time.YearMonth.now()};
        final java.time.LocalDate[] selected={java.time.LocalDate.now()};
        Map<java.time.LocalDate,List<String>> events=new HashMap<>();
        java.time.LocalDate today=java.time.LocalDate.now();
        events.put(today.plusDays(2),List.of("Dahiliye kontrolü · 10:30"));
        events.put(today.plusDays(7),List.of("Laboratuvar kontrolü · 09:00"));
        events.put(today.plusDays(15),List.of("Dermatoloji kontrolü · 14:00"));
        events.put(java.time.LocalDate.of(2026,12,12),List.of("Evrensel Sağlık Kapsayıcılığı Günü"));
        JPanel shell=card();shell.setLayout(new BorderLayout(10,10));shell.setPreferredSize(new Dimension(Math.max(520,availableContentWidth()-70),470));shell.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(12,12,12,22)));
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        JButton prev=secondary("‹ Önceki"),next=secondary("Sonraki ›");
        JLabel monthLabel=label("",18,true);monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        top.add(prev,BorderLayout.WEST);top.add(monthLabel,BorderLayout.CENTER);top.add(next,BorderLayout.EAST);shell.add(top,BorderLayout.NORTH);
        JPanel calendarGrid=new JPanel(new GridLayout(0,7,4,4));calendarGrid.setOpaque(false);calendarGrid.setMinimumSize(new Dimension(0,0));shell.add(calendarGrid,BorderLayout.CENTER);
        JPanel detail=card();detail.setLayout(new GridLayout(1,3,10,0));detail.setPreferredSize(new Dimension(Math.max(520,availableContentWidth()-70),112));
        JLabel selectedLabel=label("",14,true);selectedLabel.setForeground(Tema.turkuaz());selectedLabel.setHorizontalAlignment(SwingConstants.CENTER);detail.add(selectedLabel);
        JTextArea eventText=area(4);eventText.setEditable(false);eventText.setLineWrap(true);eventText.setWrapStyleWord(true);eventText.setBackground(Tema.yuzey2());detail.add(new JScrollPane(eventText));
        JButton appointment=primary("Randevularımı Aç");appointment.addActionListener(e->showPage("appointments"));detail.add(appointment);
        Runnable updateDetail=()->{selectedLabel.setText(selected[0].format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy",new Locale("tr","TR"))));List<String> ev=events.getOrDefault(selected[0],List.of());eventText.setText(ev.isEmpty()?"Bu tarih için planlanmış etkinlik bulunmuyor.":String.join("\\n\\n",ev));};
        final Runnable[] renderRef=new Runnable[1];
        renderRef[0]=()->{
            calendarGrid.removeAll();
            String[] days={"Pzt","Sal","Çar","Per","Cum","Cmt","Paz"};
            for(String d:days){JLabel h=label(d,11,true);h.setHorizontalAlignment(SwingConstants.CENTER);h.setForeground(Tema.turkuaz());calendarGrid.add(h);}
            java.time.LocalDate first=month[0].atDay(1);int offset=first.getDayOfWeek().getValue()-1;int total=month[0].lengthOfMonth();
            for(int i=0;i<offset;i++)calendarGrid.add(new JLabel(""));
            for(int day=1;day<=total;day++){
                java.time.LocalDate date=month[0].atDay(day);List<String> ev=events.getOrDefault(date,List.of());
                JButton cell=new JButton("<html><center><b>"+day+"</b><br><font size='2'>"+(ev.isEmpty()?"":"● "+ev.size()+" etkinlik")+"</font></center></html>");
                cell.setFont(new Font("Segoe UI",Font.PLAIN,12));cell.setForeground(date.equals(selected[0])?Color.WHITE:fg());
                cell.setBackground(date.equals(selected[0])?Tema.turkuaz():ev.isEmpty()?surface():Tema.accentSurface(Tema.mercan()));
                cell.setOpaque(true);cell.setContentAreaFilled(true);cell.setBorder(new LineBorder(date.equals(today)?Tema.amber():Tema.kenarlik(),date.equals(today)?2:1,true));
                cell.setPreferredSize(new Dimension(60,56));cell.addActionListener(e->{selected[0]=date;updateDetail.run();renderRef[0].run();});
                calendarGrid.add(cell);
            }
            int remainder=(7-calendarGrid.getComponentCount()%7)%7;for(int i=0;i<remainder;i++)calendarGrid.add(new JLabel(""));
            monthLabel.setText(month[0].getMonth().getDisplayName(java.time.format.TextStyle.FULL,new Locale("tr","TR"))+" "+month[0].getYear());
            calendarGrid.revalidate();calendarGrid.repaint();updateDetail.run();
        };
        prev.addActionListener(e->{month[0]=month[0].minusMonths(1);renderRef[0].run();});
        next.addActionListener(e->{month[0]=month[0].plusMonths(1);renderRef[0].run();});
        renderRef[0].run();
        JPanel body=new JPanel(new BorderLayout(0,12));body.setOpaque(false);body.add(shell,BorderLayout.CENTER);body.add(detail,BorderLayout.SOUTH);body.setPreferredSize(new Dimension(Math.max(520,availableContentWidth()-70),610));p.add(body);
        JPanel legend=new JPanel(new FlowLayout(FlowLayout.LEFT,12,6));legend.setOpaque(false);legend.add(label("● Bugün",11,true));legend.add(label("● Randevu / etkinlik",11,true));legend.add(label("● Seçili gün",11,true));p.add(legend);return p;
    }
    private JPanel auditPage(){
        JPanel p=pageBase("Erişim ve Denetim Kayıtları","Gerçek uygulama işlemlerinden üretilen denetim kayıtları.");
        DefaultTableModel m=tableModel("TARİH","KULLANICI","İŞLEM","KAYIT TÜRÜ","KAYIT ID","DETAY");
        if(db!=null&&!preview&&session!=null&&session.isAdmin()){
            try{for(Map<String,Object> r:db.auditLogs(300))m.addRow(new Object[]{str(r,"tarih"),str(r,"kullanici"),str(r,"islem"),str(r,"kayit_turu"),str(r,"kayit_id"),str(r,"detay")});}
            catch(Exception ex){p.add(label("Denetim kayıtları okunamadı: "+ex.getMessage(),11,false));}
        }else{
            p.add(label("Gerçek denetim kayıtları yalnızca yönetici oturumunda ve veritabanı bağlantısıyla görüntülenebilir.",11,false));
        }
        JTable t=table(m);t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);p.add(new JScrollPane(t));
        p.add(Box.createVerticalStrut(8));p.add(label("Bu kayıtlar uygulama tarafından eklenir. Üretim ortamında veritabanı yöneticisi erişimi ayrıca sınırlandırılmalı; yedekleme ve dış sistem log saklama politikası uygulanmalıdır.",10,false));return p;
    }

    private JPanel aboutPage(){JPanel p=pageBase("VitaCore Klinik Hakkında","Sağlık hizmetlerini bütüncül, erişilebilir ve hasta odaklı bir yaklaşımla bir araya getiren kurumsal klinik yapısı.");KartPanelTasarimi hero=card();hero.setLayout(new BorderLayout(16,0));JLabel exterior=new JLabel(loadImage("assets/brand/vitacore-clinic-exterior.png",440,230));exterior.setPreferredSize(new Dimension(440,230));hero.add(exterior,BorderLayout.CENTER);JPanel heroText=new JPanel();heroText.setOpaque(false);heroText.setLayout(new BoxLayout(heroText,BoxLayout.Y_AXIS));JLabel h=label("Sağlığınız, yaşam kaliteniz.",23,true);h.setForeground(Tema.turkuaz());heroText.add(h);heroText.add(Box.createVerticalStrut(9));heroText.add(label("Modern mimari, erişilebilir sağlık hizmetleri ve multidisipliner uzman kadrosu.",12,false));heroText.add(Box.createVerticalStrut(10));hero.add(heroText,BorderLayout.EAST);p.add(hero);p.add(Box.createVerticalStrut(14));JPanel vals=new JPanel(new GridLayout(1,3,12,12));vals.setOpaque(false);vals.add(infoCard("Misyonumuz","Bilimsel, güvenilir ve etik ilkelerle; her yaştan bireye nitelikli ve bütüncül sağlık hizmeti sunmak.",Tema.turkuaz()));vals.add(infoCard("Vizyonumuz","Sağlık teknolojilerini insan odaklı bakımla birleştirerek güvenilir bir sağlık kurumu olmak.",Tema.mavi()));vals.add(infoCard("Değerlerimiz","Hasta odaklılık · Güven ve şeffaflık · Bilimsel yaklaşım · Sürekli gelişim · Ekip çalışması",Tema.mor()));p.add(vals);p.add(Box.createVerticalStrut(16));KartPanelTasarimi timeline=card();timeline.setLayout(new BoxLayout(timeline,BoxLayout.Y_AXIS));timeline.add(label("Kurumsal Yolculuğumuz",18,true));String[][] years={{"2015","VitaCore Klinik'in kuruluş vizyonu oluşturuldu."},{"2017","Poliklinik hizmetleri ve uzmanlık alanları genişletildi."},{"2019","Dijital randevu ve hasta takip süreçleri geliştirildi."},{"2022","Laboratuvar ve tanı süreçleri modernize edildi."},{"2024","Hasta odaklı takip ve sağlıklı yaşam danışmanlığı güçlendirildi."},{"2026","Bütünleşik klinik otomasyon altyapısı geliştirildi."}};for(String[] y:years){JPanel r=new JPanel(new BorderLayout(14,0));r.setOpaque(false);JLabel yy=label(y[0],14,true);yy.setForeground(accent());r.add(yy,BorderLayout.WEST);r.add(label(y[1],12,false),BorderLayout.CENTER);r.setBorder(new EmptyBorder(9,0,9,0));timeline.add(r);}p.add(timeline);return p;}
    private JPanel infoCard(String title,String body,Color accent){KartPanelTasarimi c=card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));JLabel icon=label("✦",22,true);icon.setForeground(accent);c.add(icon);c.add(Box.createVerticalStrut(8));c.add(label(title,15,true));c.add(Box.createVerticalStrut(8));JTextArea b=new JTextArea(body);b.setFont(new Font("Segoe UI",Font.PLAIN,11));b.setForeground(fg());b.setOpaque(false);b.setEditable(false);b.setFocusable(false);b.setLineWrap(true);b.setWrapStyleWord(true);b.setBorder(null);b.setMaximumSize(new Dimension(230,56));c.add(b);return c;}
    private JPanel faqPage(){
        JPanel p=pageBase("Sıkça Sorulan Sorular","Randevu, hesap, sağlık kayıtları ve klinik hizmetleri hakkında merak edilenler.");
        String[][] items={{"Nasıl randevu alabilirim?","Ana sayfadaki Randevu Planla düğmesini veya Randevular bölümünü kullanabilirsiniz. Randevu oluşturmak için hasta hesabıyla giriş gerekir."},
                {"Doktor ve poliklinik bilgilerine nereden ulaşırım?","Poliklinikler ekranından ilgili bölümü seçebilir, yalnızca o polikliniğe bağlı hekimleri görüntüleyebilirsiniz. Doktor Kadrosu ekranında tüm hekimler listelenir."},
                {"Tahlil sonuçlarımı nereden görebilirim?","Hasta hesabınızla giriş yaptıktan sonra Hasta Sağlık Dosyası ve Laboratuvar Sonuçları bölümlerinden erişebilirsiniz."},
                {"İlaç alerjim varsa ne yapmalıyım?","Alerji kaydınızı ve daha önce yaşadığınız reaksiyonun belirtilerini sağlık ekibine bildirin. Reçete veya ilaç uygulaması öncesinde bu kayıt kontrol edilmelidir. Ağır reaksiyon belirtilerinde acil yardım alın."},
                {"Vitamin veya takviyeye kendim başlayabilir miyim?","Takviyelerin gerekliliği beslenme, hastalıklar, kullanılan ilaçlar ve laboratuvar sonuçlarına göre değişir. Hekim veya eczacı değerlendirmesi olmadan yüksek doz takviye kullanmayın."},
                {"Dermokozmetik ürün seçerken nelere dikkat etmeliyim?","Cilt tipinizi, ürün içeriklerini, kullanım talimatını ve olası hassasiyetlerinizi dikkate alın. Kalıcı cilt yakınmalarında dermatoloji uzmanına başvurun."},
                {"Şifremi unuttum, ne yapmalıyım?","Bu sürümde otomatik parola sıfırlama servisi bulunmuyor. Klinik yönetimiyle iletişime geçerek hesabınız için parola yenileme talep edin."},
                {"Hasta hesabı nasıl oluşturulur?","Giriş Yap penceresindeki Hasta hesabı oluştur bağlantısını kullanın. Zorunlu alanları doldurun, telefon ve kimlik bilgilerinizi kontrol edin ve en az 8 karakterli bir parola belirleyin."},
                {"Açık ve koyu tema arasında nasıl geçiş yaparım?","Üst menüde Görünüm bölümünden Açık / Koyu temayı değiştir seçeneğini kullanabilirsiniz."},
                {"Sağlık takviminde neleri görebilirim?","Aylık takvimde randevularınızı, kontrol hatırlatmalarınızı ve sağlık farkındalık günlerini seçerek ayrıntılarını inceleyebilirsiniz."}};
        for(String[] item:items){KartPanelTasarimi card=card();card.setLayout(new BorderLayout(8,6));JButton q=new JButton("＋  "+item[0]);q.setHorizontalAlignment(SwingConstants.LEFT);q.setForeground(fg());q.setBackground(surface());q.setOpaque(true);q.setFont(new Font("Segoe UI",Font.BOLD,13));q.setBorder(new EmptyBorder(9,8,9,8));q.setFocusPainted(false);JTextArea a=area(3);a.setText(item[1]);a.setLineWrap(true);a.setWrapStyleWord(true);a.setEditable(false);a.setBackground(Tema.yuzey2());a.setBorder(new EmptyBorder(10,12,10,12));a.setVisible(false);q.addActionListener(e->{a.setVisible(!a.isVisible());q.setText((a.isVisible()?"−":"＋")+"  "+item[0]);card.revalidate();card.repaint();});card.add(q,BorderLayout.NORTH);card.add(a,BorderLayout.CENTER);p.add(card);p.add(Box.createVerticalStrut(8));}
        JButton contact=primary("Başka sorunuz mu var? İletişime geçin");contact.addActionListener(e->showPage("contact"));p.add(contact);return p;
    }
    private JPanel contactPage(){JPanel p=pageBase("İletişim","Sorularınız, önerileriniz ve randevu talepleriniz için klinik iletişim kanalları.");JPanel row=new JPanel(new GridLayout(1,2,14,14));row.setOpaque(false);KartPanelTasarimi info=card();info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));info.add(label("VitaCore Klinik",18,true));info.add(Box.createVerticalStrut(15));info.add(label("⌖  Sağlık Bulvarı No: 24, Koşuyolu, Kadıköy / İstanbul",12,false));info.add(Box.createVerticalStrut(10));info.add(label("☎  +90 (216) 555 24 24",12,false));info.add(Box.createVerticalStrut(10));info.add(label("✉  iletisim@vitacore.example",12,false));info.add(Box.createVerticalStrut(10));info.add(label("◷  Hafta içi 08.00–20.00 · Cumartesi 09.00–17.00",12,false));info.add(Box.createVerticalStrut(10));info.add(label("Pazar: Kapalı",12,false));row.add(info);KartPanelTasarimi form=card();form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));JTextField name=field(20),email=field(20),subject=field(20);JTextArea msg=area(6);form.add(formField("Ad Soyad",name));form.add(Box.createVerticalStrut(9));form.add(formField("E-posta",email));form.add(Box.createVerticalStrut(9));form.add(formField("Konu",subject));form.add(Box.createVerticalStrut(9));form.add(formField("Mesajınız",new JScrollPane(msg)));JCheckBox consent=new JCheckBox("İletişim amacıyla bilgilerimin kullanılmasını kabul ediyorum.");consent.setOpaque(false);consent.setForeground(fg());form.add(consent);JButton send=primary("Mesajı Gönder");send.addActionListener(e->JOptionPane.showMessageDialog(this,"Bu masaüstü sürümünde e-posta gönderim servisi bağlı değildir. Mesaj formu yerel taslak olarak kullanılmaktadır."));form.add(send);row.add(form);p.add(row);return p;}
    private JPanel settingsPage(){JPanel p=pageBase("Bağlantı Ayarları","Uygulama MySQL veritabanına doğrudan JDBC ile bağlanır; Apache/PHP servisine ihtiyaç duymaz.");KartPanelTasarimi c=card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));DbConfig cfg=db==null?new DbConfig():db.getConfig();JTextField host=field(20),port=field(8),name=field(18),user=field(18);JPasswordField pass=new JPasswordField();pass.setFont(F);host.setText(cfg.getHost());port.setText(cfg.getPort());name.setText(cfg.getDatabase());user.setText(cfg.getUsername());pass.setText(cfg.getPassword());c.add(formField("MySQL Sunucusu",host));c.add(Box.createVerticalStrut(10));c.add(formField("Port",port));c.add(Box.createVerticalStrut(10));c.add(formField("Veritabanı",name));c.add(Box.createVerticalStrut(10));c.add(formField("Kullanıcı",user));c.add(Box.createVerticalStrut(10));c.add(formField("Şifre",pass));JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));buttons.setOpaque(false);JButton test=primary("Bağlantıyı Test Et"),save=secondary("Ayarları Kaydet");JLabel result=label("Henüz test yapılmadı.",11,false);test.addActionListener(e->{cfg.setHost(host.getText().trim());cfg.setPort(port.getText().trim());cfg.setDatabase(name.getText().trim());cfg.setUsername(user.getText().trim());cfg.setPassword(new String(pass.getPassword()));try{result.setText(db.testConnection());result.setForeground(Tema.yesil());}catch(Exception ex){result.setText("Bağlantı başarısız: "+ex.getMessage());result.setForeground(Tema.danger());}});save.addActionListener(e->{cfg.setHost(host.getText().trim());cfg.setPort(port.getText().trim());cfg.setDatabase(name.getText().trim());cfg.setUsername(user.getText().trim());cfg.setPassword(new String(pass.getPassword()));try{cfg.save();JOptionPane.showMessageDialog(this,"Bağlantı ayarları config/database.properties dosyasına kaydedildi.");}catch(Exception ex){error("Ayar kaydedilemedi",ex);}});buttons.add(test);buttons.add(save);c.add(Box.createVerticalStrut(12));c.add(buttons);c.add(result);p.add(c);return p;}
}
