# VitaCore Klinik 5.17 – Masaüstü okunabilirlik düzeltmesi

- Ziyaretçi giriş ve kayıt eylemleri yan yana, özel Java Swing çizimiyle sunulur.
- Her iki temada da giriş/kayıt metni beyaz, koyu ve farklı renkli buton yüzeylerinde çizilir.
- Windows Look & Feel'in buton metni/arka planını ezmesi engellenir.
- Sol menü yazıları ve grup başlıkları büyütüldü; logo kaynağı yüksek çözünürlüklü 512 px PNG olarak güncellendi.
- Tablo başlıklarının yazı boyutu ve yüksekliği artırıldı; opak başlık yüzeyi zorlandı.
- WHO ana sayfa mini kartında konuya uygun klinik/sağlık görseli kullanılır.
- Ziyaretçi butonlarının açık/koyu tema kontrastı otomatik testlere eklendi.

## Doğrulama
- Java 17 hedefiyle derleme.
- SelfTest: 37 kontrol (tema kontrastı ve eylem butonları dahil).
- PreviewNavigationTest: 27 modülün ziyaretçi önizlemesinde açılması.
- Gerçek MySQL/XAMPP bağlantısı bu ortamda test edilmemiştir.
