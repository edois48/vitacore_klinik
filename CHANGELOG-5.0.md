# VitaCore Klinik 5.0 – Klinik Operasyon Güncellemesi

## Eklenenler
- Doktor çalışma takvimi ekranı: branş, gün ve demo müsaitlik filtresi.
- Doktor kataloğunda demo müsaitlik filtresi.
- Hasta Sıra & Çağrı ekranı: bekleyen randevuları listeleme, hastayı muayenede durumuna alma ve muayeneyi tamamlandı olarak işaretleme.
- Laboratuvar ekranında hasta adlarının baş harf + yıldız biçiminde maskelenmesi.
- Doktor oturumundaki ana panel randevu listesinde hasta adlarının maskelenmesi.
- Ana panele bekleyen tahlil ve doktor kadrosu göstergeleri ile sıra ekranına hızlı erişim.

## Veri ve işleyiş notları
- Demo/önizleme modunda çalışma takvimi ve müsaitlik örnek veridir; gerçek vardiya, izin ve randevu çakışma altyapısı değildir.
- Canlı modda sıra ekranındaki çağırma/tamamlandı işlemleri mevcut randevu `durum` alanını günceller.
- Laboratuvar hasta adı maskelemesi arayüz seviyesindedir; veritabanındaki kayıt adını değiştirmez.
- Ana paneldeki haftalık grafik hâlâ temsili dağılımdır.
- Başhekim atamasını yönetim panelinden değiştirme, gelişmiş personel/rol yönetimi, kalıcı vardiya yönetimi, gerçek bildirim gönderimi ve PDF/Excel raporlama sonraki geliştirme işidir.
- Dış ekran/TV üzerinden otomatik hasta çağırma entegrasyonu dahil değildir; çağrı durumu uygulama içinde gösterilir.

## Doğrulama
- Java kaynak derlemesi başarılı.
- SelfTest: 27/27 başarılı (açık/koyu tema kontrast kontrolleri dahil).
