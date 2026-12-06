# VitaCore Klinik 5.15 – Kontrol Sonuçları

- Java kaynakları `javac --release 17` ile derlendi.
- `SelfTest`: 33/33 başarılı. Açık/koyu tema, sol menü ve seçili menü metin kontrastı dahil.
- `PreviewNavigationTest`: 26/26 menü modülü ziyaretçi önizlemesinde açıldı; zorunlu giriş penceresi çıkmadı.
- Açık/koyu ana panel, WHO sağlık gündemi ve dermokozmetik ekran görüntüleri üretildi.
- HTML/HTM sayfası yok; masaüstü arayüzü Java Swing'dir.
- Görseller `assets/` klasöründe paketlenmiştir; logo yüksek çözünürlüklü ve alfa kanallı PNG'dir.

## Yerel ortamda ayrıca doğrulanacaklar
- IntelliJ IDEA / Windows üzerinde JDK 17 ile açılış.
- XAMPP MySQL bağlantısı ve gerçek oturum açma.
- Gerçek kullanıcı rollerinde veri erişim izinleri.
- Canlı WHO / Sağlık Bakanlığı / TİTCK haber akışı bu demoda bağlı değildir; modül resmî kaynak kategorileri ve örnek katalog içerir.
- Gerçek hasta verisiyle kullanım öncesi güvenlik ve mevzuat doğrulaması.
