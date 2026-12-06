# VitaCore Klinik 5.13 – Yerel Swing masaüstü düzeni

## Neden bu revizyon?
5.11 tabanındaki uygulama zaten Java Swing idi; ancak daraltılabilen/gizlenebilen gezinme, hamburger çekmecesi, web vitrini biçimindeki uzun ana sayfa ve kart ağırlıklı yerleşim masaüstü otomasyonundan çok web paneli hissi veriyordu. Bu sürüm görsel referansları değil, masaüstü etkileşim modelini temel alır.

## Yapılanlar
- Uygulama tam ekran açılır; sol navigasyon her zaman tam genişlikte ve görünürdür. Daraltma / açılır çekmece davranışı kaldırıldı.
- `JMenuBar` ile Dosya, Klinik İşlemleri, Sağlık Bilgi Merkezi, Görünüm ve Yardım menüleri eklendi.
- `JToolBar` ile arama, ana sayfa, tema, bildirim ve oturum araçları üst komut alanında toplandı.
- Ana sayfa pazarlama sitesi / web landing görünümünden çıkarılarak `JTabbedPane`, `JSplitPane`, `JTable`, `JList`, `JToolBar`, `JPanel` ve mevcut `Graphics2D` grafiklerinden oluşan operasyon konsoluna dönüştürüldü.
- Günlük randevu akışı, işlem durumları ve alerji kayıtlarına hızlı erişim aynı ekranda yer alır.
- WHO / Sağlık Gündemi, dermokozmetik, ilaç rehberi, sağlık dosyası, laboratuvar, doktor, poliklinik ve diğer mevcut modüller korunmuştur; sol menü ve menü çubuğundan erişilir.
- 5.11 kaynak kodundaki veritabanı, modeller, rol kontrolleri, içerik sayfaları ve görsel varlıklar başlangıç noktası olarak korunmuştur.

## Bilinen sınırlar
- WHO / Bakanlık / TİTCK içerik sayfası 5.11'de katalog/duyuru alanıdır; bu revizyon canlı haber API bağlantısı eklemez.
- Haftalık grafik örnek veridir ve ekranda bu şekilde etiketlenir.
- Tam ekran açılış ve menü etkileşimleri Xvfb altında test edilir; Windows cihazında gerçek MySQL bağlantısı ve kullanıcı rolü testleri ayrıca yapılmalıdır.
