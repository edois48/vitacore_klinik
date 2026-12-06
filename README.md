# VitaCore Klinik — Java Swing Masaüstü Otomasyonu 5.7

Bu sürüm 4.0 Demo paketinin devamıdır. Java Swing/JDBC mimarisi, MySQL şeması, demo verileri, 30 doktor portresi, poliklinik görselleri, klinik fotoğrafları ve mevcut modüller korunmuştur.

## 5.7 güncellemeleri
- Üst çubuk ve yan menü logoları ana sayfaya dönüş sağlar.
- Ana sayfa alt bilgi bağlantıları açılır/kapanır; Sıkça Sorulan Sorular ayrı bir ekranda görüntülenir.
- Demo kurum bilgileri ve iletişim kısıtları ilgili ekranlarda açıkça belirtilir.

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
1. Depoyu IntelliJ IDEA'da açın.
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
