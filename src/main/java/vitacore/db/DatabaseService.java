package vitacore.db;

import vitacore.model.Oturum;
import vitacore.model.Secenek;
import java.sql.*;
import java.util.*;
import java.lang.reflect.Method;

/** PHP API kullanmadan MySQL'e JDBC ile bağlanan masaüstü veri katmanı. */
public class DatabaseService {
    private final DbConfig config;
    public DatabaseService(DbConfig config){this.config=config;}
    public DbConfig getConfig(){return config;}

    public Connection connect() throws SQLException {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch(ClassNotFoundException e){ throw new SQLException("MySQL JDBC sürücüsü bulunamadı. IntelliJ IDEA'da Maven projesini yenileyip bağımlılıkların indirilmesini bekleyin.",e); }
        return DriverManager.getConnection(config.jdbcUrl(),config.getUsername(),config.getPassword());
    }
    public String testConnection() throws SQLException { try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT DATABASE(), VERSION()")){r.next();return "Bağlantı başarılı · " + r.getString(1) + " · MySQL " + r.getString(2);} }

    public Oturum login(String username,String password) throws Exception {
        if(username!=null && username.trim().equalsIgnoreCase("başhekim"))username="bashekim";
        String sql="SELECT id,kullanici_adi,sifre_hash,COALESCE(ad_soyad,kullanici_adi) ad_soyad,rol,COALESCE(aktif,1) aktif,hasta_id,doktor_id FROM kullanicilar WHERE kullanici_adi=? OR email=? OR telefon=? LIMIT 1";
        try(Connection c=connect();PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,username);p.setString(2,username);p.setString(3,username);
            try(ResultSet r=p.executeQuery()){
                if(!r.next())return null;
                if(r.getInt("aktif")!=1)return null;
                if(!verifyPassword(password,r.getString("sifre_hash")))return null;
                int patient=r.getInt("hasta_id");Integer patientId=r.wasNull()?null:patient;
                int doctor=r.getInt("doktor_id");Integer doctorId=r.wasNull()?null:doctor;
                return new Oturum(r.getInt("id"),r.getString("kullanici_adi"),r.getString("ad_soyad"),r.getString("rol"),patientId,doctorId);
            }
        }
    }
    private boolean verifyPassword(String plain,String stored) throws Exception {
        if(stored==null)return false;
        if(stored.startsWith("$2")){
            try { Class<?> b=Class.forName("org.mindrot.jbcrypt.BCrypt");Method m=b.getMethod("checkpw",String.class,String.class);String normalized=PasswordHashCompatibility.normalize(stored);return Boolean.TRUE.equals(m.invoke(null,plain,normalized)); }
            catch(ClassNotFoundException e){throw new SQLException("PHP uyumlu BCrypt doğrulaması için jbcrypt bağımlılığı yüklenmemiş. Maven penceresinden Reload All Maven Projects seçin.",e);}
        }
        if(stored.startsWith("PLAIN$"))return stored.substring(6).equals(plain); // Yalnızca yerel eski test kayıtları için.
        return false;
    }
    public String hashPassword(String plain) throws Exception {
        Class<?> b=Class.forName("org.mindrot.jbcrypt.BCrypt");Method salt=b.getMethod("gensalt",int.class);Method hash=b.getMethod("hashpw",String.class,String.class);String s=(String)salt.invoke(null,12);return (String)hash.invoke(null,plain,s);
    }

    public List<Map<String,Object>> query(String sql,Object...args) throws SQLException {
        try(Connection c=connect();PreparedStatement p=c.prepareStatement(sql)){bind(p,args);try(ResultSet r=p.executeQuery()){List<Map<String,Object>> rows=new ArrayList<>();ResultSetMetaData md=r.getMetaData();while(r.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=md.getColumnCount();i++)row.put(md.getColumnLabel(i),r.getObject(i));rows.add(row);}return rows;}}
    }
    public int update(String sql,Object...args) throws SQLException {try(Connection c=connect();PreparedStatement p=c.prepareStatement(sql)){bind(p,args);return p.executeUpdate();}}
    private void bind(PreparedStatement p,Object...args)throws SQLException{for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);}
    public int scalarInt(String sql,Object...args)throws SQLException{try(Connection c=connect();PreparedStatement p=c.prepareStatement(sql)){bind(p,args);try(ResultSet r=p.executeQuery()){return r.next()?r.getInt(1):0;}}}

    public Map<String,Integer> dashboardStats() throws SQLException {
        Map<String,Integer> m=new LinkedHashMap<>();m.put("patients",scalarInt("SELECT COUNT(*) FROM hastalar"));m.put("today",scalarInt("SELECT COUNT(*) FROM randevular WHERE randevu_tarihi=CURDATE() AND durum<>'iptal'"));m.put("waiting",scalarInt("SELECT COUNT(*) FROM randevular WHERE randevu_tarihi=CURDATE() AND durum='bekliyor'"));m.put("completed",scalarInt("SELECT COUNT(*) FROM randevular WHERE randevu_tarihi=CURDATE() AND durum='tamamlandi'"));m.put("doctors",scalarInt("SELECT COUNT(*) FROM doktorlar"));m.put("departments",scalarInt("SELECT COUNT(*) FROM poliklinikler"));return m;
    }
    public Map<String,Integer> dashboardStatsForPatient(int patientId) throws SQLException {
        Map<String,Integer> m=new LinkedHashMap<>();
        m.put("patients",1);
        m.put("today",scalarInt("SELECT COUNT(*) FROM randevular WHERE hasta_id=? AND randevu_tarihi=CURDATE() AND durum<>'iptal'",patientId));
        m.put("waiting",scalarInt("SELECT COUNT(*) FROM randevular WHERE hasta_id=? AND durum='bekliyor'",patientId));
        m.put("completed",scalarInt("SELECT COUNT(*) FROM randevular WHERE hasta_id=? AND durum='tamamlandi'",patientId));
        m.put("doctors",scalarInt("SELECT COUNT(DISTINCT doktor_id) FROM randevular WHERE hasta_id=?",patientId));
        m.put("departments",scalarInt("SELECT COUNT(DISTINCT d.poliklinik_id) FROM randevular r JOIN doktorlar d ON d.id=r.doktor_id WHERE r.hasta_id=?",patientId));
        return m;
    }
    public Map<String,Integer> dashboardStatsForDoctor(int doctorId) throws SQLException {
        Map<String,Integer> m=new LinkedHashMap<>();
        m.put("patients",scalarInt("SELECT COUNT(DISTINCT hasta_id) FROM randevular WHERE doktor_id=?",doctorId));
        m.put("today",scalarInt("SELECT COUNT(*) FROM randevular WHERE doktor_id=? AND randevu_tarihi=CURDATE() AND durum<>'iptal'",doctorId));
        m.put("waiting",scalarInt("SELECT COUNT(*) FROM randevular WHERE doktor_id=? AND durum='bekliyor'",doctorId));
        m.put("completed",scalarInt("SELECT COUNT(*) FROM randevular WHERE doktor_id=? AND durum='tamamlandi'",doctorId));
        m.put("doctors",1);
        m.put("departments",1);
        return m;
    }
    public void registerPatient(String username,String password,String first,String last,String tc,String birth,String gender,String phone,String email) throws Exception {
        String hash=hashPassword(password);
        try(Connection c=connect()){
            c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("INSERT INTO hastalar(tc_no,ad,soyad,dogum_tarihi,cinsiyet,telefon) VALUES(?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                p.setString(1,tc);p.setString(2,first);p.setString(3,last);p.setDate(4,java.sql.Date.valueOf(birth));p.setString(5,gender);p.setString(6,phone);p.executeUpdate();
                try(ResultSet keys=p.getGeneratedKeys()) {if(!keys.next())throw new SQLException("Hasta kaydı oluşturulamadı.");int patientId=keys.getInt(1);
                    try(PreparedStatement u=c.prepareStatement("INSERT INTO kullanicilar(kullanici_adi,sifre_hash,ad_soyad,rol,aktif,email,telefon,hasta_id) VALUES(?,?,?,'hasta',1,?,?,?)")){
                        u.setString(1,username);u.setString(2,hash);u.setString(3,first+" "+last);u.setString(4,email.isBlank()?null:email);u.setString(5,phone);u.setInt(6,patientId);u.executeUpdate();
                    }
                }
            } c.commit();
        } catch(Exception e){throw e;}
    }

    public List<Map<String,Object>> patients(String q) throws SQLException {
        String like="%"+(q==null?"":q.trim())+"%";
        return query("SELECT id,CONCAT(ad,' ',soyad) ad_soyad,tc_no,telefon,COALESCE(kan_grubu,'-') kan_grubu,COALESCE(acil_durum,'Standart') acil_durum,COALESCE(boy_cm,'') boy_cm,COALESCE(kilo_kg,'') kilo_kg,COALESCE(alerji_durumu,'') alerji_durumu,COALESCE(kronik_not,'') kronik_not,dogum_tarihi,cinsiyet FROM hastalar WHERE CONCAT(ad,' ',soyad) LIKE ? OR tc_no LIKE ? OR telefon LIKE ? ORDER BY ad,soyad",like,like,like);
    }
    public void addPatient(String tc,String ad,String soyad,String birth,String gender,String phone,String blood,String height,String weight,String allergies,String chronic,String priority) throws SQLException {
        String sql="INSERT INTO hastalar (tc_no,ad,soyad,dogum_tarihi,cinsiyet,telefon,kan_grubu,boy_cm,kilo_kg,alerji_durumu,kronik_not,acil_durum) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        update(sql,tc,ad,soyad,java.sql.Date.valueOf(birth),gender,phone,blood,decimalOrNull(height),decimalOrNull(weight),emptyNull(allergies),emptyNull(chronic),priority);
    }
    public void updatePatient(int id,String tc,String ad,String soyad,String birth,String gender,String phone,String blood,String height,String weight,String allergies,String chronic,String priority)throws SQLException{
        update("UPDATE hastalar SET tc_no=?,ad=?,soyad=?,dogum_tarihi=?,cinsiyet=?,telefon=?,kan_grubu=?,boy_cm=?,kilo_kg=?,alerji_durumu=?,kronik_not=?,acil_durum=? WHERE id=?",tc,ad,soyad,java.sql.Date.valueOf(birth),gender,phone,blood,decimalOrNull(height),decimalOrNull(weight),emptyNull(allergies),emptyNull(chronic),priority,id);
    }
    private Object decimalOrNull(String s){if(s==null||s.trim().isEmpty())return null;return new java.math.BigDecimal(s.replace(',','.'));}
    private String emptyNull(String s){return s==null||s.trim().isEmpty()?null:s.trim();}

    public List<Map<String,Object>> doctors(String q) throws SQLException {
        String like="%"+(q==null?"":q.trim())+"%";
        return query("SELECT d.id,d.unvan,d.ad_soyad,p.id poliklinik_id,p.ad poliklinik,COALESCE(dp.biyografi,'') biyografi,COALESCE(dp.universite,'') universite,COALESCE(CAST(dp.mezuniyet_yili AS CHAR),'') mezuniyet_yili,COALESCE(dp.uzmanlik_kurumu,'') uzmanlik_kurumu,COALESCE(CAST(dp.uzmanlik_yili AS CHAR),'') uzmanlik_yili,COALESCE(dp.onceki_gorevler,'') onceki_gorevler,COALESCE(DATE_FORMAT(dp.vita_core_baslangic,'%d.%m.%Y'),'') vita_core_baslangic,COALESCE(dp.fotograf_yolu,CONCAT('assets/doctors/doctor-',d.id,'.jpg')) fotograf_yolu,COALESCE((SELECT GROUP_CONCAT(CONCAT(CASE s.haftanin_gunu WHEN 1 THEN 'Pzt' WHEN 2 THEN 'Sal' WHEN 3 THEN 'Çar' WHEN 4 THEN 'Per' WHEN 5 THEN 'Cum' ELSE 'Hafta sonu' END,' ',TIME_FORMAT(s.baslangic_saati,'%H:%i'),'–',TIME_FORMAT(s.bitis_saati,'%H:%i')) ORDER BY s.haftanin_gunu SEPARATOR ' · ') FROM doktor_calisma_saatleri s WHERE s.doktor_id=d.id AND s.aktif=1),'Saat bilgisi için danışın') calisma_saatleri FROM doktorlar d JOIN poliklinikler p ON p.id=d.poliklinik_id LEFT JOIN doktor_profilleri dp ON dp.doktor_id=d.id WHERE d.ad_soyad LIKE ? OR p.ad LIKE ? ORDER BY p.ad,d.ad_soyad",like,like);
    }
    public List<Map<String,Object>> departments() throws SQLException {return query("SELECT p.id,p.ad,p.konum,p.gunluk_kapasite,COUNT(d.id) doktor_sayisi FROM poliklinikler p LEFT JOIN doktorlar d ON d.poliklinik_id=p.id GROUP BY p.id,p.ad,p.konum,p.gunluk_kapasite ORDER BY p.ad");}
    public List<Map<String,Object>> appointments(String date,String status) throws SQLException {
        StringBuilder sql=new StringBuilder("SELECT r.id,r.hasta_id,r.doktor_id,r.randevu_tarihi,r.randevu_saati,r.durum,r.notlar,CONCAT(h.ad,' ',h.soyad) hasta,CONCAT(d.unvan,' ',d.ad_soyad) doktor,p.ad poliklinik FROM randevular r JOIN hastalar h ON h.id=r.hasta_id JOIN doktorlar d ON d.id=r.doktor_id JOIN poliklinikler p ON p.id=d.poliklinik_id WHERE 1=1");List<Object> args=new ArrayList<>();if(date!=null&&!date.isBlank()){sql.append(" AND r.randevu_tarihi=?");args.add(java.sql.Date.valueOf(date));}if(status!=null&&!status.equals("Tümü")){sql.append(" AND r.durum=?");args.add(status);}sql.append(" ORDER BY r.randevu_tarihi DESC,r.randevu_saati DESC");return query(sql.toString(),args.toArray());
    }
    public List<Map<String,Object>> todayAppointments() throws SQLException {return query("SELECT DATE_FORMAT(r.randevu_saati,'%H:%i') saat,CONCAT(h.ad,' ',h.soyad) hasta,CONCAT(d.unvan,' ',d.ad_soyad) doktor,r.durum FROM randevular r JOIN hastalar h ON h.id=r.hasta_id JOIN doktorlar d ON d.id=r.doktor_id WHERE r.randevu_tarihi=CURDATE() AND r.durum<>'iptal' ORDER BY r.randevu_saati LIMIT 12");}
    public List<Map<String,Object>> todayAppointmentsForPatient(int patientId) throws SQLException {return query("SELECT DATE_FORMAT(r.randevu_saati,'%H:%i') saat,CONCAT(h.ad,' ',h.soyad) hasta,CONCAT(d.unvan,' ',d.ad_soyad) doktor,r.durum FROM randevular r JOIN hastalar h ON h.id=r.hasta_id JOIN doktorlar d ON d.id=r.doktor_id WHERE r.hasta_id=? AND r.randevu_tarihi=CURDATE() AND r.durum<>'iptal' ORDER BY r.randevu_saati LIMIT 12",patientId);}
    public List<Map<String,Object>> todayAppointmentsForDoctor(int doctorId) throws SQLException {return query("SELECT DATE_FORMAT(r.randevu_saati,'%H:%i') saat,CONCAT(h.ad,' ',h.soyad) hasta,CONCAT(d.unvan,' ',d.ad_soyad) doktor,r.durum FROM randevular r JOIN hastalar h ON h.id=r.hasta_id JOIN doktorlar d ON d.id=r.doktor_id WHERE r.doktor_id=? AND r.randevu_tarihi=CURDATE() AND r.durum<>'iptal' ORDER BY r.randevu_saati LIMIT 12",doctorId);}
    public List<Secenek> patientOptions() throws SQLException {List<Secenek> l=new ArrayList<>();for(Map<String,Object> r:query("SELECT id,CONCAT(ad,' ',soyad) ad FROM hastalar ORDER BY ad,soyad"))l.add(new Secenek(num(r,"id"),str(r,"ad")));return l;}
    public List<Secenek> patientOptions(int patientId) throws SQLException {List<Secenek> l=new ArrayList<>();for(Map<String,Object> r:query("SELECT id,CONCAT(ad,' ',soyad) ad FROM hastalar WHERE id=?",patientId))l.add(new Secenek(num(r,"id"),str(r,"ad")));return l;}
    public List<Secenek> patientOptionsForDoctor(int doctorId) throws SQLException {List<Secenek> l=new ArrayList<>();for(Map<String,Object> r:query("SELECT DISTINCT h.id,CONCAT(h.ad,' ',h.soyad) ad FROM hastalar h JOIN randevular r ON r.hasta_id=h.id WHERE r.doktor_id=? ORDER BY ad",doctorId))l.add(new Secenek(num(r,"id"),str(r,"ad")));return l;}
    public List<Map<String,Object>> patientsForDoctor(int doctorId,String q) throws SQLException {
        String like="%"+(q==null?"":q.trim())+"%";
        return query("SELECT h.id,CONCAT(h.ad,' ',h.soyad) ad_soyad,h.tc_no,h.telefon,COALESCE(h.kan_grubu,'-') kan_grubu,COALESCE(h.acil_durum,'Standart') acil_durum,COALESCE(h.boy_cm,'') boy_cm,COALESCE(h.kilo_kg,'') kilo_kg,COALESCE(h.alerji_durumu,'') alerji_durumu,COALESCE(h.kronik_not,'') kronik_not,h.dogum_tarihi,h.cinsiyet FROM hastalar h WHERE (CONCAT(h.ad,' ',h.soyad) LIKE ? OR h.tc_no LIKE ? OR h.telefon LIKE ?) AND EXISTS(SELECT 1 FROM randevular r WHERE r.hasta_id=h.id AND r.doktor_id=?) ORDER BY h.ad,h.soyad",like,like,like,doctorId);
    }
    public List<Map<String,Object>> patientAppointments(int patientId,String status) throws SQLException {
        return query("SELECT r.id,r.hasta_id,r.doktor_id,r.randevu_tarihi,r.randevu_saati,r.durum,r.notlar,CONCAT(h.ad,' ',h.soyad) hasta,CONCAT(d.unvan,' ',d.ad_soyad) doktor,p.ad poliklinik FROM randevular r JOIN hastalar h ON h.id=r.hasta_id JOIN doktorlar d ON d.id=r.doktor_id JOIN poliklinikler p ON p.id=d.poliklinik_id WHERE r.hasta_id=? AND (?='Tümü' OR r.durum=?) ORDER BY r.randevu_tarihi DESC,r.randevu_saati DESC",patientId,status,status);
    }
    public List<Map<String,Object>> doctorAppointments(int doctorId,String status) throws SQLException {
        return query("SELECT r.id,r.hasta_id,r.doktor_id,r.randevu_tarihi,r.randevu_saati,r.durum,r.notlar,CONCAT(h.ad,' ',h.soyad) hasta,CONCAT(d.unvan,' ',d.ad_soyad) doktor,p.ad poliklinik FROM randevular r JOIN hastalar h ON h.id=r.hasta_id JOIN doktorlar d ON d.id=r.doktor_id JOIN poliklinikler p ON p.id=d.poliklinik_id WHERE r.doktor_id=? AND (?='Tümü' OR r.durum=?) ORDER BY r.randevu_tarihi DESC,r.randevu_saati DESC",doctorId,status,status);
    }
    public List<Map<String,Object>> patientLabs(int patientId) throws SQLException {return query("SELECT t.id,CONCAT(h.ad,' ',h.soyad) hasta,t.randevu_id,t.tahlil_adi,t.sonuc_degeri,t.referans_araligi,COALESCE(t.birim,'') birim,t.durum,DATE_FORMAT(t.tarih,'%d.%m.%Y %H:%i') tarih,COALESCE(t.notlar,'') notlar FROM tahliller t JOIN hastalar h ON h.id=t.hasta_id WHERE t.hasta_id=? ORDER BY t.tarih DESC",patientId);}
    public List<Map<String,Object>> doctorLabs(int doctorId) throws SQLException {return query("SELECT t.id,CONCAT(h.ad,' ',h.soyad) hasta,t.randevu_id,t.tahlil_adi,t.sonuc_degeri,t.referans_araligi,COALESCE(t.birim,'') birim,t.durum,DATE_FORMAT(t.tarih,'%d.%m.%Y %H:%i') tarih,COALESCE(t.notlar,'') notlar FROM tahliller t JOIN hastalar h ON h.id=t.hasta_id WHERE t.doktor_id=? OR EXISTS(SELECT 1 FROM randevular r WHERE r.id=t.randevu_id AND r.doktor_id=?) ORDER BY t.tarih DESC",doctorId,doctorId);}
    public List<Secenek> appointmentOptionsForDoctor(int doctorId) throws SQLException {List<Secenek> l=new ArrayList<>();for(Map<String,Object> r:query("SELECT r.id,CONCAT('#',r.id,' · ',h.ad,' ',h.soyad,' · ',DATE_FORMAT(r.randevu_tarihi,'%d.%m.%Y'),' ',TIME_FORMAT(r.randevu_saati,'%H:%i')) ad FROM randevular r JOIN hastalar h ON h.id=r.hasta_id WHERE r.doktor_id=? AND r.durum IN ('bekliyor','muayenede') ORDER BY r.randevu_tarihi,r.randevu_saati",doctorId))l.add(new Secenek(num(r,"id"),str(r,"ad")));return l;}
    public List<Secenek> doctorOptions() throws SQLException {List<Secenek> l=new ArrayList<>();for(Map<String,Object> r:query("SELECT d.id,CONCAT(d.unvan,' ',d.ad_soyad,' · ',p.ad) ad FROM doktorlar d JOIN poliklinikler p ON p.id=d.poliklinik_id ORDER BY p.ad,d.ad_soyad"))l.add(new Secenek(num(r,"id"),str(r,"ad")));return l;}
    public List<Secenek> appointmentOptions() throws SQLException {List<Secenek> l=new ArrayList<>();for(Map<String,Object> r:query("SELECT r.id,CONCAT('#',r.id,' · ',h.ad,' ',h.soyad,' · ',DATE_FORMAT(r.randevu_tarihi,'%d.%m.%Y'),' ',TIME_FORMAT(r.randevu_saati,'%H:%i')) ad FROM randevular r JOIN hastalar h ON h.id=r.hasta_id WHERE r.durum IN ('bekliyor','muayenede') ORDER BY r.randevu_tarihi,r.randevu_saati"))l.add(new Secenek(num(r,"id"),str(r,"ad")));return l;}
    public void addAppointment(int patientId,int doctorId,String date,String time,String note) throws SQLException {
        final java.time.LocalDate selectedDate;
        final java.time.LocalTime selectedTime;
        try { selectedDate=java.time.LocalDate.parse(date); selectedTime=java.time.LocalTime.parse(time.length()==5?time:time.substring(0,5)); }
        catch (RuntimeException ex) { throw new SQLException("Tarih veya saat biçimi geçersiz. Tarih YYYY-AA-GG, saat SS:DD olmalıdır.",ex); }
        if(selectedDate.isBefore(java.time.LocalDate.now())) throw new SQLException("Geçmiş bir tarihe randevu oluşturulamaz.");
        if(selectedDate.getDayOfWeek()==java.time.DayOfWeek.SUNDAY) throw new SQLException("Pazar günleri klinik randevusu oluşturulamaz.");
        if(selectedTime.isBefore(java.time.LocalTime.of(8,0)) || !selectedTime.isBefore(java.time.LocalTime.of(18,0))) throw new SQLException("Randevu saati 08:00–17:30 arasında olmalıdır.");
        int weekday=selectedDate.getDayOfWeek().getValue()+1; // MySQL DAYOFWEEK: Pazar=1, Pazartesi=2
        List<Map<String,Object>> shifts=query("SELECT baslangic_saati,bitis_saati,slot_dakika FROM doktor_calisma_saatleri WHERE doktor_id=? AND haftanin_gunu=? AND aktif=1",doctorId,weekday);
        if(shifts.isEmpty())throw new SQLException("Doktor bu tarihte çalışma programında görünmüyor.");
        boolean inShift=false;
        for(Map<String,Object> shift:shifts){
            java.time.LocalTime start=((java.sql.Time)shift.get("baslangic_saati")).toLocalTime();
            java.time.LocalTime end=((java.sql.Time)shift.get("bitis_saati")).toLocalTime();
            int slot=((Number)shift.get("slot_dakika")).intValue();
            if(!selectedTime.isBefore(start)&&selectedTime.plusMinutes(slot).compareTo(end)<=0&&java.time.Duration.between(start,selectedTime).toMinutes()%Math.max(1,slot)==0){inShift=true;break;}
        }
        if(!inShift)throw new SQLException("Seçilen saat doktorun kayıtlı çalışma programı ve randevu aralığıyla uyuşmuyor.");
        try(Connection c=connect()){
            c.setAutoCommit(false);
            try {
                java.sql.Date sqlDate=java.sql.Date.valueOf(selectedDate);
                java.sql.Time sqlTime=Time.valueOf(selectedTime);
                try(PreparedStatement check=c.prepareStatement("SELECT COUNT(*) FROM randevular WHERE doktor_id=? AND randevu_tarihi=? AND randevu_saati=? AND durum<>'iptal'")){
                    check.setInt(1,doctorId);check.setDate(2,sqlDate);check.setTime(3,sqlTime);
                    try(ResultSet rs=check.executeQuery()){rs.next();if(rs.getInt(1)>0)throw new SQLException("Bu doktorun seçilen tarih ve saatte başka bir randevusu var.");}
                }
                try(PreparedStatement check=c.prepareStatement("SELECT COUNT(*) FROM randevular WHERE hasta_id=? AND randevu_tarihi=? AND randevu_saati=? AND durum<>'iptal'")){
                    check.setInt(1,patientId);check.setDate(2,sqlDate);check.setTime(3,sqlTime);
                    try(ResultSet rs=check.executeQuery()){rs.next();if(rs.getInt(1)>0)throw new SQLException("Hastanın aynı tarih ve saatte başka bir randevusu bulunuyor.");}
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO randevular(hasta_id,doktor_id,randevu_tarihi,randevu_saati,durum,notlar) VALUES(?,?,?,?, 'bekliyor',?)")){
                    p.setInt(1,patientId);p.setInt(2,doctorId);p.setDate(3,sqlDate);p.setTime(4,sqlTime);p.setString(5,note);p.executeUpdate();
                }
                audit(c,null,"RANDEVU_OLUSTUR","randevular",null,"Hasta ID: "+patientId+", Doktor ID: "+doctorId+", Tarih: "+date+" "+time);
                c.commit();
            } catch(Exception e){c.rollback();if(e instanceof SQLException se)throw se;throw new SQLException(e);}
            finally{c.setAutoCommit(true);}
        }
    }
    public void updateAppointmentStatus(int id,String status)throws SQLException{updateAppointmentStatus(id,status,null);}
    public void updateAppointmentStatus(int id,String status,Integer actorUserId)throws SQLException{
        Set<String> allowed=Set.of("bekliyor","muayenede","tamamlandi","iptal");
        if(!allowed.contains(status))throw new SQLException("Geçersiz randevu durumu.");
        try(Connection c=connect()){
            c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("UPDATE randevular SET durum=? WHERE id=?")){
                p.setString(1,status);p.setInt(2,id);if(p.executeUpdate()!=1)throw new SQLException("Randevu bulunamadı.");
            }
            audit(c,actorUserId,"RANDEVU_DURUM_GUNCELLE", "randevular",id,"Yeni durum: "+status);
            c.commit();
        }
    }
    private void audit(Connection c,Integer actor,String action,String entity,Integer entityId,String detail)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("INSERT INTO vitacore_audit_log(actor_user_id,action_name,entity_name,entity_id,detail_text) VALUES(?,?,?,?,?)")){
            if(actor==null)p.setNull(1,Types.INTEGER);else p.setInt(1,actor);
            p.setString(2,action);p.setString(3,entity);if(entityId==null)p.setNull(4,Types.INTEGER);else p.setInt(4,entityId);
            p.setString(5,detail==null?"":detail);p.executeUpdate();
        }
    }
    public List<Map<String,Object>> auditLogs(int limit)throws SQLException{
        int safe=Math.max(1,Math.min(limit,500));
        return query("SELECT a.id,COALESCE(u.ad_soyad,'Sistem') kullanici,a.action_name islem,a.entity_name kayit_turu,a.entity_id kayit_id,a.detail_text detay,DATE_FORMAT(a.created_at,'%d.%m.%Y %H:%i:%s') tarih FROM vitacore_audit_log a LEFT JOIN kullanicilar u ON u.id=a.actor_user_id ORDER BY a.id DESC LIMIT "+safe);
    }
    /** Doktor yalnızca kendi randevusu bulunan hastanın kayıtlarını açabilir; her erişim denetlenir. */
    public List<Map<String,Object>> doctorPatientHistory(int patientId,int doctorId,int actorUserId)throws SQLException{
        int permitted=scalarInt("SELECT COUNT(*) FROM randevular WHERE hasta_id=? AND doktor_id=?",patientId,doctorId);
        if(permitted==0)throw new SQLException("Bu hastanın kayıtlarına erişim yetkiniz yok. Önce ilgili doktor-hasta ilişkisi bulunmalıdır.");
        try(Connection c=connect()){
            c.setAutoCommit(false);
            audit(c,actorUserId,"HASTA_SAGLIK_GECMISI_ERISIM","hastalar",patientId,"Doktor ID: "+doctorId);
            c.commit();
        }
        return query("SELECT r.randevu_tarihi tarih,p.ad poliklinik,CONCAT(d.unvan,' ',d.ad_soyad) doktor,r.durum,COALESCE(m.tani,'-') tani,COALESCE(m.recete,'') recete FROM randevular r JOIN doktorlar d ON d.id=r.doktor_id JOIN poliklinikler p ON p.id=d.poliklinik_id LEFT JOIN muayeneler m ON m.randevu_id=r.id WHERE r.hasta_id=? ORDER BY r.randevu_tarihi DESC LIMIT 100",patientId);
    }
    public void addExamination(int appointmentId,String complaint,String diagnosis,String prescription,String assessment,String followup)throws SQLException{
        Map<String,Object> a=queryOne("SELECT hasta_id,doktor_id FROM randevular WHERE id=?",appointmentId);if(a==null)throw new SQLException("Randevu bulunamadı.");
        try(Connection c=connect()){
            c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("INSERT INTO muayeneler(randevu_id,hasta_id,doktor_id,sikayet,tani,recete,degerlendirme,takip_notu) VALUES(?,?,?,?,?,?,?,?)")){
                p.setInt(1,appointmentId);p.setObject(2,a.get("hasta_id"));p.setObject(3,a.get("doktor_id"));p.setString(4,complaint);p.setString(5,diagnosis);p.setString(6,prescription);p.setString(7,assessment);p.setString(8,followup);p.executeUpdate();
            }
            try(PreparedStatement p=c.prepareStatement("UPDATE randevular SET durum='tamamlandi' WHERE id=?")){p.setInt(1,appointmentId);p.executeUpdate();}
            audit(c,null,"MUAYENE_KAYDET","muayeneler",null,"Randevu ID: "+appointmentId);
            c.commit();
        }
    }
    public List<Map<String,Object>> labs() throws SQLException {return query("SELECT t.id,CONCAT(h.ad,' ',h.soyad) hasta,t.randevu_id,t.tahlil_adi,t.sonuc_degeri,t.referans_araligi,COALESCE(t.birim,'') birim,t.durum,DATE_FORMAT(t.tarih,'%d.%m.%Y %H:%i') tarih,COALESCE(t.notlar,'') notlar FROM tahliller t JOIN hastalar h ON h.id=t.hasta_id ORDER BY t.tarih DESC");}
    public void addLab(int patientId,Integer doctorId,String name,String value,String reference,String unit,String status,String note)throws SQLException{addLab(patientId,doctorId,null,name,value,reference,unit,status,note,null);}
    public void addLab(int patientId,Integer doctorId,Integer appointmentId,String name,String value,String reference,String unit,String status,String note,Integer actorUserId)throws SQLException{
        if(name==null||name.isBlank()||value==null||value.isBlank())throw new SQLException("Tahlil adı ve sonuç alanı zorunludur.");
        if(appointmentId!=null){
            Map<String,Object> a=queryOne("SELECT hasta_id,doktor_id FROM randevular WHERE id=?",appointmentId);
            if(a==null||num(a,"hasta_id")!=patientId)throw new SQLException("Seçilen randevu bu hastaya ait değil.");
            if(doctorId!=null&&num(a,"doktor_id")!=doctorId)throw new SQLException("Seçilen randevu bu doktora ait değil.");
        }
        try(Connection c=connect()){
            c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("INSERT INTO tahliller(hasta_id,doktor_id,randevu_id,tahlil_adi,sonuc_degeri,referans_araligi,birim,durum,notlar) VALUES(?,?,?,?,?,?,?,?,?)")){
                p.setInt(1,patientId);if(doctorId==null)p.setNull(2,Types.INTEGER);else p.setInt(2,doctorId);if(appointmentId==null)p.setNull(3,Types.INTEGER);else p.setInt(3,appointmentId);
                p.setString(4,name.trim());p.setString(5,value.trim());p.setString(6,reference);p.setString(7,unit);p.setString(8,status);p.setString(9,note);p.executeUpdate();
            }
            audit(c,actorUserId,"TAHLIL_KAYDET","tahliller",null,"Hasta ID: "+patientId+", Randevu ID: "+appointmentId+", Test: "+name);
            c.commit();
        }
    }
    public List<Map<String,Object>> healthRecords(int patientId)throws SQLException{return query("SELECT id,tur,ad,aciklama,ilac_dozu,kullanim_sikligi,kullanim_yolu,aktif,DATE_FORMAT(olusturulma_tarihi,'%d.%m.%Y') tarih FROM hasta_saglik_kayitlari WHERE hasta_id=? ORDER BY aktif DESC,olusturulma_tarihi DESC",patientId);}
    public void addHealthRecord(int patientId,String type,String name,String description,String dose,String frequency,String route)throws SQLException{update("INSERT INTO hasta_saglik_kayitlari(hasta_id,tur,ad,aciklama,ilac_dozu,kullanim_sikligi,kullanim_yolu,aktif) VALUES(?,?,?,?,?,?,?,1)",patientId,type,name,description,dose,frequency,route);}
    public List<Map<String,Object>> patientVisits(int patientId)throws SQLException{return query("SELECT r.randevu_tarihi tarih,p.ad poliklinik,CONCAT(d.unvan,' ',d.ad_soyad) doktor,r.durum,COALESCE(m.tani,'-') tani,COALESCE(m.recete,'') recete FROM randevular r JOIN doktorlar d ON d.id=r.doktor_id JOIN poliklinikler p ON p.id=d.poliklinik_id LEFT JOIN muayeneler m ON m.randevu_id=r.id WHERE r.hasta_id=? ORDER BY r.randevu_tarihi DESC LIMIT 100",patientId);}
    public void addDepartment(String name,String location,int capacity)throws SQLException{update("INSERT INTO poliklinikler(ad,konum,gunluk_kapasite) VALUES(?,?,?)",name,location,capacity);}
    public void addDoctor(int deptId,String title,String name)throws SQLException{update("INSERT INTO doktorlar(poliklinik_id,unvan,ad_soyad) VALUES(?,?,?)",deptId,title,name);}
    public Map<String,Object> queryOne(String sql,Object...args)throws SQLException{List<Map<String,Object>> l=query(sql,args);return l.isEmpty()?null:l.get(0);}
    public static String str(Map<String,Object> row,String key){Object v=row.get(key);return v==null?"":String.valueOf(v);}
    public static int num(Map<String,Object> row,String key){Object v=row.get(key);return v instanceof Number n?n.intValue():0;}
}
