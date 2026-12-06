# VitaCore Klinik 5.17 – Kontrol Sonuçları

## Bu sürümde düzeltilenler
- Ziyaretçi Giriş Yap / Kayıt Ol düğmeleri yan yana ve yüksek kontrastlıdır; metinler her iki temada beyaz ve sabit çizilir.
- Sol menü, seçili öğe, grup başlıkları ve kullanıcı alanı tema renklerini `Tema` sınıfından alır.
- Logo 1200 × 1200 RGBA kaynak görselinden küçültülerek gösterilir.
- Tablo başlık fontu 12 puntoya ve başlık yüksekliği 46 px'e çıkarılmıştır.
- İkincil işlem düğmeleri ve üst araç çubuğu düğmeleri opak tema yüzeyinde çizilir.
- WHO, ilaç rehberi, dermokozmetik, vitamin/takviyeler, sağlıklı yaşam ve sağlık takvimi ana sayfa mini kartlarından ilgili Swing panellerine gider.
- Sağlık takvimi ziyaretçi modunda da herkese açık bilgi ekranıdır.
- Hastane dış cephe görseli ana sayfada büyük hero alanında korunmuştur; başhekimlik alanı da ana sayfadadır.

## Otomatik doğrulama
- `javac --release 17`: başarılı.
- `SelfTest`: 37/37 başarılı; açık/koyu tema metin kontrastı ve ziyaretçi eylem butonları dahil.
- `PreviewNavigationTest`: 27/27 modül ziyaretçi salt-okunur görünümde açıldı.
- Gerçek MySQL/XAMPP uçtan uca bağlantısı bu çalışma ortamında test edilmedi.

## Çalıştırma
Windows'ta JDK 17+ kurulu olmalıdır. `run-demo.bat` dosyasına çift tıklayarak ziyaretçi/örnek veri modunu açın. Maven paketini oluşturduktan sonra `run-app.bat` kullanılabilir.
