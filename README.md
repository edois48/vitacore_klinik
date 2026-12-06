# VitaCore Klinik — Java Swing Masaüstü Otomasyonu 5.18

Bu sürüm Java Swing masaüstü klinik otomasyonunun devamıdır. Java Swing/JDBC mimarisi, MySQL şeması, demo verileri, 30 doktor portresi, poliklinik görselleri, klinik fotoğrafları, yüksek çözünürlüklü logo ve mevcut modüller korunmuştur. 5.18 ile poliklinik-hekim filtrelemesi, aylık sağlık takvimi, sıkça sorulan sorular, tıklanabilir sağlık kütüphanesi, genişletilmiş ilaç/dermokozmetik/takviye içerikleri, doktor atıflı değerlendirmeler, koyu tema menü kontrastı ve yüksek kaliteli görsel ölçekleme tamamlanmıştır.

## 5.11 güncellemeleri
- Renk paleti daha soft hale getirildi: dumanlı petrol, adaçayı, pudra mercan/yavru ağzı, lavanta, gök mavisi ve yumuşak amber; her vurgu rengi işlevine göre kullanılır.
- Açık/koyu tema yüzey, metin, kenarlık, seçim ve pasif bileşen kontrastları yeniden dengelendi.
- Sayfa oluşturulduktan sonra tüm Swing bileşen ağacı tema uyumundan geçirilir; açılır listeler özel renderer ile tema renklerine sabitlenir.
- Açılır menüler, popup öğeleri, listeler ve kaydırma alanları için tema renkleri merkezi olarak tanımlandı.
- Ana sayfa metin yerleşimlerinde HTML etiketleri azaltıldı; başlık/açıklama metinleri Swing bileşenleriyle satır kırar.
- Ana sayfanın KPI, klinik performans grafikleri, haftalık akış, branş dağılımı, dermokozmetik vitrini, WHO/kaynak kartları, günlük randevular, hekim vitrini ve hızlı işlem alanları korunup temaya uyarlandı.

## 5.10 güncellemeleri
- Renk sistemi tek renkli yeşil görünümden çıkarıldı: petrol/lacivert ana yüzeylerle birlikte yavru ağzı/mercan, lila/lavanta, turkuaz, gök mavisi, amber, pembe ve mint vurguları eklendi.
- Açık ve koyu temalarda yüzey, metin, kenarlık ve form renkleri yeniden dengelendi.
- Ana sayfaya Java Swing `Graphics2D` ile çizilen Klinik Performans Merkezi eklendi.
- Randevu durum grafiği mevcut dashboard istatistiklerini kullanır; haftalık yoğunluk ve branş ilgisi örnek veri olarak açıkça etiketlenir.
- Dermokozmetik vitrin görseli yenilendi.

## 5.9 güncellemeleri
- Hamburger menüsünün açtığı gezinme alanı ve kaydırma görünümü her iki temada da opak, sabit arka planlı ve yüksek kontrastlı hale getirildi; beyaz/varsayılan Swing yüzeyi sızması engellendi.
- Menü öğeleri, seçili/üzerine gelinen durumlar ve hamburger düğmesi merkezi tema renklerinden beslenir.
- Açık/koyu tema paleti logo ile uyumlu derin yeşil, adaçayı, dumanlı mavi ve mercan tonlarına çekildi; neon renklerden kaçınıldı.
- Popup menü, menü öğeleri ve kaydırma çubuklarının Swing varsayılanları da tema renklerine bağlandı.

## 5.8 güncellemeleri
- Ana sayfaya dermokozmetik/cilt sağlığı için yeni görsel vitrin kartı eklendi.
- WHO, T.C. Sağlık Bakanlığı ve bilimsel gelişmelere hızlı erişim sağlayan kaynak alanı eklendi.
- Yeni alanlar mevcut dermokozmetik ve sağlık gündemi sayfalarına bağlandı; demo içerik ile canlı kaynak akışı birbirinden ayrıdır.

## 5.7 ve önceki sürümler

## 4.3 güncellemeleri
- Haftalık klinik grafiği eksen, ölçek, değer etiketleri ve tema renkleriyle yeniden düzenlendi.
- Grafik açıkça temsili veri olarak etiketlenir; sabit demo değerlerinin canlı verilerle karıştırılması önlenir.

## 4.2 güncellemeleri
- Neon renkler yerine sofistike arduvaz, adaçayı, duman mavisi, mürdüm, sıcak kil ve amber paleti.
- Açık/koyu temada metin, form, tablo, seçim ve buton kontrastları merkezi tema sistemiyle düzenlendi.
- Ana sayfaya haftalık klinik akışı grafiği ve klinik bilgi/duyuru alanı eklendi; karşılama, hizmet görselleri, KPI, günlük randevular, hızlı işlemler, hekim vitrini ve kurumsal tanıtım birlikte sunulur.
- 30 doktor portresi, 10 poliklinik görseli, klinik fotoğrafları ve logo pakette korunur.

## 4.1 güncellemeleri
- Logo ile uyumlu derin lacivert/turkuaz ana marka ekseni ve çok renkli vurgu paleti.
- Açık ve koyu temada daha güçlü metin-yüzey kontrastı; tema tercihi kalıcıdır.
- Poliklinik kartlarında “Bölüm Bilgisi” penceresi.
- Poliklinik detayında görsel, açıklama, hekim sayısı, günlük kapasite, konum, hizmet alanları ve başvuru bilgileri.
- Detay penceresinden hekim listesine ve randevu akışına geçiş.

## Önceki 4.0 özellikleri
- Açılışta ziyaretçi ana sayfası; otomatik giriş penceresi yoktur.
- Ziyaretçi doktor ve poliklinikleri inceleyebilir. Randevu ve diğer işlem eylemleri giriş/kayıt paneline yönlendirir.
- Ana sayfa klinik görseli, poliklinik görselleri, KPI kartları, hızlı işlemler ve fotoğraflı hekim alanlarını içerir.
- Giriş/kayıt panelinde parola ve alan doğrulamaları bulunur.
- Randevu formu tarih seçici ve yarım saatlik saat seçenekleri kullanır. Geçmiş tarih ve Pazar günü engellenir.
- Randevu çakışmaları JDBC/veritabanı katmanında kontrol edilir.
- Hasta rolünün bağlantı ayarlarına erişimi kapalıdır.

## Kurulum
1. ZIP'i çıkarın ve IntelliJ IDEA'da `VitaCore-Desktop` klasörünü açın.
2. JDK 17+ seçin ve Maven projelerini yenileyin.
3. XAMPP MySQL'i başlatın. İlk kurulumda `database/VitaCore_Desktop_Kurulum.sql` dosyasını phpMyAdmin üzerinden içe aktarın. Mevcut veritabanınızdaki verileri yedeklemeden kurulum SQL'ini tekrar çalıştırmayın.
4. Gerekirse `config-example.properties` dosyasını örnek alarak `config/database.properties` oluşturun.
5. `src/main/java/vitacore/Main.java` dosyasını çalıştırın. MySQL gerektirmeyen görsel demo için `run-demo.bat` kullanılabilir.

Varsayılan yerel bağlantı: `127.0.0.1:3306`, veritabanı `vitacore_db`, kullanıcı `root`, şifre boş.

## Demo sınırları
- Doktor portreleri ve örnek hasta/randevu kayıtları temsili/kurgusaldır. Kurum adresi, telefon, tarihçe ve biyografiler gerçek kurum bilgileriyle değiştirilmeden gerçek bilgi olarak yayımlanmamalıdır.
- E-posta gönderim servisi bağlı değildir. Akıllı sağlık asistanı tanı koymaz; anahtar kelime tabanlı genel poliklinik yönlendirmesi yapar.
- Poliklinik içerikleri genel bilgilendirme amaçlıdır; tıbbi tanı veya tedavi önerisi değildir.
- Gerçek hasta verisiyle kullanım öncesinde güvenlik, erişim denetimi, yedekleme ve mevzuat gereklilikleri tamamlanmalıdır.

## Kontroller
Kaynaklar Java 17 ile derlenir. `vitacore.SelfTest` veritabanı gerektirmeyen temel kontrolleri çalıştırır. Bu kontroller gerçek MySQL entegrasyon testlerinin yerine geçmez.


## 5.13 – Yerel Java Swing masaüstü arayüzü
- Tam ekran ve sürekli görünür tam genişlikli sol gezinme paneli.
- `JMenuBar` / `JToolBar` ile klasik masaüstü komut yapısı.
- Ana panelde `JTabbedPane`, `JSplitPane`, `JTable`, `JList`, `JPanel` ve Java `Graphics2D` grafikler.
- Önceki 5.11 modülleri, tema sistemi, rol kontrolleri, veri katmanı ve varlıkları korunmuştur.
- Ayrıntılar: `CHANGELOG-5.13.md`.


## 5.14 – Menü okunabilirliği ve hasta güvenliği
- Sol menü artık Windows Look & Feel'den etkilenmeyen özel `SidebarNavButton` Swing bileşeniyle çizilir. Menü başlıkları iki temada da yüksek kontrastlıdır.
- Menü öğeleri 44 px yüksekliğe ve 12 pt yazıya sahiptir; uzun metinler kontrollü kısaltılır.
- Hasta tablosunda alerji kaydı olan satırlar mercan renkle vurgulanır ve uyarı tooltip'i gösterir. Alerjisi olan hastaları filtreleme seçeneği eklendi.
- Ekran görüntüleri 1366×768 çözünürlükte açık/koyu tema için üretilmiştir.
- Ayrıntılar: `CHANGELOG-5.14.md`.


## 5.15 – Görünürlük ve Java Swing modül güncellemesi
Ziyaretçi görünümünde artık tüm menü modülleri örnek verilerle salt-okunur incelenebilir. Kayıt, düzenleme ve gerçek kişisel verilere erişim oturum/rol kontrolünde kalır. Açık/koyu tema sol menüye de uygulanır. Ana panelde fotoğraflı Swing kısayolları, 6 KPI kartı ve tablo başlığı okunabilirliği iyileştirmeleri vardır. Logo `assets/brand/logo-mark.png` ve `assets/brand/logo.png` içinde yüksek çözünürlüklü olarak yenilenmiştir.


## 5.18 – Ana sayfa sağlık bilgi merkezi ve başhekimlik
- Ana sayfa üst bölümündeki hastane dış cephe görseli 390×190 alanla büyütüldü; insan portresi yerine klinik ve bölüm görselleri öne çıkarıldı.
- Ana sayfaya Başhekimlik kartı ve ayrı Swing Başhekimlik paneli eklendi. Başhekim adı/görevi demo verisidir; gerçek kurum bilgisi olarak kullanılmamalıdır.
- WHO / Dünya Sağlık Gündemi, İlaç Rehberi, Dermokozmetik, Vitamin & Takviyeler ve Sağlıklı Yaşam için küçük önizleme kartları eklendi. Her kartın “Gör” düğmesi ilgili Java Swing panelini açar.
- Sağlık Takvimi ana sayfada kısa hatırlatma kartı olarak yer alır ve mevcut takvim modülüne bağlanır.
- Sağlık bilgi modüllerindeki kaynak düğmeleri WHO, TİTCK, NIH ODS ve American Academy of Dermatology gibi resmî/kurumsal sayfalara yönlendirir. Bunlar canlı haber API entegrasyonu değildir.
- Ziyaretçi Giriş Yap / Kayıt Ol düğmeleri Look & Feel'den bağımsız özel Swing çizimiyle yeniden düzenlendi; açık ve koyu tema renkleri ayrı uygulanır.
- Sağlık bilgi kartları bilgilendirme amaçlıdır; kişisel tanı, ilaç dozu veya takviye önerisi üretmez.


## 5.18 – Klinik filtreleri, takvim ve sağlık bilgi merkezi

- Poliklinik-hekim filtresi seçilen bölüme göre daraltılır.
- Aylık sağlık takvimi, sıkça sorulan sorular ve açılabilir sağlık kütüphanesi eklendi.
- İlaç, dermokozmetik ve takviye bilgi kartları genişletildi.
- İlk kurulum yönetici girişi: `bashekim` / `123456` (SQL kurulum dosyası içe aktarıldıktan sonra). İlk girişte parolayı değiştirin.

## 5.18 – Son düzenlemeler
- Poliklinik detayındaki **Bu Bölümün Hekimleri** eylemi yalnızca seçili polikliniğin hekimlerini listeler; filtre ekran boyutu değiştiğinde korunur.
- Sağlık Takvimim gerçek aylık takvim görünümüne dönüştürüldü. Gün hücreleri seçilebilir, etkinlik işaretleri ve gün ayrıntıları görünür.
- Yardım menüsüne Sıkça Sorulan Sorular eklendi.
- Sağlık Kütüphanesi başlıkları ayrı ayrıntı pencereleri açar.
- Dermokozmetik, ilaç ve vitamin/takviye rehberleri yeni görseller ve daha ayrıntılı bilgilendirme kartları içerir.
- Hasta değerlendirmelerinde ilgili hekim ve branş bilgisi yer alır.
- Giriş ekranında `bashekim` veya `başhekim` kullanıcı adı ve ilk kurulum parolası `123456` kullanılabilir. Bu hesap yalnızca `database/VitaCore_Desktop_Kurulum.sql` içe aktarıldığında oluşur. İlk girişten sonra parolayı değiştirin.
- Kayıt ekranı kaydırılabilir; doğrulama hataları ayrı uyarı penceresinde gösterilir.
- Açık/koyu temada üst menü, popup menü ve aksiyon butonları temaya bağlanmıştır.
