# VitaCore Klinik 4.0 — Demo Final Adayı

## Önemli geliştirmeler
- Ziyaretçi ana sayfasında yalnızca herkese açık gezinme alanları görünür; randevu CTA'sı giriş/kayıt panelini açar.
- Üst gezinme alanı sadeleştirildi; dar kalan Giriş/Kayıt butonları nedeniyle oluşan metin kesilmesi giderildi.
- Sol menü satır yüksekliği azaltıldı; ziyaretçi menüsü daha dengeli hale getirildi.
- Randevu oluşturma paneli takvim tarih seçici ve yarım saatlik saat seçimi kullanır.
- Geçmiş tarih, Pazar günü ve mesai dışı saatler reddedilir.
- Aynı hasta veya doktorun aynı tarih/saatteki aktif randevusu veritabanı işleminde engellenir.
- Randevu listesi artan tarih/saat sıralamasıyla gösterilir.
- Kayıt paneline şifre tekrar alanı eklendi; T.C. kimlik no, e-posta, telefon ve doğum tarihi kontrolleri sıkılaştırıldı.
- Veritabanı ayarları ziyaretçi giriş penceresinden kaldırıldı.
- Hasta rolünün bağlantı ayarlarına erişimi kapatıldı.
- Açık/koyu tema tercihi kullanıcı bilgisayarında saklanır.

## Doğrulama
- `javac --release 17` ile bütün ana kaynaklar derlendi.
- `vitacore.SelfTest`: 7/7 başarılı.
- Gerçek Swing pencerelerinden ana sayfa, doktorlar, poliklinikler, randevular, koyu tema, giriş ve kayıt ekran görüntüleri üretildi.
- Gerçek MySQL bağlantısı ve uçtan uca kayıt/randevu testi bu ortamda yapılamadı; yerel XAMPP veritabanında denenmelidir.
