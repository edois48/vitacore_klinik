package vitacore.ui;

import vitacore.db.DatabaseService;
import vitacore.model.Oturum;
import vitacore.ui.components.AssetImages;
import vitacore.ui.components.Tema;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.function.Consumer;

/** Branded modal sign-in / patient registration panel. Public browsing remains available without an account. */
public class LoginDialog extends JDialog {
    private final DatabaseService db;
    private final Consumer<Oturum> onSuccess;
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);
    private final JPanel formHost = new JPanel(new CardLayout());
    private final JLabel heading = new JLabel();
    private final JLabel subheading = new JLabel();
    private final JLabel message = new JLabel(" ");
    private final Color ink = Tema.heroStart();
    private final Color teal = Tema.turkuaz();

    public LoginDialog(Window owner, DatabaseService db, Consumer<Oturum> onSuccess) {
        this(owner, db, onSuccess, "VitaCore Klinik hesabınıza güvenli şekilde giriş yapın.", false);
    }

    public LoginDialog(Window owner, DatabaseService db, Consumer<Oturum> onSuccess, String purpose, boolean registerFirst) {
        super(owner, "VitaCore Klinik · Hesap İşlemleri", ModalityType.APPLICATION_MODAL);
        Tema.applyDefaults();
        this.db=db; this.onSuccess=onSuccess;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(0,0)); root.setBackground(Tema.yuzey());
        JPanel left=new JPanel(new BorderLayout()); left.setPreferredSize(new Dimension(330,560));
        left.setBackground(Tema.heroStart()); left.setBorder(new EmptyBorder(28,27,28,25));
        JPanel brand=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));brand.setOpaque(false);
        brand.add(new JLabel(AssetImages.loadContained("assets/brand/logo-mark.png",60,60,"VK")));
        JPanel brandText=new JPanel();brandText.setOpaque(false);brandText.setLayout(new BoxLayout(brandText,BoxLayout.Y_AXIS));
        JLabel brandName=new JLabel("VitaCore Klinik");brandName.setForeground(Color.WHITE);brandName.setFont(new Font("Segoe UI",Font.BOLD,21));
        JLabel brandTag=new JLabel("KLİNİK OTOMASYON SİSTEMİ");brandTag.setForeground(Tema.heroAccent());brandTag.setFont(new Font("Segoe UI",Font.BOLD,9));brandText.add(brandName);brandText.add(brandTag);brand.add(brandText);left.add(brand,BorderLayout.NORTH);
        JPanel story=new JPanel();story.setOpaque(false);story.setLayout(new BoxLayout(story,BoxLayout.Y_AXIS));
        story.add(Box.createVerticalGlue());JLabel claim=new JLabel("Sağlığınız");claim.setForeground(Color.WHITE);claim.setFont(new Font("Segoe UI",Font.BOLD,29));
        JLabel claim2=new JLabel("bizim önceliğimiz.");claim2.setForeground(Tema.heroAccent());claim2.setFont(new Font("Segoe UI",Font.BOLD,27));
        story.add(claim);story.add(claim2);story.add(Box.createVerticalStrut(12));
        JLabel desc=new JLabel("<html><div style='width:260px;color:#e3f2f3;font-size:13px;line-height:1.55'>Uzman hekim kadromuz, modern klinik altyapımız ve hasta odaklı yaklaşımımızla yanınızdayız.</div></html>");story.add(desc);story.add(Box.createVerticalStrut(22));
        JLabel clinicPhoto=new JLabel(AssetImages.load("assets/brand/home-consultation.png",270,190,"VitaCore"));clinicPhoto.setBorder(new LineBorder(Tema.turkuaz(),1,true));story.add(clinicPhoto);story.add(Box.createVerticalGlue());
        JLabel note=new JLabel("Güvenilir bakım · Kolay erişim · Bütüncül sağlık");note.setForeground(Tema.heroSubtle());note.setFont(new Font("Segoe UI",Font.PLAIN,10));story.add(note);left.add(story,BorderLayout.CENTER);

        JPanel right=new JPanel(new BorderLayout(0,16));right.setBackground(Tema.yuzey());right.setBorder(new EmptyBorder(36,38,28,38));
        JPanel titleBox=new JPanel();titleBox.setOpaque(false);titleBox.setLayout(new BoxLayout(titleBox,BoxLayout.Y_AXIS));
        heading.setFont(new Font("Segoe UI",Font.BOLD,27));heading.setForeground(Tema.metin());
        subheading.setFont(new Font("Segoe UI",Font.PLAIN,12));subheading.setForeground(Tema.ikincil());
        titleBox.add(heading);titleBox.add(Box.createVerticalStrut(6));titleBox.add(subheading);titleBox.add(Box.createVerticalStrut(5));
        message.setFont(new Font("Segoe UI",Font.PLAIN,11));message.setForeground(Tema.mercan());titleBox.add(message);right.add(titleBox,BorderLayout.NORTH);
        formHost.setOpaque(false);formHost.add(buildLoginForm(),"login");
        JScrollPane registerScroll=new JScrollPane(buildRegisterForm());registerScroll.setBorder(BorderFactory.createEmptyBorder());registerScroll.setOpaque(false);registerScroll.getViewport().setOpaque(false);registerScroll.getVerticalScrollBar().setUnitIncrement(16);
        formHost.add(registerScroll,"register");right.add(formHost,BorderLayout.CENTER);
        JPanel footer=new JPanel(new BorderLayout());footer.setOpaque(false);
        JLabel privacy=new JLabel("Güvenli hesap erişimi · Kişisel bilgileriniz korunur");privacy.setForeground(Tema.ikincil());privacy.setFont(new Font("Segoe UI",Font.PLAIN,10));footer.add(privacy,BorderLayout.SOUTH);right.add(footer,BorderLayout.SOUTH);
        root.add(left,BorderLayout.WEST);root.add(right,BorderLayout.CENTER);setContentPane(root);
        setSize(940,680);setMinimumSize(new Dimension(860,620));setLocationRelativeTo(owner);
        showMode(registerFirst,purpose);
    }

    private JPanel buildLoginForm(){
        JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));styleField(username);styleField(password);
        p.add(field("Kullanıcı adı, e-posta veya telefon",username));p.add(Box.createVerticalStrut(16));p.add(field("Şifre",password));
        JCheckBox show=new JCheckBox("Şifreyi göster");show.setOpaque(false);show.setForeground(Tema.ikincil());show.addActionListener(e->password.setEchoChar(show.isSelected()?(char)0:'•'));p.add(Box.createVerticalStrut(8));p.add(show);
        p.add(Box.createVerticalStrut(23));JButton login=primary("Giriş Yap  →");login.addActionListener(e->attemptLogin());password.addActionListener(e->attemptLogin());p.add(login);
        p.add(Box.createVerticalStrut(12));JPanel switcher=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));switcher.setOpaque(false);JLabel prompt=new JLabel("Henüz hesabınız yok mu?  ");prompt.setForeground(Tema.ikincil());JButton register=new JButton("Hasta hesabı oluştur");link(register);register.addActionListener(e->showMode(true,"Yeni hasta hesabınızı oluşturun."));switcher.add(prompt);switcher.add(register);p.add(switcher);
        p.add(Box.createVerticalGlue());JLabel info=new JLabel("Başhekim hesabı: bashekim  ·  İlk kurulum parolası: 123456");info.setForeground(Tema.ikincil());info.setFont(new Font("Segoe UI",Font.PLAIN,10));p.add(info);return p;
    }

    private JPanel buildRegisterForm(){
        JPanel p=new JPanel(new GridBagLayout());p.setOpaque(false);GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(4,6,4,6);c.fill=GridBagConstraints.HORIZONTAL;c.weightx=1;
        JTextField user=new JTextField(16),first=new JTextField(16),last=new JTextField(16),tc=new JTextField(16),birth=new JTextField(java.time.LocalDate.of(2000,1,1).toString(),16),phone=new JTextField(16),email=new JTextField(16);JPasswordField pass=new JPasswordField(16),confirm=new JPasswordField(16);JComboBox<String> gender=new JComboBox<>(new String[]{"K","E"});
        JComponent[] fields={user,first,last,tc,birth,gender,phone,email,pass,confirm};String[] labels={"Kullanıcı adı","Ad","Soyad","T.C. Kimlik No","Doğum tarihi (YYYY-AA-GG)","Cinsiyet","Telefon","E-posta (isteğe bağlı)","Şifre (en az 8 karakter)","Şifre tekrar"};
        for(int i=0;i<fields.length;i++){int row=i/2,col=i%2;c.gridx=col;c.gridy=row;c.weightx=1;JPanel f=field(labels[i],fields[i]);p.add(f,c);styleField(fields[i]);}
        c.gridx=0;c.gridy=5;c.gridwidth=2;c.weighty=1;p.add(Box.createVerticalGlue(),c);
        c.gridy=6;c.weighty=0;JButton create=primary("Hesabımı Oluştur  →");create.addActionListener(e->{try{
            String tcValue=tc.getText().trim(),emailValue=email.getText().trim(),phoneValue=phone.getText().replaceAll("[^0-9]","");
            if(user.getText().isBlank()||first.getText().isBlank()||last.getText().isBlank()||phoneValue.length()<10||phoneValue.length()>13)throw new IllegalArgumentException("Kullanıcı adı, ad, soyad ve geçerli telefon numarası zorunludur.");
            if(!validTurkishId(tcValue))throw new IllegalArgumentException("T.C. Kimlik No doğrulanamadı. 11 haneli geçerli bir numara girin.");
            java.time.LocalDate birthDate;try{birthDate=java.time.LocalDate.parse(birth.getText().trim());}catch(Exception ex){throw new IllegalArgumentException("Doğum tarihini YYYY-AA-GG biçiminde girin.");}
            if(!birthDate.isBefore(java.time.LocalDate.now()))throw new IllegalArgumentException("Doğum tarihi bugün veya gelecekte olamaz.");
            if(!emailValue.isBlank()&&!emailValue.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))throw new IllegalArgumentException("E-posta adresini kontrol edin.");
            String pw=new String(pass.getPassword()),pw2=new String(confirm.getPassword());if(pw.length()<8)throw new IllegalArgumentException("Şifre en az 8 karakter olmalıdır.");if(!pw.equals(pw2))throw new IllegalArgumentException("Şifreler birbiriyle eşleşmiyor.");
            db.registerPatient(user.getText().trim(),pw,first.getText().trim(),last.getText().trim(),tcValue,birthDate.toString(),String.valueOf(gender.getSelectedItem()),phone.getText().trim(),emailValue);
            username.setText(user.getText().trim());password.setText("");showMode(false,"Hesabınız oluşturuldu. Şimdi giriş yapabilirsiniz.");
         }catch(Exception ex){message.setText(ex.getMessage());JOptionPane.showMessageDialog(this,ex.getMessage(),"Kayıt oluşturulamadı",JOptionPane.WARNING_MESSAGE);}});p.add(create,c);
        c.gridy=7;JButton back=new JButton("Zaten hesabım var · Giriş yap");link(back);back.addActionListener(e->showMode(false,"Hesabınıza giriş yapın."));p.add(back,c);return p;
    }
    private boolean validTurkishId(String value){
        if(value==null||!value.matches("[1-9][0-9]{10}"))return false;int[] d=new int[11];for(int i=0;i<11;i++)d[i]=value.charAt(i)-'0';
        int odd=d[0]+d[2]+d[4]+d[6]+d[8],even=d[1]+d[3]+d[5]+d[7];
        return ((odd*7-even)%10+10)%10==d[9] && (java.util.Arrays.stream(d,0,10).sum()%10)==d[10];
    }

    private void showMode(boolean register,String purpose){((CardLayout)formHost.getLayout()).show(formHost,register?"register":"login");heading.setText(register?"Hasta hesabı oluştur":"Tekrar hoş geldiniz");subheading.setText(register?"VitaCore Klinik'e katılın.":purpose);message.setText(" ");}
    private void attemptLogin(){String u=username.getText().trim(),pw=new String(password.getPassword());if(u.equalsIgnoreCase("başhekim"))u="bashekim";if(u.isBlank()||pw.isBlank()){message.setText("Kullanıcı adı ve şifrenizi girin.");return;}try{Oturum session=db.login(u,pw);if(session==null){message.setText("Kullanıcı adı veya şifre hatalı ya da hesap pasif.");return;}dispose();onSuccess.accept(session);}catch(Exception ex){message.setText("Giriş yapılamadı. MySQL'i başlatıp database/VitaCore_Desktop_Kurulum.sql dosyasını içe aktarın. Ayrıntı: "+ex.getMessage());}}
    private JPanel field(String label,JComponent input){JPanel p=new JPanel(new BorderLayout(0,6));p.setOpaque(false);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,68));JLabel l=new JLabel(label);l.setForeground(Tema.ikincil());l.setFont(new Font("Segoe UI",Font.BOLD,11));p.add(l,BorderLayout.NORTH);p.add(input,BorderLayout.CENTER);return p;}
    private void styleField(JComponent f){f.setFont(Tema.normal());f.setForeground(Tema.metin());f.setBackground(Tema.yuzey2());f.setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(9,10,9,10)));f.setPreferredSize(new Dimension(220,42));f.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));if(f instanceof JTextField t)t.setCaretColor(Tema.turkuaz());}
    private JButton primary(String text){JButton b=new JButton(text);b.setForeground(Tema.koyuMu()?new Color(25,39,43):Color.WHITE);b.setBackground(teal);b.setFont(new Font("Segoe UI",Font.BOLD,13));b.setBorder(new EmptyBorder(13,18,13,18));b.setFocusPainted(false);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,48));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    private void link(JButton b){b.setForeground(Tema.turkuaz());b.setFont(new Font("Segoe UI",Font.BOLD,11));b.setBorderPainted(false);b.setContentAreaFilled(false);b.setFocusPainted(false);}
    private void connectionDialog(){JTextField host=new JTextField(db.getConfig().getHost()),port=new JTextField(db.getConfig().getPort()),database=new JTextField(db.getConfig().getDatabase()),user=new JTextField(db.getConfig().getUsername());JPasswordField pass=new JPasswordField(db.getConfig().getPassword());JPanel p=new JPanel(new GridLayout(0,2,8,8));p.add(new JLabel("Sunucu"));p.add(host);p.add(new JLabel("Port"));p.add(port);p.add(new JLabel("Veritabanı"));p.add(database);p.add(new JLabel("Kullanıcı"));p.add(user);p.add(new JLabel("Şifre"));p.add(pass);if(JOptionPane.showConfirmDialog(this,p,"MySQL bağlantı ayarları",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){try{db.getConfig().setHost(host.getText());db.getConfig().setPort(port.getText());db.getConfig().setDatabase(database.getText());db.getConfig().setUsername(user.getText());db.getConfig().setPassword(new String(pass.getPassword()));db.getConfig().save();message.setText("Bağlantı ayarları kaydedildi.");}catch(Exception ex){message.setText(ex.getMessage());}}}
}
