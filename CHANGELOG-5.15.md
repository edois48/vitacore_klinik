# VitaCore Klinik 5.15 – Java Swing görünürlük, modül erişimi ve marka varlıkları

- Ziyaretçi önizlemesinde tüm modüller örnek verilerle salt-okunur açılır; modül görüntülemek için zorunlu giriş penceresi kaldırıldı.
- Kayıt/değişiklik işlemleri önizlemede kapalıdır; gerçek hasta verisi yalnızca rol kontrollü oturumda kullanılır.
- Sol gezinme alanı açık temada açık yüzey/koyu metin, koyu temada lacivert yüzey/açık metin kullanır. Seçili menü ve hover durumları tema ile eşleşir.
- Ziyaretçi alanındaki Giriş Yap/Kayıt Ol düğmeleri tema uyumlu, kontrastlı ve kenarlıklıdır.
- Tablo başlıkları 11 punto ve ana metin rengiyle güçlendirildi.
- Ana panele 6 istatistik kartı ve 4 fotoğraflı Swing modül kısayolu eklendi. Kısayollar Doktorlar, Poliklinikler, Dermokozmetik ve WHO/Sağlık Gündemi panellerini açar.
- Yeni yüksek çözünürlüklü VitaCore sembolü `assets/brand/logo-mark.png` ve yatay marka kilidi `assets/brand/logo.png` olarak eklendi. Logo ölçeklenirken kırpılmaması için `AssetImages.loadContained` kullanılır.
- Fotoğraflar proje içindeki `assets/` klasöründen Java `ImageIcon`/`BufferedImage` ile yüklenir. HTML/CSS sayfası eklenmedi.

## Doğrulama
Java 17 derleme ve otomatik test çalıştırılmalıdır. MySQL bağlantısı, gerçek kullanıcı rolleri ve tüm kayıt akışları Windows/XAMPP ortamında ayrıca uçtan uca doğrulanmalıdır.
