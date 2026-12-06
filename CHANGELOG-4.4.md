# VitaCore Klinik 4.4 — Kampüsüm Nerede paleti ve tema düzeltmeleri

## Görsel sistem
- Kampüsüm Nerede sunumunda kullanılan koyu ördek yeşili + yavru ağzı yaklaşımı VitaCore markasına uyarlanarak ana renk ailesi yapıldı.
- İkincil tonlar adaçayı, taş, duman mavisi, mürdüm, kil/terracotta, bronz ve yumuşak pembe olarak çeşitlendirildi.
- Açık/koyu temada metin, yüzey, kenarlık ve vurgu renkleri ayrı ayrı tanımlandı.
- Açılır seçim kutuları için tema uyumlu liste hücresi renderer'ı eklendi; açılır listenin arka planı, seçili satırı ve yazı rengi artık açık/koyu temaya bağlanıyor.
- Swing Look-and-Feel varsayılanlarına ComboBox, PopupMenu ve MenuItem renkleri eklendi.

## Örnek çalışmaların kullanımı
- Kullanıcının gönderdiği `ntp.zip` içindeki `Tema`, `ModernButon`, `YuvarlakPanel`, `ArkaPlanTasarimi`, `MetinKutusuTasarimi`, `TabloTasarimi` ve `KartPanelTasarimi` örneklerinin yaklaşımı korunarak VitaCore bileşenlerine uyarlanmıştır.
- Gönderilen VitaCore web arayüz kolajındaki açık/koyu tema eşliği, fotoğraflı hizmet alanları, doktor kartları ve ana sayfa hiyerarşisi masaüstü Swing düzeni için referans alınmıştır.
- Doktor ve poliklinik görsel havuzu korundu. 30 doktor görseli ve 11 bölüm görseli hash kontrolünde birbirinden farklıdır.

## Mevcut iş akışları
- Hasta self-registration akışı `registerPatient` üzerinden hasta rolü oluşturur; kayıt formunda rol seçimi yoktur.
- Oturum açıldığında menü erişimi role göre filtrelenir (yönetici, doktor, danışma, hasta).
- Bu sürüm yeni bir klinik iş akışı veya canlı rapor servisi iddiası taşımaz; gerçek veriler MySQL bağlantısı ve yetkili servis metotlarıyla sağlanır.

## Doğrulama
- Java kaynak derlemesi başarılı.
- Self-test: 27/27 başarılı; açık/koyu tema metin ve vurgu kontrast kontrolleri dahil.
- Doktor fotoğrafları: 30 dosya, yinelenen içerik bulunmadı.
- Poliklinik/bölüm görselleri: 11 dosya, yinelenen içerik bulunmadı.
