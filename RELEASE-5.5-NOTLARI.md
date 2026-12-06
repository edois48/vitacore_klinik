# VitaCore Klinik Desktop 5.5 – Sürüm Notları

Bu sürüm 5.4 üzerine geliştirilmiştir. Önceki ekran tasarımı, Java 17 ve Maven yapısı korunmuştur.

### Kurulum
1. ZIP dosyasını çıkarın.
2. MySQL kullanıyorsanız önce mevcut veritabanınızın yedeğini alın.
3. `database/VitaCore_Desktop_Kurulum.sql` dosyasını phpMyAdmin SQL sekmesinde çalıştırın.
4. `pom.xml` Maven bağımlılıklarını yenileyin ve projeyi Java 17 ile açın.
5. Uygulamayı başlatın.

> SQL betiği tablo silme komutu içermez; yine de canlı veritabanında her şema güncellemesinden önce yedek alın.

### Bu sürümde
- Denetim günlüğü ve yönetici denetim ekranı
- Çalışma çizelgesine bağlı randevu slot kontrolü
- Randevu ile ilişkilendirilebilen tahlil kaydı
- Doktorun yetkili hasta geçmişi erişimi için servis seviyesi kontrol ve kayıt
- Muayene kaydında transaction bütünlüğü

### Bilinen sınırlar
5.5 klinik kullanım için sertifikalı/üretime hazır bir sağlık bilgi sistemi değildir. Doktor geçmiş ekranı tüm kullanıcı akışlarına bağlanmamıştır; vardiya yönetim ekranı, gerçek laboratuvar onayı, canlı resmi bilgi kaynakları, PDF belge arşivi, bildirim entegrasyonu ve kapsamlı rol/izin yönetimi henüz tamamlanmamıştır. Demo profiller ve bilgi katalogları gerçek kişi/kurum verisi olarak kullanılmamalıdır.
