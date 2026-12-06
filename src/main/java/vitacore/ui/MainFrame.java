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
    private boolean compactSidebar;
    private boolean drawerOpen=false;
    private boolean captureMode;
    private int responsiveBand=-1;
    private javax.swing.Timer resizeTimer;
    private final Map<String,JButton> nav=new LinkedHashMap<>();
    private static final Font F=new Font("Segoe UI",Font.PLAIN,13);
    private static final String[] DEPT_NAMES={"Kardiyoloji","Dahiliye","Dermatoloji","Nöroloji","Ortopedi ve Travmatoloji","Göz Hastalıkları","Kulak Burun Boğaz","Kadın Hastalıkları ve Doğum","Çocuk Sağlığı ve Hastalıkları","Beslenme ve Diyetetik"};

    public MainFrame(DatabaseService db,Oturum session,boolean preview){
        super("VitaCore Klinik | Masaüstü Otomasyon Sistemi");this.db=db;this.session=session;this.preview=preview;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(720,520));
        Rectangle usable=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.max(720,Math.min(1440,usable.width)),Math.max(520,Math.min(900,usable.height)));
        setLocationRelativeTo(null);
        compactSidebar=getWidth()<980;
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
        boolean compact=getWidth()<980;int band=widthBand();
        if(compact!=compactSidebar){compactSidebar=compact;responsiveBand=band;rebuild();}
        else if(band!=responsiveBand){responsiveBand=band;showPage(activePage);}
    }
    private String navCode(String key){return switch(key){case "dashboard"->"OV";case "patients"->"HS";case "doctors"->"DR";case "departments"->"PL";case "appointments"->"RN";case "examination"->"MU";case "labs"->"LB";case "health"->"SD";case "assistant"->"AA";case "wellness"->"SY";case "management"->"KY";case "about"->"HA";case "contact"->"IL";case "settings"->"AY";case "history"->"GH";case "news"->"SG";case "medicines"->"IL";case "dermo"->"DK";case "supplements"->"VT";case "library"->"SK";case "profiles"->"UZ";case "reviews"->"HY";case "calendar"->"TK";case "audit"->"DN";default->"VK";};}
    private Icon navIcon(String key, boolean selected){
        int size=28; java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(size,size,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=img.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Color base=selected?Tema.navIconSelected():new Color(255,255,255,24);g.setColor(base);g.fillRoundRect(1,1,size-2,size-2,9,9);
        g.setColor(selected?Tema.navIconText():Tema.sidebarText());g.setFont(new Font("Segoe UI",Font.BOLD,9));
        String code=navCode(key);FontMetrics fm=g.getFontMetrics();g.drawString(code,(size-fm.stringWidth(code))/2,(size-fm.getHeight())/2+fm.getAscent());g.dispose();return new ImageIcon(img);
    }
    private boolean publicPage(String key){return Set.of("dashboard","doctors","departments","about","contact").contains(key);}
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
        JLabel intro=new JLabel("<html><div style='width:390px;color:#EAF7FA'>"+departmentDescription(name)+"</div></html>");intro.setFont(new Font("Segoe UI",Font.PLAIN,13));heading.add(intro);heading.add(Box.createVerticalStrut(10));
        JLabel facts=new JLabel(""+str(row,"doktor_sayisi")+" hekim  ·  Günlük kapasite: "+str(row,"gunluk_kapasite")+"  ·  "+str(row,"konum"));facts.setForeground(new Color(210,235,241));facts.setFont(new Font("Segoe UI",Font.BOLD,11));heading.add(facts);hero.add(heading,BorderLayout.CENTER);root.add(hero,BorderLayout.NORTH);
        JPanel info=new JPanel(new GridLayout(1,2,12,0));info.setOpaque(false);
        KartPanelTasarimi services=card();services.setLayout(new BoxLayout(services,BoxLayout.Y_AXIS));JLabel sh=label("Hizmet ve değerlendirme alanları",15,true);sh.setForeground(Tema.turkuaz());services.add(sh);services.add(Box.createVerticalStrut(10));JTextArea serviceText=area(7);serviceText.setText(departmentServices(name));serviceText.setFont(new Font("Segoe UI",Font.PLAIN,12));serviceText.setForeground(fg());serviceText.setBackground(Tema.yuzey2());serviceText.setBorder(new EmptyBorder(10,10,10,10));services.add(serviceText);
        KartPanelTasarimi visit=card();visit.setLayout(new BoxLayout(visit,BoxLayout.Y_AXIS));JLabel vh=label("Hangi durumlarda başvurabilirsiniz?",15,true);vh.setForeground(Tema.mor());visit.add(vh);visit.add(Box.createVerticalStrut(10));JTextArea when=area(7);when.setText(departmentWhenToVisit(name));when.setFont(new Font("Segoe UI",Font.PLAIN,12));when.setForeground(fg());when.setBackground(Tema.yuzey2());when.setBorder(new EmptyBorder(10,10,10,10));visit.add(when);JLabel disclaimer=label("Bilgilendirme amaçlıdır; tanı veya tedavi önerisi yerine geçmez.",10,false);disclaimer.setForeground(muted());visit.add(Box.createVerticalStrut(8));visit.add(disclaimer);info.add(services);info.add(visit);root.add(info,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,9,0));actions.setOpaque(false);JButton doctors=secondary("Bu Bölümün Hekimleri");doctors.addActionListener(e->{dialog.dispose();showPage("doctors");});JButton appointment=primary("Randevu Al");appointment.addActionListener(e->{dialog.dispose();showPage("appointments");});JButton close=secondary("Kapat");close.addActionListener(e->dialog.dispose());actions.add(doctors);actions.add(appointment);actions.add(close);root.add(actions,BorderLayout.SOUTH);
        dialog.setContentPane(root);dialog.setSize(790,500);dialog.setMinimumSize(new Dimension(680,460));dialog.setLocationRelativeTo(this);dialog.setVisible(true);
    }

    private void rebuild(){
        Tema.applyDefaults();
        getContentPane().removeAll();nav.clear();
        JPanel root=new JPanel(new BorderLayout());root.setBackground(bg());
        sidebar=buildSidebar();sidebar.setVisible(!compactSidebar||drawerOpen);root.add(sidebar,BorderLayout.WEST);
        JPanel main=new JPanel(new BorderLayout());main.setBackground(bg());main.add(buildTopbar(),BorderLayout.NORTH);
        contentHost=new JPanel(new BorderLayout());contentHost.setBackground(bg());main.add(contentHost,BorderLayout.CENTER);
        main.add(buildStatusbar(),BorderLayout.SOUTH);root.add(main,BorderLayout.CENTER);
        setContentPane(root);showPage(activePage);revalidate();repaint();
    }
    private JPanel buildSidebar(){
        JPanel p=new JPanel(new BorderLayout(0,8));p.setPreferredSize(new Dimension(compactSidebar?76:280,0));p.setBackground(Tema.yanMenu());p.setBorder(new EmptyBorder(14,compactSidebar?6:13,13,compactSidebar?6:13));
        JPanel brand=new JPanel(new FlowLayout(compactSidebar?FlowLayout.CENTER:FlowLayout.LEFT,9,0));brand.setOpaque(false);
        JButton logo=new JButton(loadImage("assets/brand/logo-mark.png",compactSidebar?42:42,compactSidebar?42:42));
        logo.setToolTipText("Ana sayfaya dön");logo.setBorderPainted(false);logo.setContentAreaFilled(false);logo.setFocusPainted(false);logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));logo.addActionListener(e->showPage("dashboard"));brand.add(logo);
        if(!compactSidebar){JPanel bt=new JPanel();bt.setOpaque(false);bt.setLayout(new BoxLayout(bt,BoxLayout.Y_AXIS));JLabel nm=new JLabel("VitaCore Klinik");nm.setForeground(Color.WHITE);nm.setFont(new Font("Segoe UI",Font.BOLD,19));JLabel sub=new JLabel("KLİNİK OTOMASYON SİSTEMİ");sub.setForeground(new Color(165,195,210));sub.setFont(new Font("Segoe UI",Font.BOLD,8));bt.add(nm);bt.add(sub);brand.add(bt);}
        p.add(brand,BorderLayout.NORTH);
        JPanel menu=new JPanel();menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu,BoxLayout.Y_AXIS));
        if(!compactSidebar){JLabel caption=new JLabel("  MENÜ  /  ÇALIŞMA ALANI");caption.setForeground(new Color(150,179,197));caption.setFont(new Font("Segoe UI",Font.BOLD,10));caption.setAlignmentX(Component.LEFT_ALIGNMENT);menu.add(caption);menu.add(Box.createVerticalStrut(9));}
        String[][] items={{"dashboard","","Genel Bakış"},{"patients","","Hasta Yönetimi"},{"doctors","","Doktor Kadrosu"},{"departments","","Poliklinikler"},{"appointments","","Randevular"},{"queue","","Hasta Sıra & Çağrı"},{"schedule","","Doktor Çalışma Takvimi"},{"examination","","Muayene Kayıtları"},{"labs","","Laboratuvar"},{"health","","Hasta Sağlık Dosyası"},{"history","","Sağlık Geçmişim"},{"profiles","","Doktor Uzmanlık Profilleri"},{"reviews","","Hasta Değerlendirmeleri"},{"news","","Sağlık Gündemi"},{"medicines","","İlaç Rehberi"},{"dermo","","Dermokozmetik"},{"supplements","","Vitamin & Takviyeler"},{"library","","Sağlık Kütüphanesi"},{"calendar","","Sağlık Takvimim"},{"audit","","Erişim ve Denetim"},{"assistant","","Akıllı Sağlık Asistanı"},{"wellness","","Sağlıklı Yaşam"},{"management","","Klinik Yönetimi"},{"about","","Hakkımızda"},{"contact","","İletişim"},{"settings","","Bağlantı Ayarları"}};
        for(String[] it:items){if(allowed(it[0]))menu.add(navButton(it[0],it[1],it[2]));}
        JScrollPane menuScroll=new JScrollPane(menu);menuScroll.setBorder(BorderFactory.createEmptyBorder());menuScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);menuScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);menuScroll.getViewport().setBackground(Tema.yanMenu());menuScroll.setOpaque(false);menuScroll.getViewport().setOpaque(false);menuScroll.getVerticalScrollBar().setUnitIncrement(16);p.add(menuScroll,BorderLayout.CENTER);
        JPanel bottom=new JPanel();bottom.setOpaque(false);bottom.setLayout(new BoxLayout(bottom,BoxLayout.Y_AXIS));
        if(!compactSidebar){bottom.add(new JSeparator());bottom.add(Box.createVerticalStrut(7));}
        JPanel user=new JPanel(new BorderLayout(8,0));user.setOpaque(false);user.setBorder(new EmptyBorder(compactSidebar?7:12,4,6,3));
        JLabel avatar=new JLabel(preview?"VK":initials(session.fullName()),SwingConstants.CENTER);avatar.setOpaque(true);avatar.setBackground(new Color(25,124,137));avatar.setForeground(Color.WHITE);avatar.setFont(new Font("Segoe UI",Font.BOLD,12));avatar.setPreferredSize(new Dimension(36,36));user.add(avatar,compactSidebar?BorderLayout.CENTER:BorderLayout.WEST);
        if(!compactSidebar){JPanel who=new JPanel();who.setOpaque(false);who.setLayout(new BoxLayout(who,BoxLayout.Y_AXIS));JLabel un=new JLabel(preview?"Ziyaretçi":session.fullName());un.setForeground(Color.WHITE);un.setFont(new Font("Segoe UI",Font.BOLD,11));JLabel role=new JLabel(preview?"Genel görüntüleme":roleText(session.role()));role.setForeground(new Color(165,195,210));role.setFont(new Font("Segoe UI",Font.PLAIN,10));who.add(un);who.add(role);user.add(who,BorderLayout.CENTER);}
        bottom.add(user);
        if(preview){JButton loginBtn=new JButton(compactSidebar?"G":"Giriş Yap");loginBtn.setToolTipText("Giriş Yap");styleSidebarAction(loginBtn);loginBtn.addActionListener(e->openAccessDialog(null,false));bottom.add(loginBtn);
            JButton registerBtn=new JButton(compactSidebar?"+":"Kayıt Ol");registerBtn.setToolTipText("Hasta hesabı oluştur");styleSidebarAction(registerBtn);registerBtn.addActionListener(e->openAccessDialog(null,true));bottom.add(registerBtn);
        }else{JButton logout=new JButton(compactSidebar?"↪":"Oturumu Kapat");logout.setToolTipText("Oturumu kapat");styleSidebarAction(logout);logout.addActionListener(e->{dispose();new MainFrame(new DatabaseService(db.getConfig()),new Oturum(0,"ziyaretci","Ziyaretçi","admin",null,null),true).setVisible(true);});bottom.add(logout);}
        p.add(bottom,BorderLayout.SOUTH);return p;
    }
    private void styleSidebarAction(JButton b){b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setHorizontalAlignment(compactSidebar?SwingConstants.CENTER:SwingConstants.LEFT);b.setForeground(Tema.sidebarText());b.setBackground(Tema.navSelected());b.setBorder(new EmptyBorder(9,10,9,10));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));}
    private boolean allowed(String key){if(preview)return publicPage(key)||(captureMode&&key.equals("appointments")&&"appointments".equals(activePage));if(session.isAdmin())return true;if(session.isDoctor())return !Set.of("management").contains(key);if(session.isReception())return !Set.of("examination","health","wellness","assistant").contains(key);if(session.isPatient())return Set.of("dashboard","appointments","labs","health","history","calendar","wellness","assistant","doctors","departments","profiles","reviews","news","medicines","dermo","supplements","library","about","contact").contains(key);return true;}
    private JButton navButton(String key,String icon,String text){
        JButton b=new JButton(compactSidebar?"":"  "+text,navIcon(key,false));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        b.setPreferredSize(new Dimension(compactSidebar?60:248,42));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setHorizontalAlignment(compactSidebar?SwingConstants.CENTER:SwingConstants.LEFT);b.setIconTextGap(compactSidebar?0:10);
        b.setFont(new Font("Segoe UI",Font.BOLD,11));b.setToolTipText(text);
        b.setForeground(new Color(246,250,255));b.setBackground(Tema.yanMenu());b.setBorder(new CompoundBorder(new MatteBorder(0,3,0,0,Tema.yanMenu()),new EmptyBorder(0,compactSidebar?0:10,0,compactSidebar?0:8)));
        b.setFocusPainted(false);b.setContentAreaFilled(true);b.setOpaque(true);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){if(!key.equals(activePage))b.setBackground(Tema.yanMenu().brighter());}public void mouseExited(MouseEvent e){if(!key.equals(activePage))b.setBackground(Tema.yanMenu());}});b.addActionListener(e->showPage(key));nav.put(key,b);return b;
    }
    private JPanel buildTopbar(){
        JPanel top=new JPanel(new BorderLayout(10,0));top.setBackground(surface());top.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,Tema.kenarlik()),new EmptyBorder(10,compactSidebar?10:16,10,compactSidebar?8:14)));
        JPanel titleWrap=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));titleWrap.setOpaque(false);
        JButton brandHome=new JButton(loadImage("assets/brand/logo-mark.png",34,34));brandHome.setToolTipText("VitaCore Klinik ana sayfası");brandHome.setBorderPainted(false);brandHome.setContentAreaFilled(false);brandHome.setFocusPainted(false);brandHome.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));brandHome.addActionListener(e->showPage("dashboard"));titleWrap.add(brandHome);
        JButton hamburger=new JButton("☰");hamburger.setFont(new Font("Segoe UI Symbol",Font.BOLD,21));hamburger.setForeground(Color.WHITE);hamburger.setBackground(Tema.turkuaz());hamburger.setBorder(new EmptyBorder(4,12,4,12));hamburger.setFocusPainted(false);hamburger.setToolTipText(drawerOpen?"Menüyü kapat":"Menüyü aç");hamburger.setVisible(compactSidebar);hamburger.addActionListener(e->{drawerOpen=!drawerOpen;sidebar.setVisible(!compactSidebar||drawerOpen);hamburger.setToolTipText(drawerOpen?"Menüyü kapat":"Menüyü aç");revalidate();repaint();});titleWrap.add(hamburger);
        JPanel title=new JPanel();title.setOpaque(false);title.setLayout(new BoxLayout(title,BoxLayout.Y_AXIS));
        pageTitle=new JLabel("Genel Bakış");pageTitle.setForeground(fg());pageTitle.setFont(new Font("Segoe UI",Font.BOLD,getWidth()<900?15:compactSidebar?17:20));
        JLabel date=new JLabel(java.time.LocalDate.now().toString()+"  ·  Klinik operasyon merkezi");date.setForeground(muted());date.setFont(new Font("Segoe UI",Font.PLAIN,10));date.setVisible(getWidth()>=900);title.add(pageTitle);title.add(Box.createVerticalStrut(3));title.add(date);titleWrap.add(title);top.add(titleWrap,BorderLayout.WEST);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));actions.setOpaque(false);
        JTextField search=new MetinKutusuTasarimi(14);search.setToolTipText("Hasta veya doktor arayın");search.setText(getWidth()<900?"Ara":"Hasta / doktor ara");search.setPreferredSize(new Dimension(getWidth()<900?64:compactSidebar?132:190,35));search.setForeground(muted());
        search.addFocusListener(new FocusAdapter(){public void focusGained(FocusEvent e){if(search.getText().equals("Hasta / doktor ara")||search.getText().equals("Ara"))search.setText("");}public void focusLost(FocusEvent e){if(search.getText().isBlank())search.setText(getWidth()<900?"Ara":"Hasta / doktor ara");}});
        search.addActionListener(e->{String q=search.getText().trim();if(!q.isBlank()&&!q.equals("Hasta / doktor ara")&&!q.equals("Ara")){showPage("patients");}});search.setVisible(!preview&&getWidth()>=1120);actions.add(search);
        JButton theme=new JButton(Tema.koyuMu()?"☀ Tema":"☾ Tema");theme.setFont(new Font("Segoe UI",Font.BOLD,11));theme.setForeground(fg());theme.setBackground(soft());theme.setBorder(new EmptyBorder(9,10,9,10));theme.setPreferredSize(new Dimension(72,35));theme.setFocusPainted(false);theme.setToolTipText("Açık / koyu tema");theme.addActionListener(e->{Tema.koyuTema(!Tema.koyuMu());rebuild();});actions.add(theme);
        if(preview){JButton book=primary("Randevu Al");book.setToolTipText("Randevu almak için giriş yapın");book.setPreferredSize(new Dimension(116,35));book.addActionListener(e->showPage("appointments"));actions.add(book);JButton signIn=secondary("Giriş Yap");signIn.setPreferredSize(new Dimension(82,35));signIn.addActionListener(e->openAccessDialog(null,false));signIn.setVisible(getWidth()>=1120);actions.add(signIn);}else if(!compactSidebar&&getWidth()>=1120){JLabel signed=new JLabel(session.fullName());signed.setForeground(Tema.yesil());signed.setFont(new Font("Segoe UI",Font.BOLD,10));actions.add(signed);}
        JButton bell=secondary(getWidth()<900?"Bild.":"Bildirim");bell.setPreferredSize(new Dimension(getWidth()<900?52:74,35));bell.setToolTipText("Bildirim merkezi");bell.addActionListener(e->JOptionPane.showMessageDialog(this,"Şu anda yeni bildiriminiz bulunmuyor.","Bildirimler",JOptionPane.INFORMATION_MESSAGE));bell.setVisible(!preview&&getWidth()>=1120);actions.add(bell);
        top.add(actions,BorderLayout.EAST);return top;
    }
    private JPanel buildStatusbar(){JPanel p=new JPanel(new BorderLayout());p.setBackground(surface());p.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Tema.kenarlik()),new EmptyBorder(7,17,7,17)));statusLabel=new JLabel(preview?"●  Ziyaretçi görünümü · Örnek veriler · İşlemler için Giriş Yap":"●  Güvenli oturum açık · MySQL / JDBC bağlantısı");statusLabel.setFont(new Font("Segoe UI",Font.PLAIN,10));statusLabel.setForeground(muted());JLabel right=new JLabel("VitaCore Desktop 5.6 · Java Swing");right.setForeground(muted());right.setFont(new Font("Segoe UI",Font.PLAIN,10));right.setText("VitaCore Desktop 5.7 · Java Swing");p.add(statusLabel,BorderLayout.WEST);p.add(right,BorderLayout.EAST);return p;}
    private void status(String s){if(statusLabel!=null)statusLabel.setText("●  "+s);}

    /** Test/preview harness icin sayfa degistirme girisi. */
    public void showPreviewPage(String key){ if(!preview) throw new IllegalStateException("Yalnizca onizleme penceresinde kullanilabilir."); captureMode=true;try{activePage=key;rebuild();showPage(key);}finally{captureMode=false;} }

    private void showPage(String key){if(preview&&!captureMode&&!publicPage(key)){openAccessDialog(key,false);return;}activePage=key;drawerOpen=false;if(sidebar!=null)sidebar.setVisible(!compactSidebar);for(Map.Entry<String,JButton> e:nav.entrySet()){boolean selected=e.getKey().equals(key);e.getValue().setOpaque(true);e.getValue().setContentAreaFilled(true);e.getValue().setBackground(selected?Tema.navSelected():Tema.yanMenu());e.getValue().setForeground(Color.WHITE);e.getValue().setIcon(navIcon(e.getKey(),selected));}contentHost.removeAll();JPanel page;
        switch(key){case "patients":page=patientsPage();break;case "doctors":page=doctorsPage();break;case "departments":page=departmentsPage();break;case "appointments":page=appointmentsPage();break;case "queue":page=queuePage();break;case "schedule":page=schedulePage();break;case "examination":page=examinationPage();break;case "labs":page=labsPage();break;case "health":page=healthPage();break;case "history":page=healthHistoryPage();break;case "profiles":page=doctorProfilesPage();break;case "reviews":page=reviewsPage();break;case "news":page=knowledgePage("Sağlık Gündemi","Dünya Sağlık Örgütü, Sağlık Bakanlığı ve güvenilir kuruluşların duyurularını takip edin.","news");break;case "medicines":page=knowledgePage("İlaç Rehberi","Etken madde, kullanım amacı ve güvenlik bilgileri. İlaç başlama veya doz önerisi vermez.","medicine");break;case "dermo":page=knowledgePage("Dermokozmetik Rehberi","Cilt bakım içerikleri, ürün kategorileri ve güvenli kullanım bilgilendirmeleri.","dermo");break;case "supplements":page=knowledgePage("Vitamin ve Takviye Rehberi","Vitamin ve mineraller hakkında kaynaklı genel bilgiler; kişisel takviye önerisi değildir.","supplement");break;case "library":page=knowledgeLibraryPage();break;case "calendar":page=patientCalendarPage();break;case "audit":page=auditPage();break;case "assistant":page=smartAssistantPage();break;case "wellness":page=wellnessPage();break;case "management":page=managementPage();break;case "about":page=aboutPage();break;case "contact":page=contactPage();break;case "settings":page=settingsPage();break;default:page=dashboardPage();key="dashboard";}
        pageTitle.setText(titleFor(key));
        JScrollPane pageScroll=new JScrollPane(page);
        pageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.getViewport().setBackground(bg());
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        page.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        contentHost.add(pageScroll,BorderLayout.CENTER);contentHost.revalidate();contentHost.repaint();SwingUtilities.invokeLater(()->pageScroll.getViewport().setViewPosition(new Point(0,0)));}
    private String titleFor(String key){return switch(key){case "patients"->"Hasta Yönetimi";case "doctors"->"Doktor Kadromuz";case "departments"->"Poliklinikler";case "appointments"->"Randevu Yönetimi";case "queue"->"Hasta Sıra & Çağrı";case "schedule"->"Doktor Çalışma Takvimi";case "examination"->"Muayene Kayıtları";case "labs"->"Laboratuvar";case "health"->"Hasta Sağlık Dosyası";case "history"->"Sağlık Geçmişim";case "profiles"->"Doktor Uzmanlık Profilleri";case "reviews"->"Hasta Değerlendirmeleri";case "news"->"Sağlık Gündemi";case "medicines"->"İlaç Rehberi";case "dermo"->"Dermokozmetik Rehberi";case "supplements"->"Vitamin ve Takviyeler";case "library"->"Sağlık Kütüphanesi";case "calendar"->"Sağlık Takvimim";case "audit"->"Erişim ve Denetim";case "assistant"->"Akıllı Sağlık Asistanı";case "wellness"->"Sağlıklı Yaşam";case "management"->"Klinik Yönetimi";case "about"->"Hakkımızda";case "contact"->"İletişim";case "faq"->"Sıkça Sorulan Sorular";case "settings"->"Bağlantı Ayarları";default->"Genel Bakış";};}
    private JPanel pageBase(String title,String subtitle){
        JPanel p=new ResponsivePagePanel();p.setBackground(bg());int pad=availableContentWidth()<760?14:22;p.setBorder(new EmptyBorder(pad,pad,pad+5,pad));p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,Integer.MAX_VALUE));
        JLabel h=new JLabel(title);h.setFont(Tema.baslik());h.setForeground(fg());h.setHorizontalAlignment(SwingConstants.LEFT);h.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        String safe=subtitle.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
        JLabel sub=new JLabel("<html><div style='width:"+Math.max(260,availableContentWidth()-25)+"px'>"+safe+"</div></html>");sub.setFont(F);sub.setForeground(muted());sub.setHorizontalAlignment(SwingConstants.LEFT);sub.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        p.add(h);p.add(Box.createVerticalStrut(5));p.add(sub);p.add(Box.createVerticalStrut(17));return p;
    }
    private KartPanelTasarimi card(){KartPanelTasarimi p=new KartPanelTasarimi();p.setBackground(surface());return p;}
    private JLabel label(String t,int size,boolean bold){JLabel l=new JLabel(t);l.setForeground(fg());l.setFont(new Font("Segoe UI",bold?Font.BOLD:Font.PLAIN,Math.max(11,size)));return l;}
    private JButton primary(String t){ModernButon b=new ModernButon(t,accent(),Tema.primaryHover());b.setForeground(Tema.koyuMu()?new Color(25,39,43):Color.WHITE);return b;}
    private JButton secondary(String t){JButton b=new JButton(t);b.setFont(Tema.medium());b.setForeground(fg());b.setBackground(surface());b.setBorder(new LineBorder(Tema.kenarlik(),1,true));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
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
    private List<Map<String,Object>> previewRows(String type){List<Map<String,Object>> l=new ArrayList<>();if(type.equals("patients")){String[][] a={{"1","Ayşe Yılmaz","10000000001","0532 111 22 33","A Rh+","Standart","168","62","Yok","-"},{"2","Mehmet Demir","10000000002","0533 444 55 66","0 Rh+","Standart","175","81","Penisilin","Hipertansiyon"},{"3","Ece Kaya","10000000003","0535 777 88 99","B Rh+","Standart","120","28","Yok","-"}};for(String[] x:a)l.add(map("id",x[0],"ad_soyad",x[1],"tc_no",x[2],"telefon",x[3],"kan_grubu",x[4],"acil_durum",x[5],"boy_cm",x[6],"kilo_kg",x[7],"alerji_durumu",x[8],"kronik_not",x[9]));}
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

    private JPanel dashboardPage(){
        JPanel p=pageBase((preview?"VitaCore Klinik’e hoş geldiniz":"Günaydın, "+session.fullName().split(" ")[0]+"!"),
                "Günlük klinik operasyonlarınızı, hasta akışını ve hizmet performansını yönetin.");

        // Website ana sayfasındaki görsel hiyerarşi masaüstü Swing'e uyarlanır.
        int contentWidth=availableContentWidth();
        int heroPhotoWidth=Math.min(360,Math.max(210,contentWidth/3));
        int heroPhotoHeight=contentWidth<760?190:220;
        int heroTextWidth=Math.max(200,Math.min(440,contentWidth-heroPhotoWidth-80));
        int heroHeadlineSize=contentWidth<680?24:29;
        JPanel hero=new ArkaPlanTasarimi(Tema.heroStart(),Tema.heroEnd());
        hero.setLayout(new BorderLayout(18,0)); hero.setBorder(new EmptyBorder(0,0,0,0));
        hero.setPreferredSize(new Dimension(1050,220)); hero.setMaximumSize(new Dimension(Integer.MAX_VALUE,220));
        JPanel heroCopy=new JPanel(); heroCopy.setOpaque(false); heroCopy.setBorder(new EmptyBorder(15,24,15,12));
        heroCopy.setLayout(new BoxLayout(heroCopy,BoxLayout.Y_AXIS));
        JLabel eyebrow=new JLabel("VITACORE KLİNİK  ·  SAĞLIKTA GÜVENİN ADRESİ"); eyebrow.setForeground(Tema.heroAccent()); eyebrow.setFont(new Font("Segoe UI",Font.BOLD,10));
        JLabel headline=new JLabel("Sağlığınız her zaman"); headline.setForeground(Color.WHITE); headline.setFont(new Font("Segoe UI",Font.BOLD,heroHeadlineSize));
        JLabel headline2=new JLabel("önceliğimiz."); headline2.setForeground(Tema.heroAccent()); headline2.setFont(new Font("Segoe UI",Font.BOLD,heroHeadlineSize));
        JLabel desc=new JLabel("<html><div style='width:"+heroTextWidth+"px;color:#EBF0ED'>Uzman hekim kadromuz ve hasta odaklı yaklaşımımızla<br>sağlığınız için yanınızdayız.</div></html>"); desc.setFont(new Font("Segoe UI",Font.PLAIN,13));
        JPanel heroActions=new JPanel(new FlowLayout(FlowLayout.LEFT,9,0)); heroActions.setOpaque(false); heroActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton book=primary(contentWidth<760?"Randevu Al":"Randevu Oluştur"); book.addActionListener(e->showPage("appointments"));
        JButton explore=heroOutline(contentWidth<760?"Doktorları Gör  →":"Doktorlarımızı Keşfet  →"); explore.addActionListener(e->showPage("doctors")); heroActions.add(book); heroActions.add(explore);
        heroCopy.add(eyebrow); heroCopy.add(Box.createVerticalStrut(8)); heroCopy.add(headline); heroCopy.add(headline2); heroCopy.add(Box.createVerticalStrut(7)); heroCopy.add(desc); heroCopy.add(Box.createVerticalStrut(10)); heroCopy.add(heroActions);
        hero.add(heroCopy,BorderLayout.CENTER);
        JPanel heroVisual=new JPanel(new BorderLayout());heroVisual.setPreferredSize(new Dimension(heroPhotoWidth,heroPhotoHeight));
        JLabel heroPhoto=new JLabel(loadImage("assets/brand/home-consultation.png",heroPhotoWidth,heroPhotoHeight-24));heroPhoto.setHorizontalAlignment(SwingConstants.CENTER);heroPhoto.setOpaque(true);heroPhoto.setBackground(Tema.yuzey3());heroVisual.add(heroPhoto,BorderLayout.CENTER);
        JLabel heroPhotoNote=label("Temsili klinik görseli",9,true);heroPhotoNote.setForeground(Color.WHITE);heroPhotoNote.setOpaque(true);heroPhotoNote.setBackground(new Color(17,29,55));heroPhotoNote.setBorder(new EmptyBorder(4,8,4,8));heroVisual.add(heroPhotoNote,BorderLayout.SOUTH);hero.add(heroVisual,BorderLayout.EAST);
        p.add(hero); p.add(Box.createVerticalStrut(14));

        // Kurumun yapay olarak oluşturulmuş dış cephe görseli ve hızlı erişim alanı.
        if(preview || session.isPatient()){
            KartPanelTasarimi clinicFeature=card(); clinicFeature.setLayout(new BorderLayout(14,0));
            JLabel exterior=new JLabel(loadImage("assets/brand/vitacore-clinic-exterior.png",300,150));
            exterior.setPreferredSize(new Dimension(300,150)); clinicFeature.add(exterior,BorderLayout.WEST);
            JPanel clinicCopy=new JPanel(); clinicCopy.setOpaque(false); clinicCopy.setLayout(new BoxLayout(clinicCopy,BoxLayout.Y_AXIS));
            clinicCopy.add(label("VitaCore Klinik'i keşfedin",17,true));
            clinicCopy.add(Box.createVerticalStrut(6));
            clinicCopy.add(label("Modern klinik binamız, polikliniklerimiz ve hasta odaklı hizmet anlayışımız.",11,false));
            clinicCopy.add(Box.createVerticalStrut(9));
            JPanel clinicActions=new JPanel(new FlowLayout(FlowLayout.LEFT,7,0)); clinicActions.setOpaque(false);
            JButton aboutBtn=secondary("Kliniğimizi Tanıyın"); aboutBtn.addActionListener(e->showPage("about"));
            JButton infoBtn=secondary("Sağlık Bilgi Merkezi"); infoBtn.addActionListener(e->showPage("news"));
            clinicActions.add(aboutBtn); clinicActions.add(infoBtn); clinicCopy.add(clinicActions);
            clinicFeature.add(clinicCopy,BorderLayout.CENTER); p.add(clinicFeature); p.add(Box.createVerticalStrut(12));
        }

        // Başhekim tanıtımı: demo kataloğundaki mevcut hekimlerden biri seçilmiştir.
        // Kurumsal kullanımda bu atama yönetici panelinden değiştirilebilir.
        if(preview){
            JPanel chief=chiefPhysicianFeature();
            p.add(chief); p.add(Box.createVerticalStrut(14));
        }

        // Öne çıkan hizmetler: web sitesindeki görselli poliklinik şeridi.
        JPanel serviceWrap=card(); serviceWrap.setLayout(new BorderLayout(0,10));
        JPanel serviceHead=new JPanel(new BorderLayout()); serviceHead.setOpaque(false);
        serviceHead.add(label("Hizmetlerimiz",17,true),BorderLayout.WEST);
        JButton allDept=secondary("Tüm poliklinikler  →"); allDept.addActionListener(e->showPage("departments")); serviceHead.add(allDept,BorderLayout.EAST); serviceWrap.add(serviceHead,BorderLayout.NORTH);
        JPanel services=new JPanel(responsiveGrid(130,6,8,8)); services.setOpaque(false);
        String[][] serviceData={{"Kardiyoloji","cardiology.jpg","♥"},{"Dahiliye","internal.jpg","✚"},{"KBB","ent.jpg","◖"},{"Ortopedi","orthopedics.jpg","⌁"},{"Dermatoloji","dermatology.jpg","✧"},{"Çocuk Sağlığı","pediatrics.jpg","☺"}};
        Color[] serviceColors={Tema.mercan(),Tema.turkuaz(),Tema.mor(),Tema.amber(),Tema.mavi(),Tema.yesil()};
        for(int si=0;si<serviceData.length;si++){String[] d=serviceData[si];JPanel tile=new JPanel(new BorderLayout(0,5));tile.setBackground(Tema.accentSurface(serviceColors[si]));tile.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(7,7,8,7)));tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));JLabel pic=new JLabel(loadImage("assets/departments/"+d[1],100,58));pic.setHorizontalAlignment(SwingConstants.CENTER);tile.add(pic,BorderLayout.CENTER);JLabel name=label(d[0],11,true);name.setHorizontalAlignment(SwingConstants.CENTER);name.setForeground(serviceColors[si]);tile.add(name,BorderLayout.SOUTH);tile.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){showPage("departments");}});services.add(tile);}
        serviceWrap.add(services,BorderLayout.CENTER); p.add(serviceWrap); p.add(Box.createVerticalStrut(12));

        Map<String,Integer> stats=new LinkedHashMap<>();
        if(db!=null&&!preview){try{if(session.isPatient())stats=session.patientId()==null?Map.of():db.dashboardStatsForPatient(session.patientId());else if(session.isDoctor())stats=session.doctorId()==null?Map.of():db.dashboardStatsForDoctor(session.doctorId());else stats=db.dashboardStats();}catch(Exception e){status("İstatistikler yüklenemedi: "+e.getMessage());}}
        else{stats.put("patients",session.isPatient()?1:session.isDoctor()?18:1284);stats.put("today",session.isPatient()?1:session.isDoctor()?6:42);stats.put("waiting",session.isPatient()?1:session.isDoctor()?3:8);stats.put("completed",session.isPatient()?2:session.isDoctor()?3:27);stats.put("doctors",30);stats.put("departments",10);}
        JPanel kpis=new JPanel(responsiveGrid(190,4,11,11));kpis.setOpaque(false);kpis.setMaximumSize(new Dimension(Integer.MAX_VALUE,96));
        String firstMetric=session.isPatient()?"SAĞLIK DOSYANIZ":session.isDoctor()?"HASTALARIM":"KAYITLI HASTA";
        String thirdMetric=session.isPatient()?"BEKLEYEN RANDEVU":session.isDoctor()?"BEKLEYEN RANDEVU":"BEKLEYEN HASTA";
        String firstDesc=session.isPatient()?"Kişisel kayıt":session.isDoctor()?"Size bağlı hasta":"Toplam hasta kaydı";
        String lastDesc=session.isPatient()?"Tamamlanan randevu":session.isDoctor()?"Tamamlanan muayene":"Bugünkü muayene";
        if(preview){
            kpis.add(kpi("UZMAN HEKİM","30","Farklı branşlarda uzman kadro",Tema.mavi(),"DR"));
            kpis.add(kpi("POLİKLİNİK","10","Sağlık hizmeti alanı",Tema.turkuaz(),"PL"));
            kpis.add(kpi("SAĞLIK DOSYASI","Kişisel","Bilgileriniz tek yerde",Tema.mor(),"SD"));
            kpis.add(kpi("RANDEVU","Kolay","Hesabınızla planlayın",Tema.mercan(),"RN"));
        }else{
            kpis.add(kpi(firstMetric,String.valueOf(stats.getOrDefault("patients",0)),firstDesc,Tema.turkuaz(),"HS"));
            kpis.add(kpi("BUGÜNKÜ RANDEVU",String.valueOf(stats.getOrDefault("today",0)),"Günlük plan",Tema.mavi(),"RN"));
            kpis.add(kpi(thirdMetric,String.valueOf(stats.getOrDefault("waiting",0)),session.isPatient()?"Onay bekleyen":session.isDoctor()?"İşlem bekleyen":"Sırasını bekliyor",Tema.mor(),"BK"));
            kpis.add(kpi("TAMAMLANAN",String.valueOf(stats.getOrDefault("completed",0)),lastDesc,Tema.mercan(),"✓"));
        }
        p.add(kpis); p.add(Box.createVerticalStrut(10));
        int pendingLabs=0,activeDoctors=0;
        try{List<Map<String,Object>> labRows=getRows("labs","");for(Map<String,Object> lr:labRows){String st=str(lr,"durum").toLowerCase(Locale.ROOT);if(st.contains("bekle")||st.contains("onay"))pendingLabs++;}activeDoctors=getRows("doctors","").size();}catch(Exception ignored){}
        if(preview){pendingLabs=6;activeDoctors=30;}
        JPanel opsKpis=new JPanel(responsiveGrid(190,3,10,10));opsKpis.setOpaque(false);
        opsKpis.add(kpi("BEKLEYEN TAHLİL",String.valueOf(pendingLabs),"Sonuç / değerlendirme bekliyor",Tema.mercan(),"LB"));
        opsKpis.add(kpi("DOKTOR KADROSU",String.valueOf(activeDoctors),"Kayıtlı uzman hekim",Tema.mavi(),"DR"));
        JButton queueShortcut=secondary("Hasta sıra ve çağrı ekranı  →");queueShortcut.addActionListener(e->showPage("queue"));
        JPanel shortcut=new JPanel(new BorderLayout());shortcut.setOpaque(false);shortcut.add(queueShortcut,BorderLayout.CENTER);opsKpis.add(shortcut);
        p.add(opsKpis); p.add(Box.createVerticalStrut(14));

        // Görsel yönetim özeti: demo verileri açıkça örnek olarak etiketlenir.
        JPanel insightRow=new JPanel(responsiveGrid(availableContentWidth()<850?620:430,2,13,13));insightRow.setOpaque(false);
        KartPanelTasarimi flow=card();flow.setLayout(new BorderLayout(0,8));
        JPanel flowHead=new JPanel(new BorderLayout());flowHead.setOpaque(false);
        flowHead.add(label("Haftalık Klinik Akışı",15,true),BorderLayout.WEST);
        JLabel sampleTag=label("TEMSİLİ HAFTALIK DAĞILIM",9,true);sampleTag.setForeground(Tema.mavi());flowHead.add(sampleTag,BorderLayout.EAST);
        flow.add(flowHead,BorderLayout.NORTH);flow.add(new WeeklyChart(),BorderLayout.CENTER);flow.setPreferredSize(new Dimension(450,148));
        KartPanelTasarimi highlights=card();highlights.setLayout(new BoxLayout(highlights,BoxLayout.Y_AXIS));
        highlights.add(label("Klinik Bilgi Merkezi & Duyurular",15,true));highlights.add(Box.createVerticalStrut(9));
        highlights.add(dashboardBullet("30 uzman hekim", "Farklı uzmanlık alanlarında hizmet", Tema.mavi()));
        highlights.add(Box.createVerticalStrut(7));highlights.add(dashboardBullet("10 poliklinik", "Fotoğraflı bölüm tanıtımları ve hizmet bilgileri", Tema.turkuaz()));
        highlights.add(Box.createVerticalStrut(7));highlights.add(dashboardBullet("Hasta odaklı süreç", "Randevu, muayene ve laboratuvar tek merkezde", Tema.mercan()));
        highlights.add(Box.createVerticalStrut(7));highlights.add(dashboardBullet("Bilgilendirme", "Poliklinik hizmetleri ve başvuru alanları güncellendi", Tema.amber()));
        highlights.add(Box.createVerticalStrut(8));
        JButton departmentsShortcut=secondary("Poliklinik bilgilerini incele  →");departmentsShortcut.setAlignmentX(Component.LEFT_ALIGNMENT);departmentsShortcut.addActionListener(e->showPage("departments"));highlights.add(departmentsShortcut);
        insightRow.add(flow);insightRow.add(highlights);p.add(insightRow);p.add(Box.createVerticalStrut(14));

        JPanel operations=new JPanel(responsiveGrid(availableContentWidth()<850?620:430,2,13,13));operations.setOpaque(false);
        KartPanelTasarimi today=card();today.setLayout(new BorderLayout(0,9));
        JPanel todayHead=new JPanel(new BorderLayout());todayHead.setOpaque(false);todayHead.add(label("Bugünün Randevuları",16,true),BorderLayout.WEST);
        JButton see=secondary("Tümünü Gör  →");see.addActionListener(e->showPage("appointments"));todayHead.add(see,BorderLayout.EAST);today.add(todayHead,BorderLayout.NORTH);
        DefaultTableModel m=tableModel("SAAT","HASTA","DOKTOR","DURUM");List<Map<String,Object>> rows=List.of();
        try{if(db!=null&&!preview){if(session.isPatient())rows=session.patientId()==null?List.of():db.todayAppointmentsForPatient(session.patientId());else if(session.isDoctor())rows=session.doctorId()==null?List.of():db.todayAppointmentsForDoctor(session.doctorId());else rows=db.todayAppointments();}
        else rows=session.isPatient()?List.of(map("saat","09:00","hasta","Siz","doktor","Uzm. Dr. Elif Kaya","durum","bekliyor")):session.isDoctor()?List.of(map("saat","09:00","hasta","Ayşe Yılmaz","doktor",session.fullName(),"durum","bekliyor"),map("saat","09:30","hasta","Mehmet Demir","doktor",session.fullName(),"durum","muayenede")):List.of(map("saat","09:00","hasta","Ayşe Yılmaz","doktor","Uzm. Dr. Elif Kaya","durum","bekliyor"),map("saat","09:30","hasta","Mehmet Demir","doktor","Doç. Dr. Kerem Demir","durum","muayenede"),map("saat","10:00","hasta","Ece Kaya","doktor","Prof. Dr. Aylin Demir","durum","bekliyor"));}catch(Exception ignored){}
        if(session.isDoctor()&&!preview){List<Map<String,Object>> masked=new ArrayList<>();for(Map<String,Object> rr:rows){Map<String,Object> copy=new LinkedHashMap<>(rr);copy.put("hasta",maskedPatientName(str(rr,"hasta")));masked.add(copy);}rows=masked;}
        if(preview){
            JPanel bookingInfo=new JPanel();bookingInfo.setOpaque(false);bookingInfo.setLayout(new BoxLayout(bookingInfo,BoxLayout.Y_AXIS));
            JLabel infoTitle=label("Randevu planınızı kolayca oluşturun",16,true);infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel infoText=label("<html><div style='width:330px'>İhtiyacınıza uygun polikliniği ve uzman hekimi keşfedin. Randevu oluşturmak için hesabınızla giriş yapmanız yeterli.</div></html>",11,false);infoText.setForeground(muted());infoText.setAlignmentX(Component.LEFT_ALIGNMENT);
            bookingInfo.add(Box.createVerticalStrut(8));bookingInfo.add(infoTitle);bookingInfo.add(Box.createVerticalStrut(8));bookingInfo.add(infoText);bookingInfo.add(Box.createVerticalStrut(12));
            JPanel steps=new JPanel(new GridLayout(1,3,7,0));steps.setOpaque(false);steps.add(infoPill("01","Branş seçin",Tema.mavi()));steps.add(infoPill("02","Hekim seçin",Tema.mor()));steps.add(infoPill("03","Saat belirleyin",Tema.yesil()));bookingInfo.add(steps);bookingInfo.add(Box.createVerticalStrut(12));
            JButton start=primary("Randevu Al  →");start.setAlignmentX(Component.LEFT_ALIGNMENT);start.addActionListener(e->showPage("appointments"));bookingInfo.add(start);today.add(bookingInfo,BorderLayout.CENTER);
        }else{setRows(m,rows,"saat","hasta","doktor","durum");TabloTasarimi t=table(m);today.add(new JScrollPane(t),BorderLayout.CENTER);}
        operations.add(today);

        KartPanelTasarimi quick=card();quick.setLayout(new BorderLayout(0,10));quick.add(label("Hızlı İşlemler",16,true),BorderLayout.NORTH);JPanel qg=new JPanel(new GridLayout(2,2,9,9));qg.setOpaque(false);
        if(preview){qg.add(actionTile("▦","Randevu Al","Randevu için giriş yapın",()->showPage("appointments")));qg.add(actionTile("DR","Doktorlarımız","Uzman hekimleri keşfedin",()->showPage("doctors")));qg.add(actionTile("PL","Poliklinikler","Hizmet alanlarını inceleyin",()->showPage("departments")));qg.add(actionTile("GI","Giriş Yap","Hesabınızla devam edin",()->openAccessDialog(null,false)));}
        else if(session.isPatient()){qg.add(actionTile("▦","Randevularım","Randevu planınızı görüntüleyin",()->showPage("appointments")));qg.add(actionTile("♡","Sağlık Dosyam","Kişisel sağlık kayıtlarınız",()->showPage("health")));qg.add(actionTile("⚗","Tahlillerim","Laboratuvar sonuçlarınız",()->showPage("labs")));qg.add(actionTile("✦","Sağlıklı Yaşam","Günlük önerilerinizi alın",()->showPage("wellness")));}
        else if(session.isDoctor()){qg.add(actionTile("▦","Randevularım","Günlük hasta planı",()->showPage("appointments")));qg.add(actionTile("✚","Muayene","Klinik değerlendirme",()->showPage("examination")));qg.add(actionTile("⚗","Tahlil","Sonuçları görüntüleyin",()->showPage("labs")));qg.add(actionTile("♡","Hasta Dosyası","İlişkili hasta kayıtları",()->showPage("health")));}
        else{qg.add(actionTile("＋","Yeni Hasta","Hasta kaydı oluştur",()->openPatientDialog(null)));qg.add(actionTile("▦","Yeni Randevu","Randevu planla",()->showPage("appointments")));qg.add(actionTile("✚","Muayene Başlat","Klinik değerlendirme",()->showPage("examination")));qg.add(actionTile("⚗","Tahlil Sonucu","Sonuç girişi",()->showPage("labs")));}
        quick.add(qg,BorderLayout.CENTER);operations.add(quick);p.add(operations);p.add(Box.createVerticalStrut(14));

        // Öne çıkan hekimler fotoğraflı kartlar halinde; profil ve doktor kadrosu aynı fotoğraf anahtarını kullanır.
        KartPanelTasarimi doctors=card();doctors.setLayout(new BorderLayout(0,10));JPanel doctorHead=new JPanel(new BorderLayout());doctorHead.setOpaque(false);doctorHead.add(label("Öne Çıkan Hekimler",17,true),BorderLayout.WEST);JButton allDoctors=secondary("Tüm hekimleri gör  →");allDoctors.addActionListener(e->showPage("doctors"));doctorHead.add(allDoctors,BorderLayout.EAST);doctors.add(doctorHead,BorderLayout.NORTH);
        JPanel doctorGrid=new JPanel(responsiveGrid(190,4,10,10));doctorGrid.setOpaque(false);List<DoktorKatalogu.DoktorSeed> seeds=DoktorKatalogu.all();
        for(int i=0;i<Math.min(4,seeds.size());i++){DoktorKatalogu.DoktorSeed d=seeds.get(i);JPanel dc=new JPanel(new BorderLayout(0,5));dc.setBackground(soft());dc.setBorder(new EmptyBorder(7,7,8,7));JLabel portrait=new JLabel(loadImage("assets/doctors/doctor-"+d.fotoNo()+".jpg",150,132));portrait.setHorizontalAlignment(SwingConstants.CENTER);dc.add(portrait,BorderLayout.CENTER);JPanel details=new JPanel();details.setOpaque(false);details.setLayout(new BoxLayout(details,BoxLayout.Y_AXIS));JLabel dn=label(d.unvan()+" "+d.ad(),11,true);dn.setAlignmentX(Component.LEFT_ALIGNMENT);JLabel dp=label(d.poliklinik(),10,false);dp.setForeground(muted());dp.setAlignmentX(Component.LEFT_ALIGNMENT);details.add(dn);details.add(Box.createVerticalStrut(3));details.add(dp);dc.add(details,BorderLayout.SOUTH);dc.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));dc.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){showPage("doctors");}});doctorGrid.add(dc);}
        doctors.add(doctorGrid,BorderLayout.CENTER);p.add(doctors);p.add(Box.createVerticalStrut(14));

        JPanel bottom=new JPanel(responsiveGrid(availableContentWidth()<850?620:420,2,13,13));bottom.setOpaque(false);
        KartPanelTasarimi wellness=card();wellness.setLayout(new BorderLayout(12,0));wellness.add(new JLabel(loadImage("assets/departments/nutrition.jpg",160,116)),BorderLayout.WEST);JPanel wellnessText=new JPanel();wellnessText.setOpaque(false);wellnessText.setLayout(new BoxLayout(wellnessText,BoxLayout.Y_AXIS));wellnessText.add(label("Sağlıklı Yaşam",16,true));wellnessText.add(Box.createVerticalStrut(6));JLabel wt=label("Su, hareket, uyku ve beslenme hedeflerinizi takip edin.",11,false);wt.setForeground(muted());wellnessText.add(wt);wellnessText.add(Box.createVerticalStrut(9));JButton wl=primary("Kişisel önerilerimi gör  →");wl.addActionListener(e->showPage("wellness"));wellnessText.add(wl);wellness.add(wellnessText,BorderLayout.CENTER);bottom.add(wellness);
        KartPanelTasarimi clinic=card();clinic.setLayout(new BorderLayout(12,0));clinic.add(new JLabel(loadImage("assets/brand/home-clinic.jpg",160,116)),BorderLayout.WEST);JPanel ct=new JPanel();ct.setOpaque(false);ct.setLayout(new BoxLayout(ct,BoxLayout.Y_AXIS));ct.add(label("VitaCore Klinik",16,true));ct.add(Box.createVerticalStrut(6));JLabel cdesc=label("30 uzman hekim · 10 poliklinik · Hasta odaklı bakım",11,false);cdesc.setForeground(muted());ct.add(cdesc);ct.add(Box.createVerticalStrut(9));JButton about=secondary("Kliniğimizi tanıyın  →");about.addActionListener(e->showPage("about"));ct.add(about);clinic.add(ct,BorderLayout.CENTER);bottom.add(clinic);
        p.add(bottom);p.add(Box.createVerticalStrut(16));

        // Kurumsal web tasarımındaki görsel hikâye bölümü: klinik, uzman ekip ve tanı altyapısı.
        JPanel storyHead=new JPanel(new BorderLayout());storyHead.setOpaque(false);storyHead.add(label("VitaCore'de sağlık deneyimi",18,true),BorderLayout.WEST);
        JLabel storySub=label("İhtiyacınız olan sağlık hizmetine güvenle ulaşın.",11,false);storySub.setForeground(muted());storyHead.add(storySub,BorderLayout.EAST);p.add(storyHead);p.add(Box.createVerticalStrut(10));
        JPanel storyGrid=new JPanel(responsiveGrid(230,3,12,12));storyGrid.setOpaque(false);
        storyGrid.add(homeStoryCard("Uzman hekim kadrosu","Farklı branşlarda deneyimli hekimlerimizle tanışın.","assets/doctors/doctor-7.jpg",Tema.mor(),"Doktorları Keşfet",()->showPage("doctors")));
        storyGrid.add(homeStoryCard("Size uygun poliklinik","Uzmanlık alanlarını inceleyin ve doğru bölümü keşfedin.","assets/departments/cardiology.jpg",Tema.mercan(),"Poliklinikleri Gör",()->showPage("departments")));
        storyGrid.add(homeStoryCard("Modern klinik ortamı","Hasta konforunu ve güvenli hizmeti ön planda tutuyoruz.","assets/brand/home-clinic.jpg",Tema.turkuaz(),"Hakkımızda",()->showPage("about")));
        p.add(storyGrid);p.add(Box.createVerticalStrut(22));p.add(websiteFooter());return p;
    }
    private JPanel websiteFooter(){
        JPanel footer=new JPanel(new BorderLayout(18,14));footer.setBackground(new Color(20,43,67));footer.setBorder(new EmptyBorder(22,22,16,22));
        JPanel columns=new JPanel(responsiveGrid(145,4,18,8));columns.setOpaque(false);
        columns.add(footerColumn("VITACORE KLİNİK","Sağlığınız her zaman önceliğimiz.",new String[][]{{"Hakkımızda","about"},{"Misyon ve değerler","about"},{"Doktor kadromuz","doctors"}}));
        columns.add(footerColumn("HİZMETLER","Uzmanlık alanlarımız",new String[][]{{"Poliklinikler","departments"},{"Randevu al","appointments"},{"Sağlık bilgi merkezi","news"}}));
        columns.add(footerColumn("HASTALARIMIZ","Dijital hizmetler",new String[][]{{"Hasta sağlık dosyası","health"},{"Tahlil sonuçları","labs"},{"Sıkça sorulan sorular","faq"}}));
        columns.add(footerColumn("İLETİŞİM","Bize ulaşın",new String[][]{{"İletişim bilgileri","contact"},{"İletişim formu","contact"},{"Geri bildirim","reviews"}}));
        footer.add(columns,BorderLayout.CENTER);
        JLabel legal=new JLabel("© 2026 VitaCore Klinik  ·  Gizlilik  ·  Kişisel Verilerin Korunması  ·  Kullanım Koşulları     |     Kurumsal iletişim bilgileri demo ortamında örnektir.");legal.setForeground(new Color(196,215,229));legal.setFont(new Font("Segoe UI",Font.PLAIN,10));legal.setBorder(new MatteBorder(1,0,0,0,new Color(65,91,116)));footer.add(legal,BorderLayout.SOUTH);return footer;
    }
    private JPanel footerColumn(String heading,String intro,String[][] links){
        JPanel c=new JPanel();c.setOpaque(false);c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));
        JButton toggle=new JButton(heading+"  ▾");toggle.setHorizontalAlignment(SwingConstants.LEFT);toggle.setForeground(new Color(111,225,213));toggle.setFont(new Font("Segoe UI",Font.BOLD,12));toggle.setBorder(new EmptyBorder(4,0,5,0));toggle.setContentAreaFilled(false);toggle.setFocusPainted(false);toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));c.add(toggle);
        JLabel d=new JLabel("<html><div style='color:#D8E5EF'>"+intro+"</div></html>");d.setFont(new Font("Segoe UI",Font.PLAIN,10));c.add(d);
        JPanel linkPanel=new JPanel();linkPanel.setOpaque(false);linkPanel.setLayout(new BoxLayout(linkPanel,BoxLayout.Y_AXIS));
        for(String[] link:links){JButton b=new JButton(link[0]+"  →");b.setHorizontalAlignment(SwingConstants.LEFT);b.setForeground(Color.WHITE);b.setBackground(new Color(20,43,67));b.setBorder(new EmptyBorder(4,0,4,0));b.setFont(new Font("Segoe UI",Font.PLAIN,11));b.setFocusPainted(false);b.setContentAreaFilled(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->showPage(link[1]));linkPanel.add(b);}
        linkPanel.setVisible(false);c.add(linkPanel);toggle.addActionListener(e->{boolean open=!linkPanel.isVisible();linkPanel.setVisible(open);toggle.setText(heading+(open?"  ▴":"  ▾"));c.revalidate();c.repaint();});return c;
    }
    private JPanel dashboardBullet(String title,String detail,Color accent){
        JPanel row=new JPanel(new BorderLayout(10,2));row.setOpaque(false);
        JLabel mark=new JLabel("●");mark.setForeground(accent);mark.setFont(new Font("Segoe UI",Font.BOLD,15));row.add(mark,BorderLayout.WEST);
        JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));
        JLabel h=label(title,12,true);h.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel d=label(detail,10,false);d.setForeground(muted());d.setAlignmentX(Component.LEFT_ALIGNMENT);
        copy.add(h);copy.add(Box.createVerticalStrut(2));copy.add(d);row.add(copy,BorderLayout.CENTER);return row;
    }
    /** Sofistike, yüksek kontrastlı haftalık sütun grafiği. Değerler demo/temsili veridir. */
    private static final class WeeklyChart extends JPanel {
        private final int[] values={42,58,49,76,63,88,71};
        private final String[] days={"Pzt","Sal","Çar","Per","Cum","Cmt","Paz"};
        WeeklyChart(){
            setOpaque(false);
            setPreferredSize(new Dimension(390,166));
            setMinimumSize(new Dimension(250,145));
            setToolTipText("Haftalık örnek hasta/randevu yoğunluğu; gerçek rapor verisi değildir.");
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
        JPanel body=new JPanel();body.setOpaque(false);body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));JLabel h=label(title,14,true);h.setAlignmentX(Component.LEFT_ALIGNMENT);JLabel d=label("<html><div style='width:220px'>"+description+"</div></html>",10,false);d.setForeground(muted());d.setAlignmentX(Component.LEFT_ALIGNMENT);body.add(h);body.add(Box.createVerticalStrut(5));body.add(d);body.add(Box.createVerticalStrut(8));JButton b=secondary(action+"  →");b.setForeground(tint);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.addActionListener(e->click.run());body.add(b);c.add(body,BorderLayout.CENTER);return c;
    }

    private JButton heroOutline(String text){JButton b=new JButton(text);b.setFont(new Font("Segoe UI",Font.BOLD,12));b.setForeground(Color.WHITE);b.setOpaque(false);b.setContentAreaFilled(false);b.setBorder(new CompoundBorder(new LineBorder(Tema.heroAccent(),1,true),new EmptyBorder(6,10,6,10)));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}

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

    private JPanel patientsPage(){JPanel p=pageBase("Hasta Yönetimi","Hasta kayıtlarını arayın, düzenleyin ve temel sağlık bilgilerini yönetin.");JPanel tools=new JPanel(new BorderLayout(9,0));tools.setOpaque(false);JTextField search=field(25);search.setToolTipText("Ad, soyad, T.C. veya telefon");JButton add=primary("＋ Yeni Hasta");add.setVisible(!session.isDoctor());tools.add(search,BorderLayout.CENTER);if(!session.isDoctor())tools.add(add,BorderLayout.EAST);p.add(tools);p.add(Box.createVerticalStrut(12));DefaultTableModel m=tableModel("ID","HASTA","T.C. KİMLİK NO","TELEFON","KAN GRUBU","ÖNCELİK","BOY","KİLO","ALERJİ","KRONİK DURUM");TabloTasarimi t=table(m);JScrollPane sc=new JScrollPane(t);sc.setPreferredSize(new Dimension(950,430));p.add(sc);Runnable reload=()->{List<Map<String,Object>> r=getRows("patients",search.getText());setRows(m,r,"id","ad_soyad","tc_no","telefon","kan_grubu","acil_durum","boy_cm","kilo_kg","alerji_durumu","kronik_not");};search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){reload.run();}public void removeUpdate(DocumentEvent e){reload.run();}public void changedUpdate(DocumentEvent e){reload.run();}});if(!session.isDoctor())add.addActionListener(e->openPatientDialog(reload));JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setOpaque(false);JButton edit=secondary("Seçili Kaydı Düzenle");edit.addActionListener(e->{int row=t.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Önce bir hasta seçin.");return;}int id=Integer.parseInt(String.valueOf(m.getValueAt(t.convertRowIndexToModel(row),0)));try{if(preview){JOptionPane.showMessageDialog(this,"Önizleme modunda düzenleme kapalıdır. Gerçek MySQL bağlantısıyla giriş yapın.");return;}Map<String,Object> record=db==null?null:db.queryOne("SELECT * FROM hastalar WHERE id=?",id);openPatientDialogWithRecord(record,reload);}catch(Exception ex){error("Hasta yüklenemedi",ex);}});edit.setVisible(!session.isDoctor());actions.add(edit);JButton visits=secondary("Geçmiş Başvuruları Gör");visits.addActionListener(e->{int row=t.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Önce bir hasta seçin.");return;}int id=Integer.parseInt(String.valueOf(m.getValueAt(t.convertRowIndexToModel(row),0)));showPatientVisits(id);});actions.add(visits);p.add(actions);reload.run();return p;}
    private void openPatientDialog(Runnable after){if(preview){JOptionPane.showMessageDialog(this,"Önizleme modunda kayıt işlemleri devre dışıdır.");return;}openPatientDialogWithRecord(null,after);}
    private void openPatientDialogWithRecord(Map<String,Object> record,Runnable after){JTextField tc=field(18),ad=field(18),soyad=field(18),birth=field(18),phone=field(18),height=field(18),weight=field(18),allergy=field(18),chronic=field(18);JComboBox<String> gender=new JComboBox<>(new String[]{"K","E"}),blood=new JComboBox<>(new String[]{"A Rh+","A Rh-","B Rh+","B Rh-","AB Rh+","AB Rh-","0 Rh+","0 Rh-"}),priority=new JComboBox<>(new String[]{"Standart","Öncelikli","Acil"});
        if(record!=null){tc.setText(str(record,"tc_no"));ad.setText(str(record,"ad"));soyad.setText(str(record,"soyad"));birth.setText(str(record,"dogum_tarihi"));phone.setText(str(record,"telefon"));height.setText(str(record,"boy_cm"));weight.setText(str(record,"kilo_kg"));allergy.setText(str(record,"alerji_durumu"));chronic.setText(str(record,"kronik_not"));gender.setSelectedItem(str(record,"cinsiyet"));blood.setSelectedItem(str(record,"kan_grubu"));priority.setSelectedItem(str(record,"acil_durum"));}
        JPanel form=new JPanel(new GridLayout(0,2,12,9));form.setPreferredSize(new Dimension(550,400));form.add(formField("T.C. Kimlik No",tc));form.add(formField("Telefon",phone));form.add(formField("Ad",ad));form.add(formField("Soyad",soyad));form.add(formField("Doğum Tarihi (YYYY-AA-GG)",birth));form.add(formField("Cinsiyet",gender));form.add(formField("Kan Grubu",blood));form.add(formField("Acil Durum",priority));form.add(formField("Boy (cm)",height));form.add(formField("Kilo (kg)",weight));form.add(formField("Alerjiler",allergy));form.add(formField("Kronik Durum",chronic));int res=JOptionPane.showConfirmDialog(this,new JScrollPane(form),record==null?"Yeni Hasta Kaydı":"Hasta Kaydını Düzenle",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);if(res!=JOptionPane.OK_OPTION)return;
        try{if(db==null||preview){JOptionPane.showMessageDialog(this,"Önizleme modunda kayıt yapılamaz.");return;}if(tc.getText().trim().length()!=11||ad.getText().isBlank()||soyad.getText().isBlank()||birth.getText().isBlank()||phone.getText().isBlank())throw new IllegalArgumentException("T.C. no 11 haneli; ad, soyad, doğum tarihi ve telefon zorunludur.");if(record==null)db.addPatient(tc.getText().trim(),ad.getText().trim(),soyad.getText().trim(),birth.getText().trim(),String.valueOf(gender.getSelectedItem()),phone.getText().trim(),String.valueOf(blood.getSelectedItem()),height.getText(),weight.getText(),allergy.getText(),chronic.getText(),String.valueOf(priority.getSelectedItem()));else db.updatePatient(intVal(record,"id"),tc.getText().trim(),ad.getText().trim(),soyad.getText().trim(),birth.getText().trim(),String.valueOf(gender.getSelectedItem()),phone.getText().trim(),String.valueOf(blood.getSelectedItem()),height.getText(),weight.getText(),allergy.getText(),chronic.getText(),String.valueOf(priority.getSelectedItem()));status("Hasta kaydı kaydedildi.");if(after!=null)after.run();}catch(Exception ex){error("Hasta kaydedilemedi",ex);}}
    private void showPatientVisits(int id){try{List<Map<String,Object>> visits=(db==null||preview)?List.of(map("tarih",LocalDate.now(),"poliklinik","Dahiliye","doktor","Uzm. Dr. Elif Kaya","tani","Örnek kontrol değerlendirmesi")):db.patientVisits(id);StringBuilder b=new StringBuilder();for(Map<String,Object> v:visits)b.append(str(v,"tarih")).append("  ·  ").append(str(v,"poliklinik")).append("  ·  ").append(str(v,"doktor")).append("\nTeşhis: ").append(str(v,"tani")).append("\n\n");JTextArea a=area(15);a.setText(b.length()==0?"Geçmiş başvuru bulunamadı.":b.toString());a.setEditable(false);JOptionPane.showMessageDialog(this,new JScrollPane(a),"Hasta Başvuru Geçmişi",JOptionPane.INFORMATION_MESSAGE);}catch(Exception ex){error("Geçmiş yüklenemedi",ex);}}

    private JPanel chiefPhysicianFeature(){
        List<Map<String,Object>> doctors=getRows("doctors","");
        Map<String,Object> chief=doctors.stream().filter(d->str(d,"ad_soyad").equals("Aylin Demir")).findFirst().orElse(doctors.isEmpty()?Map.of():doctors.get(0));
        if(chief.isEmpty())return card();
        Color accent=Tema.turkuaz();KartPanelTasarimi panel=card();panel.setLayout(new BorderLayout(16,0));panel.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(12,14,12,14)));
        JLabel portrait=new JLabel(doctorPhoto(chief,158,174));portrait.setPreferredSize(new Dimension(158,174));panel.add(portrait,BorderLayout.WEST);
        JPanel info=new JPanel();info.setOpaque(false);info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
        JLabel eyebrow=label("VITACORE KLİNİK  ·  YÖNETİM",10,true);eyebrow.setForeground(accent);info.add(eyebrow);info.add(Box.createVerticalStrut(5));
        JLabel demoBadge=label("ÖRNEK DEMO ATAMASI",9,true);demoBadge.setForeground(Tema.mercan());info.add(demoBadge);info.add(Box.createVerticalStrut(4));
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

    private JPanel doctorsPage(){
        JPanel p=pageBase("Doktor Kadromuz","Uzmanlık alanlarına göre hekimleri keşfedin, profillerini inceleyin ve randevunuzu planlayın.");
        KartPanelTasarimi intro=card();intro.setBackground(Tema.accentSurface(Tema.turkuaz()));intro.setLayout(new BorderLayout(14,0));
        JLabel introPhoto=new JLabel(loadImage("assets/brand/home-clinic.jpg",availableContentWidth()<760?112:190,116));introPhoto.setPreferredSize(new Dimension(availableContentWidth()<760?112:190,116));intro.add(introPhoto,BorderLayout.WEST);
        JPanel introText=new JPanel();introText.setOpaque(false);introText.setLayout(new BoxLayout(introText,BoxLayout.Y_AXIS));
        introText.add(label("Doğru uzman, güven veren bakım.",17,true));introText.add(Box.createVerticalStrut(7));
        JLabel blurb=label("Farklı uzmanlık alanlarında deneyimli hekim kadromuzla tanışın.",11,false);blurb.setForeground(muted());introText.add(blurb);
        introText.add(Box.createVerticalStrut(9));JLabel stat=label("30 hekim  ·  10 poliklinik",11,true);stat.setForeground(Tema.turkuaz());introText.add(stat);intro.add(introText,BorderLayout.CENTER);p.add(intro);p.add(Box.createVerticalStrut(14));
        JLabel demoNotice=label("Doktor adları ve fotoğraflar demo amaçlı temsili içeriktir; gerçek hekim profili değildir.",10,false);demoNotice.setForeground(muted());p.add(demoNotice);p.add(Box.createVerticalStrut(8));
        JPanel filters=new JPanel(new GridLayout(0,1,0,8));filters.setOpaque(false);
        JTextField search=field(22);search.setToolTipText("Doktor adı, unvan, uzmanlık veya eğitim kurumu ara");search.setText("Doktor, uzmanlık veya kurum ara");search.setForeground(muted());
        search.addFocusListener(new FocusAdapter(){public void focusGained(FocusEvent e){if(search.getText().equals("Doktor, uzmanlık veya kurum ara")){search.setText("");search.setForeground(fg());}}public void focusLost(FocusEvent e){if(search.getText().isBlank()){search.setText("Doktor, uzmanlık veya kurum ara");search.setForeground(muted());}}});
        JPanel filterRow=new JPanel(new GridLayout(1,4,8,0));filterRow.setOpaque(false);
        JComboBox<String> dept=new JComboBox<>();dept.addItem("Tüm Branşlar");for(String d:DEPT_NAMES)dept.addItem(d);styleCombo(dept);
        JComboBox<String> titleFilter=new JComboBox<>(new String[]{"Tüm Unvanlar","Prof. Dr.","Doç. Dr.","Uzm. Dr.","Op. Dr.","Uzm. Dyt.","Dyt."});styleCombo(titleFilter);
        JComboBox<String> availability=new JComboBox<>(new String[]{"Tüm müsaitlikler","Bugün müsait (demo)","Bugün uygun değil (demo)"});styleCombo(availability);
        JComboBox<String> sort=new JComboBox<>(new String[]{"Önerilen sıralama","Ada göre (A-Z)","Ada göre (Z-A)","Unvana göre","Branşa göre"});styleCombo(sort);
        filterRow.add(dept);filterRow.add(titleFilter);filterRow.add(availability);filterRow.add(sort);filters.add(search);filters.add(filterRow);p.add(filters);p.add(Box.createVerticalStrut(12));
        JPanel summary=new JPanel(new BorderLayout());summary.setOpaque(false);JLabel count=label("30 hekim listeleniyor",11,true);count.setForeground(Tema.turkuaz());summary.add(count,BorderLayout.WEST);summary.add(label("Branş, unvan ve müsaitlik filtresi · müsaitlik demo verisidir",10,false),BorderLayout.EAST);p.add(summary);p.add(Box.createVerticalStrut(8));
        JPanel grid=new JPanel(responsiveGrid(availableContentWidth()<760?265:285,3,14,14));grid.setOpaque(false);
        List<Map<String,Object>> all=getRows("doctors","");
        Runnable filter=()->{grid.removeAll();String q=search.getText().trim().toLowerCase(new Locale("tr","TR"));if(q.equals("doktor, uzmanlık veya kurum ara"))q="";String selected=String.valueOf(dept.getSelectedItem());String selectedTitle=String.valueOf(titleFilter.getSelectedItem());
            List<Map<String,Object>> shown=new ArrayList<>();for(Map<String,Object> d:all){String name=(str(d,"unvan")+" "+str(d,"ad_soyad")+" "+str(d,"poliklinik")+" "+str(d,"universite")+" "+str(d,"uzmanlik_kurumu")).toLowerCase(new Locale("tr","TR"));boolean textOk=q.isBlank()||name.contains(q);boolean deptOk=selected.equals("Tüm Branşlar")||str(d,"poliklinik").equalsIgnoreCase(selected);boolean titleOk=selectedTitle.equals("Tüm Unvanlar")||str(d,"unvan").equalsIgnoreCase(selectedTitle);boolean availOk=availability.getSelectedIndex()==0||(availability.getSelectedIndex()==1?((intVal(d,"id")%5)!=0):((intVal(d,"id")%5)==0));if(textOk&&deptOk&&titleOk&&availOk)shown.add(d);}
            String order=String.valueOf(sort.getSelectedItem());Comparator<Map<String,Object>> cmp=Comparator.comparing(d->str(d,"ad_soyad"),String.CASE_INSENSITIVE_ORDER);if(order.equals("Ada göre (Z-A)"))cmp=cmp.reversed();else if(order.equals("Unvana göre"))cmp=Comparator.comparing((Map<String,Object> d)->str(d,"unvan"));else if(order.equals("Branşa göre"))cmp=Comparator.comparing((Map<String,Object> d)->str(d,"poliklinik"));else if(order.equals("Önerilen sıralama"))cmp=Comparator.<Map<String,Object>>comparingInt(d->str(d,"ad_soyad").equals("Aylin Demir")?-1:0).thenComparing(d->str(d,"ad_soyad"));shown.sort(cmp);
            for(Map<String,Object> d:shown)grid.add(doctorCard(d));count.setText(shown.size()+" / "+all.size()+" hekim listeleniyor");
            if(grid.getComponentCount()==0){JLabel empty=label("Aramanızla eşleşen hekim bulunamadı.",13,false);empty.setForeground(muted());grid.add(empty);}grid.revalidate();grid.repaint();};
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter.run();}public void removeUpdate(DocumentEvent e){filter.run();}public void changedUpdate(DocumentEvent e){filter.run();}});dept.addActionListener(e->filter.run());titleFilter.addActionListener(e->filter.run());availability.addActionListener(e->filter.run());sort.addActionListener(e->filter.run());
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
        JPanel photoWrap=card();photoWrap.setLayout(new BorderLayout());photoWrap.add(new JLabel(doctorPhoto(d,205,245)),BorderLayout.NORTH);JLabel photoNote=label("Temsili doktor fotoğrafı",9,false);photoNote.setForeground(muted());photoWrap.add(photoNote,BorderLayout.SOUTH);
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
        hero.add(copy,BorderLayout.CENTER);hero.add(new JLabel(loadImage("assets/brand/home-clinic.jpg",170,96)),BorderLayout.EAST);p.add(hero);p.add(Box.createVerticalStrut(5));
        JLabel departmentPhotoNote=label("Bölüm fotoğrafları tasarım amaçlı temsili görsellerdir.",10,false);departmentPhotoNote.setForeground(muted());p.add(departmentPhotoNote);p.add(Box.createVerticalStrut(9));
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
                if(db==null||preview)throw new IllegalStateException("Demo görünümünde gerçek randevu kaydı yapılamaz. Giriş yapıp MySQL bağlantısını kullanın.");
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
        Runnable updateStatus=( )-> {int view=table.getSelectedRow();if(view<0){JOptionPane.showMessageDialog(this,"Önce listeden bir hasta seçin.");return;}int model=table.convertRowIndexToModel(view);int id=Integer.parseInt(String.valueOf(m.getValueAt(model,6)));String status=call.getModel().isPressed()?"muayenede":"tamamlandi";try{if(db==null||preview)throw new IllegalStateException("Demo önizlemesinde işlem kaydedilemez.");db.updateAppointmentStatus(id,status);for(Map<String,Object> r:rows)if(intVal(r,"id")==id)r.put("durum",status);reload.run();}catch(Exception ex){error("Sıra durumu güncellenemedi",ex);}};
        call.addActionListener(e->{int view=table.getSelectedRow();if(view<0){JOptionPane.showMessageDialog(this,"Çağırmak için sıradan bir hasta seçin.");return;}int model=table.convertRowIndexToModel(view);int id=Integer.parseInt(String.valueOf(m.getValueAt(model,6)));try{if(db==null||preview)throw new IllegalStateException("Demo önizlemesinde çağrı durumu kalıcı kaydedilemez.");db.updateAppointmentStatus(id,"muayenede",session==null?null:session.userId());for(Map<String,Object> r:rows)if(intVal(r,"id")==id)r.put("durum","muayenede");reload.run();JOptionPane.showMessageDialog(this,"Hasta çağrıldı. Doktor ekranında muayenede olarak görünecek.");}catch(Exception ex){error("Hasta çağrılamadı",ex);}});
        done.addActionListener(e->{int view=table.getSelectedRow();if(view<0){JOptionPane.showMessageDialog(this,"Önce listeden bir hasta seçin.");return;}int model=table.convertRowIndexToModel(view);int id=Integer.parseInt(String.valueOf(m.getValueAt(model,6)));try{if(db==null||preview)throw new IllegalStateException("Demo önizlemesinde işlem kaydedilemez.");db.updateAppointmentStatus(id,"tamamlandi",session==null?null:session.userId());for(Map<String,Object> r:rows)if(intVal(r,"id")==id)r.put("durum","tamamlandi");reload.run();}catch(Exception ex){error("Muayene tamamlanamadı",ex);}});
        refresh.addActionListener(e->reload.run());dept.addActionListener(e->reload.run());reload.run();
        JLabel note=label("Hasta adları gizlilik için baş harf + yıldız biçiminde gösterilir. Gerçek çağrı ekranı için klinik içi ekran/TV bağlantısı ayrıca yapılandırılabilir.",10,false);note.setForeground(muted());p.add(Box.createVerticalStrut(8));p.add(note);return p;
    }

    private JPanel schedulePage(){
        JPanel p=pageBase("Doktor Çalışma Takvimi","Hekimlerin çalışma günlerini ve randevu uygunluğunu görüntüleyin.");
        JPanel filters=new JPanel(new GridLayout(1,3,8,0));filters.setOpaque(false);
        JComboBox<String> dept=new JComboBox<>();dept.addItem("Tüm Branşlar");for(String d:DEPT_NAMES)dept.addItem(d);styleCombo(dept);
        JComboBox<String> day=new JComboBox<>(new String[]{"Tüm Günler","Pazartesi","Salı","Çarşamba","Perşembe","Cuma","Cumartesi"});styleCombo(day);
        JComboBox<String> availability=new JComboBox<>(new String[]{"Tüm doktorlar","Bugün müsait (demo)","Bugün uygun değil (demo)"});styleCombo(availability);
        filters.add(dept);filters.add(day);filters.add(availability);p.add(filters);p.add(Box.createVerticalStrut(10));
        DefaultTableModel m=tableModel("DOKTOR","POLİKLİNİK","ÇALIŞMA GÜNLERİ","SAATLER","BUGÜNÜN DURUMU");
        TabloTasarimi t=table(m);JScrollPane sc=new JScrollPane(t);sc.setPreferredSize(new Dimension(availableContentWidth(),400));p.add(sc);
        List<Map<String,Object>> doctors=getRows("doctors","");
        Runnable reload=()->{List<Map<String,Object>> shown=new ArrayList<>();int idx=0;for(Map<String,Object> d:doctors){idx++;String pol=str(d,"poliklinik");if(!"Tüm Branşlar".equals(dept.getSelectedItem())&&!pol.equals(dept.getSelectedItem()))continue;
            boolean availableToday=(idx%5!=0);String a=String.valueOf(availability.getSelectedItem());if(a.startsWith("Bugün müsait")&&!availableToday)continue;if(a.startsWith("Bugün uygun değil")&&availableToday)continue;
            String days=idx%4==0?"Pzt · Çrş · Cum":idx%4==1?"Pzt · Sal · Per · Cum":"Pzt · Sal · Çrş · Per · Cum";String hours=idx%6==0?"10:00–18:00":"09:00–17:00";String status=availableToday?"Müsait (örnek)":"Program dışı (örnek)";
            String selectedDay=String.valueOf(day.getSelectedItem());if(!selectedDay.equals("Tüm Günler")&&!days.contains(switch(selectedDay){case "Pazartesi"->"Pzt";case "Salı"->"Sal";case "Çarşamba"->"Çrş";case "Perşembe"->"Per";case "Cuma"->"Cum";case "Cumartesi"->"Cmt";default->"";}))continue;
            shown.add(Map.of("doktor",str(d,"unvan")+" "+str(d,"ad_soyad"),"poliklinik",pol,"gunler",days,"saatler",hours,"durum",status));}
            setRows(m,shown,"doktor","poliklinik","gunler","saatler","durum");};
        dept.addActionListener(e->reload.run());day.addActionListener(e->reload.run());availability.addActionListener(e->reload.run());reload.run();
        JLabel note=label("Çalışma günleri ve müsaitlikler bu sürümde örnek demo programıdır. Kalıcı doktor vardiyası, izin ve randevu çakışması yönetimi için yönetici takvim altyapısı gereklidir.",10,false);note.setForeground(muted());p.add(Box.createVerticalStrut(8));p.add(note);return p;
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
            JPanel metrics=new JPanel(responsiveGrid(160,4,9,9));metrics.setOpaque(false);metrics.add(kpi("HASTANE ZİYARETİ","8","Örnek geçmiş kayıt",Tema.turkuaz(),"Z"));metrics.add(kpi("DOKTOR GÖRÜŞMESİ","5","Örnek kayıt",Tema.mavi(),"DR"));metrics.add(kpi("TAHLİL KAYDI","14","Örnek laboratuvar",Tema.mor(),"LB"));metrics.add(kpi("RAPOR","3","Örnek belge",Tema.mercan(),"RP"));p.add(metrics);p.add(Box.createVerticalStrut(12));
            KartPanelTasarimi timeline=card();timeline.setLayout(new BoxLayout(timeline,BoxLayout.Y_AXIS));timeline.add(label("Örnek Sağlık Zaman Çizelgesi",17,true));timeline.add(Box.createVerticalStrut(10));String[][] rows={{"12.11.2026 · Dahiliye","Dr. Örnek · Tam kan sayımı, biyokimya ve B12 istendi.","Tahlil sonuçları mevcut"},{"24.10.2026 · Dermatoloji","Dr. Örnek · Cilt muayenesi ve kontrol planı.","Muayene tamamlandı"},{"08.09.2026 · Dahiliye","Dr. Örnek · Önceki laboratuvar sonuçları değerlendirildi.","Muayene tamamlandı"}};for(String[] r:rows){JPanel item=new JPanel(new BorderLayout(10,4));item.setOpaque(false);JLabel dot=label("●",18,true);dot.setForeground(Tema.turkuaz());item.add(dot,BorderLayout.WEST);JPanel txt=new JPanel();txt.setOpaque(false);txt.setLayout(new BoxLayout(txt,BoxLayout.Y_AXIS));txt.add(label(r[0],13,true));txt.add(label(r[1],11,false));JLabel status=label(r[2],10,true);status.setForeground(Tema.yesil());txt.add(status);item.add(txt,BorderLayout.CENTER);item.setBorder(new EmptyBorder(9,2,9,2));timeline.add(item);timeline.add(new JSeparator());}p.add(timeline);
            p.add(Box.createVerticalStrut(10));JLabel note=label("Demo / önizleme verisidir; gerçek hasta geçmişi olarak kullanılmaz.",10,false);note.setForeground(muted());p.add(note);
        }
        return p;
    }
    private JPanel doctorProfilesPage(){
        JPanel p=pageBase("Doktor Uzmanlık Profilleri","Uzmanlık alanları, eğitim ve örnek tanıtım bilgilerini inceleyin.");
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT));filters.setOpaque(false);JTextField q=field(22);q.setToolTipText("Doktor veya uzmanlık ara");JComboBox<String> dept=new JComboBox<>(new String[]{"Tüm uzmanlıklar","Kardiyoloji","Dahiliye","Dermatoloji","Nöroloji","Ortopedi","Göz Hastalıkları"});filters.add(q);filters.add(dept);p.add(filters);
        String[][] data={{"Uzm. Dr. Elif Demir","Kardiyoloji","Kalp ve damar hastalıkları","Tıp Fakültesi · Uzmanlık eğitimi","Bilimsel kongre katılımı · Demo"},{"Uzm. Dr. Can Arslan","Dahiliye","İç hastalıkları ve metabolik sağlık","Tıp Fakültesi · Uzmanlık eğitimi","Akademik yayın kaydı · Demo"},{"Uzm. Dr. Seda Ergin","Dermatoloji","Cilt, saç ve tırnak sağlığı","Tıp Fakültesi · Uzmanlık eğitimi","Mesleki eğitimler · Demo"},{"Uzm. Dr. Derya Kılıç","Nöroloji","Sinir sistemi hastalıkları","Tıp Fakültesi · Uzmanlık eğitimi","Kongre ve sempozyum · Demo"}};
        JPanel cards=new JPanel(responsiveGrid(260,3,12,12));cards.setOpaque(false);for(String[] d:data){KartPanelTasarimi c=card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));JLabel name=label(d[0],15,true);name.setForeground(Tema.turkuaz());c.add(name);c.add(Box.createVerticalStrut(4));c.add(label(d[1],12,true));c.add(Box.createVerticalStrut(6));c.add(label(d[2],11,false));c.add(Box.createVerticalStrut(5));c.add(label(d[3],10,false));c.add(Box.createVerticalStrut(5));c.add(label("Başarılar: "+d[4],10,false));c.add(Box.createVerticalStrut(8));JButton detail=secondary("Profil ayrıntıları");detail.addActionListener(e->JOptionPane.showMessageDialog(this,d[0]+"\nUzmanlık: "+d[1]+"\nAlan: "+d[2]+"\n\nEğitim ve başarı kayıtları yönetici onayından sonra yayımlanmalıdır. Bu içerik demo profilidir."));c.add(detail);cards.add(c);}p.add(cards);p.add(Box.createVerticalStrut(10));JLabel disclaimer=label("Örnek profil bilgileri doğrulanmış gerçek özgeçmiş veya ödül iddiası değildir. Gerçek profiller yönetici tarafından belge kontrolüyle yayımlanmalıdır.",10,false);disclaimer.setForeground(muted());p.add(disclaimer);return p;
    }
    private JPanel reviewsPage(){JPanel p=pageBase("Hasta Değerlendirmeleri","Yalnızca tamamlanmış ve doğrulanmış ziyaretlerle ilişkilendirilen değerlendirmeler yayımlanmalıdır.");String[][] r={{"★★★★★","Muayene süreci açıklayıcı ve ilgiliydi.","Doğrulanmış ziyaret · Kimlik gizli"},{"★★★★☆","Randevu süreci düzenli ilerledi.","Doğrulanmış ziyaret · Kimlik gizli"},{"★★★★★","Sorularım anlaşılır şekilde yanıtlandı.","Doğrulanmış ziyaret · Kimlik gizli"}};for(String[] x:r){KartPanelTasarimi c=card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));JLabel stars=label(x[0],17,true);stars.setForeground(Tema.amber());c.add(stars);c.add(Box.createVerticalStrut(5));c.add(label("“"+x[1]+"”",12,false));JLabel by=label(x[2],10,false);by.setForeground(muted());c.add(by);p.add(c);p.add(Box.createVerticalStrut(8));}p.add(label("Puanlar tedavi başarısı veya sonuç garantisi olarak yorumlanmamalıdır. Bu yorumlar arayüz örneğidir.",10,false));return p;}
    private JPanel knowledgePage(String title,String subtitle,String kind){JPanel p=pageBase(title,subtitle);JTextField search=field(28);search.setToolTipText("İçerik ara");p.add(search);p.add(Box.createVerticalStrut(10));String[][] rows=switch(kind){case "news"->new String[][]{{"Dünya Sağlık Örgütü","Küresel sağlık duyuruları ve teknik bilgilendirmeler","who.int"},{"T.C. Sağlık Bakanlığı","Türkiye'deki güncel sağlık duyuruları","saglik.gov.tr"},{"Koruyucu Sağlık","Aşı, tarama ve toplum sağlığı içerikleri","Resmî kaynaklar"},{"Bilimsel Gelişmeler","Araştırma ve klinik yayın özetleri","Yayıncı kaynakları"}};case "medicine"->new String[][]{{"Etken madde sözlüğü","İlaç etken maddeleri ve farmakolojik sınıflar","Bilgilendirme"},{"Kullanım güvenliği","Prospektüs, uyarılar ve saklama koşulları","Resmî ürün bilgisi"},{"İlaç etkileşimleri","Etkileşimler profesyonel değerlendirme gerektirir","Hekim / eczacı"}};case "dermo"->new String[][]{{"Niasinamid","Cilt bakımında kullanılan içerik hakkında genel bilgi","İçerik sözlüğü"},{"Hyalüronik asit","Nemlendirme ve cilt bariyeri hakkında bilgilendirme","İçerik sözlüğü"},{"Retinoidler","Kullanım uyarıları ve güneş hassasiyeti bilgisi","Dermatoloji"},{"Güneş koruyucular","SPF, geniş spektrum ve doğru kullanım","Koruyucu bakım"}};default->new String[][]{{"D vitamini","Görevleri, ölçüm ve eksiklik değerlendirmesi","Vitamin"},{"B12 vitamini","Sinir sistemi ve kan hücreleriyle ilişkisi","Vitamin"},{"Demir","Demir metabolizması ve laboratuvar değerlendirmesi","Mineral"},{"Magnezyum","Vücuttaki görevleri ve takviye uyarıları","Mineral"},{"Omega-3","Yağ asitleri ve beslenmedeki yeri","Beslenme"}};};for(String[] r:rows){KartPanelTasarimi c=card();c.setLayout(new BorderLayout(8,4));JPanel text=new JPanel();text.setOpaque(false);text.setLayout(new BoxLayout(text,BoxLayout.Y_AXIS));text.add(label(r[0],14,true));text.add(label(r[1],11,false));JLabel source=label("Kaynak / kategori: "+r[2],10,false);source.setForeground(Tema.turkuaz());text.add(source);c.add(text,BorderLayout.CENTER);JButton more=secondary("Bilgi");more.addActionListener(e->JOptionPane.showMessageDialog(this,r[0]+"\n\n"+r[1]+"\n\nBu içerik genel bilgilendirme amaçlıdır. Kişisel tanı, tedavi, ilaç veya takviye önerisi değildir. Güncel resmî kaynakla doğrulanmalıdır."));c.add(more,BorderLayout.EAST);p.add(c);p.add(Box.createVerticalStrut(7));}JLabel disclaimer=label("İçerikler örnek katalogdur. Canlı haber akışı ve resmî ilaç veri tabanı bağlantısı bu pakette etkin değildir.",10,false);disclaimer.setForeground(muted());p.add(disclaimer);return p;}
    private JPanel knowledgeLibraryPage(){
        JPanel p=pageBase("Sağlık Kütüphanesi","Hastalıklar, koruyucu sağlık, beslenme ve sağlık okuryazarlığı için bilgilendirme alanı.");
        String[][] topics={{"Kalp ve damar sağlığı","Kardiyoloji"},{"Diyabet ve metabolik sağlık","Dahiliye"},{"Cilt sağlığı","Dermatoloji"},{"Uyku ve stres yönetimi","Nöroloji"},{"Ağız ve diş sağlığı","Ağız ve Diş"},{"Çocuk sağlığı","Çocuk Sağlığı"},{"Kadın sağlığı","Kadın Hastalıkları"},{"İlk yardım ve acil durum farkındalığı","Acil Servis"}};
        JPanel grid=new JPanel(responsiveGrid(250,3,10,10));grid.setOpaque(false);
        for(String[] topic:topics){
            KartPanelTasarimi c=card();c.setLayout(new BorderLayout(10,4));
            JLabel photo=new JLabel(loadImage("assets/departments/"+departmentAsset(topic[1]),112,84));photo.setPreferredSize(new Dimension(112,84));photo.setBorder(new LineBorder(Tema.kenarlik(),1,true));c.add(photo,BorderLayout.WEST);
            JPanel text=new JPanel();text.setOpaque(false);text.setLayout(new BoxLayout(text,BoxLayout.Y_AXIS));
            JLabel title=label(topic[0],13,true);title.setAlignmentX(Component.LEFT_ALIGNMENT);text.add(title);text.add(Box.createVerticalStrut(5));
            JLabel note=label("Genel bilgilendirme · tıbbi öneri yerine geçmez.",10,false);note.setForeground(muted());note.setAlignmentX(Component.LEFT_ALIGNMENT);text.add(note);c.add(text,BorderLayout.CENTER);grid.add(c);
        }
        p.add(grid);p.add(Box.createVerticalStrut(8));JLabel disclaimer=label("Görseller ve konu kartları temsili örneklerdir; içerikler tanı veya tedavi önerisi değildir.",10,false);disclaimer.setForeground(muted());p.add(disclaimer);return p;
    }
    private JPanel patientCalendarPage(){JPanel p=pageBase("Sağlık Takvimim","Randevularınızı, kontrol tarihlerinizi ve takip hatırlatmalarınızı bir arada görün.");String[][] rows={{"12 Aralık 2026 · 10:30","Dahiliye kontrol randevusu","Planlandı"},{"18 Aralık 2026 · 09:00","Laboratuvar kontrolü","Hatırlatma"},{"05 Ocak 2027 · 14:00","Doktor kontrolü","Planlandı"}};for(String[] r:rows){KartPanelTasarimi c=card();c.setLayout(new BorderLayout(8,0));c.add(label(r[0],13,true),BorderLayout.WEST);c.add(label(r[1],11,false),BorderLayout.CENTER);JLabel s=label(r[2],10,true);s.setForeground(Tema.turkuaz());c.add(s,BorderLayout.EAST);p.add(c);p.add(Box.createVerticalStrut(8));}p.add(label("Tarihler örnek veridir; gerçek takvim randevu veritabanıyla ilişkilendirilmelidir.",10,false));return p;}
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

    private JPanel aboutPage(){JPanel p=pageBase("VitaCore Klinik Hakkında","Sağlık hizmetlerini bütüncül, erişilebilir ve hasta odaklı bir yaklaşımla bir araya getiren kurumsal klinik yapısı.");KartPanelTasarimi hero=card();hero.setLayout(new BorderLayout(16,0));JLabel exterior=new JLabel(loadImage("assets/brand/vitacore-clinic-exterior.png",440,230));exterior.setPreferredSize(new Dimension(440,230));hero.add(exterior,BorderLayout.CENTER);JPanel heroText=new JPanel();heroText.setOpaque(false);heroText.setLayout(new BoxLayout(heroText,BoxLayout.Y_AXIS));JLabel h=label("Sağlığınız, yaşam kaliteniz.",23,true);h.setForeground(Tema.turkuaz());heroText.add(h);heroText.add(Box.createVerticalStrut(9));heroText.add(label("Modern mimari, erişilebilir sağlık hizmetleri ve multidisipliner uzman kadrosu.",12,false));heroText.add(Box.createVerticalStrut(10));heroText.add(label("Görsel: VitaCore Klinik için yapay olarak oluşturulmuş konsept dış cephe tasarımıdır.",10,false));hero.add(heroText,BorderLayout.EAST);p.add(hero);p.add(Box.createVerticalStrut(14));JPanel vals=new JPanel(new GridLayout(1,3,12,12));vals.setOpaque(false);vals.add(infoCard("Misyonumuz","Bilimsel, güvenilir ve etik ilkelerle; her yaştan bireye nitelikli ve bütüncül sağlık hizmeti sunmak.",Tema.turkuaz()));vals.add(infoCard("Vizyonumuz","Sağlık teknolojilerini insan odaklı bakımla birleştirerek güvenilir bir sağlık kurumu olmak.",Tema.mavi()));vals.add(infoCard("Değerlerimiz","Hasta odaklılık · Güven ve şeffaflık · Bilimsel yaklaşım · Sürekli gelişim · Ekip çalışması",Tema.mor()));p.add(vals);p.add(Box.createVerticalStrut(16));KartPanelTasarimi timeline=card();timeline.setLayout(new BoxLayout(timeline,BoxLayout.Y_AXIS));timeline.add(label("Kurumsal Yolculuğumuz",18,true));String[][] years={{"2015","VitaCore Klinik'in kuruluş vizyonu oluşturuldu."},{"2017","Poliklinik hizmetleri ve uzmanlık alanları genişletildi."},{"2019","Dijital randevu ve hasta takip süreçleri geliştirildi."},{"2022","Laboratuvar ve tanı süreçleri modernize edildi."},{"2024","Hasta odaklı takip ve sağlıklı yaşam danışmanlığı güçlendirildi."},{"2026","Bütünleşik klinik otomasyon altyapısı geliştirildi."}};for(String[] y:years){JPanel r=new JPanel(new BorderLayout(14,0));r.setOpaque(false);JLabel yy=label(y[0],14,true);yy.setForeground(accent());r.add(yy,BorderLayout.WEST);r.add(label(y[1],12,false),BorderLayout.CENTER);r.setBorder(new EmptyBorder(9,0,9,0));timeline.add(r);}p.add(timeline);return p;}
    private JPanel infoCard(String title,String body,Color accent){KartPanelTasarimi c=card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));JLabel icon=label("✦",22,true);icon.setForeground(accent);c.add(icon);c.add(Box.createVerticalStrut(8));c.add(label(title,15,true));c.add(Box.createVerticalStrut(8));JLabel b=label("<html><div style='width:210px'>"+body+"</div></html>",11,false);c.add(b);return c;}
    private JPanel faqPage(){
        JPanel p=pageBase("Sıkça Sorulan Sorular","VitaCore Klinik hizmetleri, randevu ve dijital işlemler hakkında kısa yanıtlar.");
        String[][] items={{"Nasıl randevu alabilirim?","Ana sayfadaki Randevu Al düğmesini veya menüdeki Randevular bölümünü kullanabilirsiniz. Randevu işlemi için hasta hesabıyla giriş gerekir."},{"Doktor ve poliklinik bilgilerine nereden ulaşırım?","Doktor Kadromuz ve Poliklinikler sayfalarında uzmanlık alanlarını ve tanıtım bilgilerini inceleyebilirsiniz."},{"Tahlil sonuçlarımı nereden görebilirim?","Giriş yaptıktan sonra Hasta Sağlık Dosyası veya Laboratuvar bölümünden yetkiniz dahilindeki kayıtları görüntüleyebilirsiniz."},{"Şifremi unuttum, ne yapmalıyım?","Bu sürümde otomatik parola sıfırlama servisi bulunmuyor. Klinik yönetimi tarafından tanımlanan hesap destek süreci kullanılmalıdır."},{"İletişim formu mesaj gönderiyor mu?","Hayır. Mevcut masaüstü sürümünde e-posta gönderim entegrasyonu bağlı değildir; form yalnızca arayüz örneğidir."},{"Gösterilen adres ve telefon gerçek mi?","Hayır. Demo kurulumunda görünen adres, telefon ve e-posta örnek bilgilerdir; gerçek kurumsal bilgilerle değiştirilmelidir."}};
        for(String[] item:items){KartPanelTasarimi card=card();card.setLayout(new BorderLayout(8,6));JButton q=new JButton("＋  "+item[0]);q.setHorizontalAlignment(SwingConstants.LEFT);q.setForeground(fg());q.setFont(new Font("Segoe UI",Font.BOLD,13));q.setBorder(new EmptyBorder(5,4,5,4));q.setContentAreaFilled(false);q.setFocusPainted(false);JTextArea a=area(3);a.setText(item[1]);a.setLineWrap(true);a.setWrapStyleWord(true);a.setEditable(false);a.setBackground(Tema.yuzey2());a.setBorder(new EmptyBorder(9,10,9,10));a.setVisible(false);q.addActionListener(e->{a.setVisible(!a.isVisible());q.setText((a.isVisible()?"−":"＋")+"  "+item[0]);card.revalidate();});card.add(q,BorderLayout.NORTH);card.add(a,BorderLayout.CENTER);p.add(card);p.add(Box.createVerticalStrut(8));}
        JButton contact=primary("Başka sorunuz mu var? İletişime geçin");contact.addActionListener(e->showPage("contact"));p.add(contact);return p;
    }
    private JPanel contactPage(){JPanel p=pageBase("İletişim","Sorularınız, önerileriniz ve randevu talepleriniz için klinik iletişim kanalları.");JPanel row=new JPanel(new GridLayout(1,2,14,14));row.setOpaque(false);KartPanelTasarimi info=card();info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));info.add(label("VitaCore Klinik",18,true));info.add(Box.createVerticalStrut(15));info.add(label("⌖  Sağlık Bulvarı No: 24, Koşuyolu, Kadıköy / İstanbul",12,false));info.add(Box.createVerticalStrut(10));info.add(label("☎  +90 (216) 555 24 24",12,false));info.add(Box.createVerticalStrut(10));info.add(label("✉  iletisim@vitacore.example",12,false));info.add(Box.createVerticalStrut(10));info.add(label("◷  Hafta içi 08.00–20.00 · Cumartesi 09.00–17.00",12,false));info.add(Box.createVerticalStrut(10));info.add(label("Pazar: Kapalı",12,false));JLabel demoNotice=label("Not: Adres, telefon, e-posta ve çalışma saatleri demo amaçlı örnek bilgilerdir; gerçek kurum bilgileriyle değiştirilmelidir.",10,false);demoNotice.setForeground(Tema.mercan());info.add(Box.createVerticalStrut(12));info.add(demoNotice);row.add(info);KartPanelTasarimi form=card();form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));JTextField name=field(20),email=field(20),subject=field(20);JTextArea msg=area(6);form.add(formField("Ad Soyad",name));form.add(Box.createVerticalStrut(9));form.add(formField("E-posta",email));form.add(Box.createVerticalStrut(9));form.add(formField("Konu",subject));form.add(Box.createVerticalStrut(9));form.add(formField("Mesajınız",new JScrollPane(msg)));JCheckBox consent=new JCheckBox("İletişim amacıyla bilgilerimin kullanılmasını kabul ediyorum.");consent.setOpaque(false);consent.setForeground(fg());form.add(consent);JButton send=primary("Mesajı Gönder");send.addActionListener(e->JOptionPane.showMessageDialog(this,"Bu masaüstü sürümünde e-posta gönderim servisi bağlı değildir. Mesaj formu yerel taslak olarak kullanılmaktadır."));form.add(send);row.add(form);p.add(row);return p;}
    private JPanel settingsPage(){JPanel p=pageBase("Bağlantı Ayarları","Uygulama MySQL veritabanına doğrudan JDBC ile bağlanır; Apache/PHP servisine ihtiyaç duymaz.");KartPanelTasarimi c=card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));DbConfig cfg=db==null?new DbConfig():db.getConfig();JTextField host=field(20),port=field(8),name=field(18),user=field(18);JPasswordField pass=new JPasswordField();pass.setFont(F);host.setText(cfg.getHost());port.setText(cfg.getPort());name.setText(cfg.getDatabase());user.setText(cfg.getUsername());pass.setText(cfg.getPassword());c.add(formField("MySQL Sunucusu",host));c.add(Box.createVerticalStrut(10));c.add(formField("Port",port));c.add(Box.createVerticalStrut(10));c.add(formField("Veritabanı",name));c.add(Box.createVerticalStrut(10));c.add(formField("Kullanıcı",user));c.add(Box.createVerticalStrut(10));c.add(formField("Şifre",pass));JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));buttons.setOpaque(false);JButton test=primary("Bağlantıyı Test Et"),save=secondary("Ayarları Kaydet");JLabel result=label("Henüz test yapılmadı.",11,false);test.addActionListener(e->{cfg.setHost(host.getText().trim());cfg.setPort(port.getText().trim());cfg.setDatabase(name.getText().trim());cfg.setUsername(user.getText().trim());cfg.setPassword(new String(pass.getPassword()));try{result.setText(db.testConnection());result.setForeground(Tema.yesil());}catch(Exception ex){result.setText("Bağlantı başarısız: "+ex.getMessage());result.setForeground(Tema.danger());}});save.addActionListener(e->{cfg.setHost(host.getText().trim());cfg.setPort(port.getText().trim());cfg.setDatabase(name.getText().trim());cfg.setUsername(user.getText().trim());cfg.setPassword(new String(pass.getPassword()));try{cfg.save();JOptionPane.showMessageDialog(this,"Bağlantı ayarları config/database.properties dosyasına kaydedildi.");}catch(Exception ex){error("Ayar kaydedilemedi",ex);}});buttons.add(test);buttons.add(save);c.add(Box.createVerticalStrut(12));c.add(buttons);c.add(result);p.add(c);return p;}
}
