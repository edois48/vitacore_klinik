# VitaCore Klinik 4.1 — Tema ve Poliklinik Bilgi Güncellemesi

## Görsel sistem
- Logo ile uyumlu derin lacivert ve turkuaz ana marka ekseni korundu.
- Açık temada daha açık, ferah yüzeyler; koyu temada daha derin lacivert yüzeyler ve daha parlak metin kontrastı tanımlandı.
- Mavi, mor, mercan, amber, yeşil, pembe ve camgöbeği vurgu renkleri eklendi/güçlendirildi.
- Kart yüzeylerinin vurgu rengiyle hafif renklendirilmesi her iki temada da kontrastı koruyacak şekilde ayarlandı.

## Poliklinikler
- Her poliklinik kartında artık “Bölüm Bilgisi” eylemi bulunur.
- Bölüm bilgi penceresinde poliklinik görseli, tanıtım, hekim sayısı, günlük kapasite ve konum gösterilir.
- Uzmanlık alanına göre hizmet başlıkları ve hangi durumlarda başvurulabileceğine ilişkin genel bilgilendirme eklendi.
- Bilgilendirme metinlerinde bunun tanı/tedavi önerisi olmadığı açıkça belirtilir.
- Bilgi penceresinden ilgili hekim listesine veya randevu akışına geçilebilir.

## Korunanlar
- Java Swing/JDBC mimarisi, logo, doktor portreleri, poliklinik görselleri, veritabanı şeması ve 4.0 iş akışları korunmuştur.

## Kontroller
- Java 17 ile tüm ana ve test kaynakları derlendi.
- Swing ekranları sanal ekran ortamında yeniden açılarak açık/koyu tema ve poliklinik sayfası görüntüleri alındı.
- Veritabanı gerektirmeyen SelfTest kontrolleri ayrıca çalıştırılmalıdır; gerçek MySQL entegrasyonu teslim alan bilgisayarda test edilmelidir.
