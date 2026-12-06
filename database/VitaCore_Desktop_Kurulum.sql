-- VitaCore Klinik Java Swing Masaustu Otomasyonu
-- Guvenli/tekrar calistirilabilir kurulum: Var olan tablo veya klinik kayitlarini SILMEZ.
-- phpMyAdmin -> SQL sekmesinde butun dosyayi calistirin.
CREATE DATABASE IF NOT EXISTS vitacore_db CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
USE vitacore_db;

CREATE TABLE IF NOT EXISTS poliklinikler (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 ad VARCHAR(120) NOT NULL,
 konum VARCHAR(120) NOT NULL DEFAULT 'Klinik ana bina',
 gunluk_kapasite INT UNSIGNED NOT NULL DEFAULT 24
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS doktorlar (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 poliklinik_id INT UNSIGNED NOT NULL,
 unvan VARCHAR(60) NOT NULL DEFAULT 'Uzm. Dr.',
 ad_soyad VARCHAR(120) NOT NULL,
 KEY idx_desktop_doktor_poliklinik (poliklinik_id),
 CONSTRAINT fk_desktop_doktor_poliklinik FOREIGN KEY (poliklinik_id) REFERENCES poliklinikler(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS hastalar (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 tc_no CHAR(11) NULL,
 ad VARCHAR(80) NOT NULL,
 soyad VARCHAR(80) NOT NULL,
 dogum_tarihi DATE NULL,
 cinsiyet ENUM('K','E') NULL,
 telefon VARCHAR(30) NOT NULL,
 kan_grubu VARCHAR(15) NULL,
 boy_cm DECIMAL(5,2) NULL,
 kilo_kg DECIMAL(5,2) NULL,
 alerji_durumu TEXT NULL,
 acil_durum VARCHAR(30) NOT NULL DEFAULT 'Standart',
 kronik_not TEXT NULL,
 kullanici_id INT UNSIGNED NULL,
 kayit_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 UNIQUE KEY uq_desktop_tc (tc_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS kullanicilar (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 kullanici_adi VARCHAR(60) NOT NULL,
 sifre_hash VARCHAR(255) NOT NULL,
 ad_soyad VARCHAR(120) NULL,
 rol VARCHAR(20) NOT NULL DEFAULT 'danisma',
 aktif TINYINT(1) NOT NULL DEFAULT 1,
 email VARCHAR(190) NULL,
 telefon VARCHAR(25) NULL,
 hasta_id INT UNSIGNED NULL,
 doktor_id INT UNSIGNED NULL,
 olusturulma_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 UNIQUE KEY uq_desktop_username (kullanici_adi)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS randevular (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 hasta_id INT UNSIGNED NOT NULL,
 doktor_id INT UNSIGNED NOT NULL,
 randevu_tarihi DATE NOT NULL,
 randevu_saati TIME NOT NULL,
 durum VARCHAR(20) NOT NULL DEFAULT 'bekliyor',
 notlar VARCHAR(255) NULL,
 olusturulma_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 KEY idx_desktop_randevu_doktor_tarih (doktor_id,randevu_tarihi,randevu_saati)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS muayeneler (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 randevu_id INT UNSIGNED NOT NULL,
 hasta_id INT UNSIGNED NULL,
 doktor_id INT UNSIGNED NULL,
 sikayet TEXT NOT NULL,
 tani TEXT NOT NULL,
 recete TEXT NULL,
 degerlendirme TEXT NULL,
 takip_notu TEXT NULL,
 muayene_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 KEY idx_desktop_muayene_randevu (randevu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS tahliller (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 hasta_id INT UNSIGNED NOT NULL,
 doktor_id INT UNSIGNED NULL,
 tahlil_adi VARCHAR(150) NOT NULL,
 sonuc_degeri VARCHAR(100) NOT NULL,
 referans_araligi VARCHAR(100) NULL,
 birim VARCHAR(40) NULL,
 referans_alt DECIMAL(12,4) NULL,
 referans_ust DECIMAL(12,4) NULL,
 birim_notu VARCHAR(160) NULL,
 durum VARCHAR(30) NOT NULL DEFAULT 'Normal',
 notlar VARCHAR(255) NULL,
 tarih TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 KEY idx_desktop_tahlil_hasta (hasta_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS doktor_profilleri (
 doktor_id INT UNSIGNED NOT NULL PRIMARY KEY,
 biyografi TEXT NULL,
 universite VARCHAR(180) NULL,
 mezuniyet_yili SMALLINT UNSIGNED NULL,
 uzmanlik_kurumu VARCHAR(180) NULL,
 uzmanlik_yili SMALLINT UNSIGNED NULL,
 onceki_gorevler TEXT NULL,
 vita_core_baslangic DATE NULL,
 fotograf_yolu VARCHAR(255) NULL,
 aktif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS doktor_calisma_saatleri (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 doktor_id INT UNSIGNED NOT NULL,
 haftanin_gunu TINYINT UNSIGNED NOT NULL,
 baslangic_saati TIME NOT NULL,
 bitis_saati TIME NOT NULL,
 slot_dakika SMALLINT UNSIGNED NOT NULL DEFAULT 30,
 aktif TINYINT(1) NOT NULL DEFAULT 1,
 UNIQUE KEY uq_desktop_doktor_slot (doktor_id,haftanin_gunu,baslangic_saati,bitis_saati)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS hasta_olcumleri (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 hasta_id INT UNSIGNED NOT NULL,
 boy_cm DECIMAL(5,2) NOT NULL,
 kilo_kg DECIMAL(5,2) NOT NULL,
 bmi DECIMAL(5,2) NOT NULL,
 olcum_tarihi DATE NOT NULL,
 notlar VARCHAR(255) NULL,
 olusturulma_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 KEY idx_desktop_olcum_hasta (hasta_id,olcum_tarihi)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

CREATE TABLE IF NOT EXISTS hasta_saglik_kayitlari (
 id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 hasta_id INT UNSIGNED NOT NULL,
 tur ENUM('alerji','kronik_hastalik','ilac') NOT NULL,
 ad VARCHAR(150) NOT NULL,
 aciklama VARCHAR(500) NULL,
 ilac_dozu VARCHAR(100) NULL,
 kullanim_sikligi VARCHAR(120) NULL,
 kullanim_yolu VARCHAR(80) NULL,
 baslangic_tarihi DATE NULL,
 bitis_tarihi DATE NULL,
 aktif TINYINT(1) NOT NULL DEFAULT 1,
 olusturulma_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 KEY idx_desktop_saglik_hasta (hasta_id,tur,aktif)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- Eski sürümden gelen tablolara ihtiyaç duyulan eksik alanları veri silmeden ekle.
SET @db = DATABASE();
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE kullanicilar ADD COLUMN ad_soyad VARCHAR(120) NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kullanicilar' AND COLUMN_NAME='ad_soyad'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE kullanicilar ADD COLUMN email VARCHAR(190) NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kullanicilar' AND COLUMN_NAME='email'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE kullanicilar ADD COLUMN telefon VARCHAR(25) NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kullanicilar' AND COLUMN_NAME='telefon'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE kullanicilar ADD COLUMN aktif TINYINT(1) NOT NULL DEFAULT 1','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kullanicilar' AND COLUMN_NAME='aktif'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE kullanicilar ADD COLUMN hasta_id INT UNSIGNED NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kullanicilar' AND COLUMN_NAME='hasta_id'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE kullanicilar ADD COLUMN doktor_id INT UNSIGNED NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kullanicilar' AND COLUMN_NAME='doktor_id'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
-- Eski surumlerde rol ENUM olabilir; 'hasta' rolunu da saklayabilmek icin metin alani yapilir. Satirlar korunur.
ALTER TABLE kullanicilar MODIFY COLUMN rol VARCHAR(20) NOT NULL DEFAULT 'danisma';
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE hastalar ADD COLUMN boy_cm DECIMAL(5,2) NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='hastalar' AND COLUMN_NAME='boy_cm'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE hastalar ADD COLUMN kilo_kg DECIMAL(5,2) NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='hastalar' AND COLUMN_NAME='kilo_kg'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE hastalar ADD COLUMN alerji_durumu TEXT NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='hastalar' AND COLUMN_NAME='alerji_durumu'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE hastalar ADD COLUMN acil_durum VARCHAR(30) NOT NULL DEFAULT ''Standart''','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='hastalar' AND COLUMN_NAME='acil_durum'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE hastalar ADD COLUMN kronik_not TEXT NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='hastalar' AND COLUMN_NAME='kronik_not'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE hastalar ADD COLUMN kullanici_id INT UNSIGNED NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='hastalar' AND COLUMN_NAME='kullanici_id'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE muayeneler ADD COLUMN hasta_id INT UNSIGNED NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='muayeneler' AND COLUMN_NAME='hasta_id'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE muayeneler ADD COLUMN doktor_id INT UNSIGNED NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='muayeneler' AND COLUMN_NAME='doktor_id'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE muayeneler ADD COLUMN degerlendirme TEXT NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='muayeneler' AND COLUMN_NAME='degerlendirme'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE muayeneler ADD COLUMN takip_notu TEXT NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='muayeneler' AND COLUMN_NAME='takip_notu'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE tahliller ADD COLUMN birim VARCHAR(40) NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='tahliller' AND COLUMN_NAME='birim'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;

-- 10 poliklinik (tekrar calistirilabilir, mevcut kayitlari degistirmez).
INSERT INTO poliklinikler(ad,konum,gunluk_kapasite) SELECT v.ad,'Klinik ana bina',24 FROM (
 SELECT 'Kardiyoloji' ad UNION ALL SELECT 'Dahiliye' UNION ALL SELECT 'Dermatoloji' UNION ALL SELECT 'Nöroloji' UNION ALL SELECT 'Ortopedi ve Travmatoloji' UNION ALL SELECT 'Göz Hastalıkları' UNION ALL SELECT 'Kulak Burun Boğaz' UNION ALL SELECT 'Kadın Hastalıkları ve Doğum' UNION ALL SELECT 'Çocuk Sağlığı ve Hastalıkları' UNION ALL SELECT 'Beslenme ve Diyetetik'
) v WHERE NOT EXISTS(SELECT 1 FROM poliklinikler p WHERE p.ad=v.ad);

-- 30 hekim: her isim-poliklik kombinasyonu bir kez eklenir.
INSERT INTO doktorlar(poliklinik_id,ad_soyad,unvan)
SELECT p.id,v.ad,v.unvan FROM (
 SELECT 'Kardiyoloji' pol,'Aylin Demir' ad,'Prof. Dr.' unvan UNION ALL SELECT 'Kardiyoloji','Mert Yalçın','Doç. Dr.' UNION ALL SELECT 'Kardiyoloji','Selin Aras','Uzm. Dr.'
 UNION ALL SELECT 'Dahiliye','Ece Karaca','Prof. Dr.' UNION ALL SELECT 'Dahiliye','Barış Aydın','Doç. Dr.' UNION ALL SELECT 'Dahiliye','Derya Şahin','Uzm. Dr.'
 UNION ALL SELECT 'Dermatoloji','Cemre Aksoy','Prof. Dr.' UNION ALL SELECT 'Dermatoloji','Emre Kılıç','Doç. Dr.' UNION ALL SELECT 'Dermatoloji','Aslı Erdem','Uzm. Dr.'
 UNION ALL SELECT 'Nöroloji','Deniz Öztürk','Prof. Dr.' UNION ALL SELECT 'Nöroloji','Kerem Yıldız','Doç. Dr.' UNION ALL SELECT 'Nöroloji','İpek Güneş','Uzm. Dr.'
 UNION ALL SELECT 'Ortopedi ve Travmatoloji','Onur Çetin','Prof. Dr.' UNION ALL SELECT 'Ortopedi ve Travmatoloji','Seda Koç','Doç. Dr.' UNION ALL SELECT 'Ortopedi ve Travmatoloji','Can Eren','Uzm. Dr.'
 UNION ALL SELECT 'Göz Hastalıkları','Bahar Yılmaz','Prof. Dr.' UNION ALL SELECT 'Göz Hastalıkları','Tolga Şen','Doç. Dr.' UNION ALL SELECT 'Göz Hastalıkları','Elif Kurt','Uzm. Dr.'
 UNION ALL SELECT 'Kulak Burun Boğaz','Ozan Polat','Prof. Dr.' UNION ALL SELECT 'Kulak Burun Boğaz','Cansu Tekin','Doç. Dr.' UNION ALL SELECT 'Kulak Burun Boğaz','Arda Keskin','Uzm. Dr.'
 UNION ALL SELECT 'Kadın Hastalıkları ve Doğum','Mina Acar','Prof. Dr.' UNION ALL SELECT 'Kadın Hastalıkları ve Doğum','Kaan Bulut','Doç. Dr.' UNION ALL SELECT 'Kadın Hastalıkları ve Doğum','Zeynep Sönmez','Uzm. Dr.'
 UNION ALL SELECT 'Çocuk Sağlığı ve Hastalıkları','Pelin Uçar','Prof. Dr.' UNION ALL SELECT 'Çocuk Sağlığı ve Hastalıkları','Bora Yavuz','Doç. Dr.' UNION ALL SELECT 'Çocuk Sağlığı ve Hastalıkları','Nehir Akın','Uzm. Dr.'
 UNION ALL SELECT 'Beslenme ve Diyetetik','Gizem Tan','Uzm. Dyt.' UNION ALL SELECT 'Beslenme ve Diyetetik','Eylül Önder','Uzm. Dyt.' UNION ALL SELECT 'Beslenme ve Diyetetik','Eren Sarı','Dyt.'
) v JOIN poliklinikler p ON p.ad=v.pol
WHERE NOT EXISTS(SELECT 1 FROM doktorlar d WHERE d.poliklinik_id=p.id AND d.ad_soyad=v.ad);

-- Hekim profili ve benzersiz fotoğraf yolu. Fotoğraflar uygulama ZIP'indeki assets/doctors klasöründedir.
INSERT INTO doktor_profilleri(doktor_id,biyografi,aktif,fotograf_yolu)
SELECT d.id,CONCAT(d.ad_soyad,' · ',p.ad,' alanında hasta odaklı ve bilimsel klinik yaklaşım.'),1,
CASE d.ad_soyad
 WHEN 'Aylin Demir' THEN 'assets/doctors/doctor-1.jpg' WHEN 'Mert Yalçın' THEN 'assets/doctors/doctor-2.jpg' WHEN 'Selin Aras' THEN 'assets/doctors/doctor-3.jpg'
 WHEN 'Ece Karaca' THEN 'assets/doctors/doctor-4.jpg' WHEN 'Barış Aydın' THEN 'assets/doctors/doctor-5.jpg' WHEN 'Derya Şahin' THEN 'assets/doctors/doctor-6.jpg'
 WHEN 'Cemre Aksoy' THEN 'assets/doctors/doctor-7.jpg' WHEN 'Emre Kılıç' THEN 'assets/doctors/doctor-8.jpg' WHEN 'Aslı Erdem' THEN 'assets/doctors/doctor-9.jpg'
 WHEN 'Deniz Öztürk' THEN 'assets/doctors/doctor-10.jpg' WHEN 'Kerem Yıldız' THEN 'assets/doctors/doctor-11.jpg' WHEN 'İpek Güneş' THEN 'assets/doctors/doctor-12.jpg'
 WHEN 'Onur Çetin' THEN 'assets/doctors/doctor-13.jpg' WHEN 'Seda Koç' THEN 'assets/doctors/doctor-14.jpg' WHEN 'Can Eren' THEN 'assets/doctors/doctor-15.jpg'
 WHEN 'Bahar Yılmaz' THEN 'assets/doctors/doctor-16.jpg' WHEN 'Tolga Şen' THEN 'assets/doctors/doctor-17.jpg' WHEN 'Elif Kurt' THEN 'assets/doctors/doctor-18.jpg'
 WHEN 'Ozan Polat' THEN 'assets/doctors/doctor-19.jpg' WHEN 'Cansu Tekin' THEN 'assets/doctors/doctor-20.jpg' WHEN 'Arda Keskin' THEN 'assets/doctors/doctor-21.jpg'
 WHEN 'Mina Acar' THEN 'assets/doctors/doctor-22.jpg' WHEN 'Kaan Bulut' THEN 'assets/doctors/doctor-23.jpg' WHEN 'Zeynep Sönmez' THEN 'assets/doctors/doctor-24.jpg'
 WHEN 'Pelin Uçar' THEN 'assets/doctors/doctor-25.jpg' WHEN 'Bora Yavuz' THEN 'assets/doctors/doctor-26.jpg' WHEN 'Nehir Akın' THEN 'assets/doctors/doctor-27.jpg'
 WHEN 'Gizem Tan' THEN 'assets/doctors/doctor-28.jpg' WHEN 'Eylül Önder' THEN 'assets/doctors/doctor-29.jpg' WHEN 'Eren Sarı' THEN 'assets/doctors/doctor-30.jpg' END
FROM doktorlar d JOIN poliklinikler p ON p.id=d.poliklinik_id
WHERE d.ad_soyad IN ('Aylin Demir','Mert Yalçın','Selin Aras','Ece Karaca','Barış Aydın','Derya Şahin','Cemre Aksoy','Emre Kılıç','Aslı Erdem','Deniz Öztürk','Kerem Yıldız','İpek Güneş','Onur Çetin','Seda Koç','Can Eren','Bahar Yılmaz','Tolga Şen','Elif Kurt','Ozan Polat','Cansu Tekin','Arda Keskin','Mina Acar','Kaan Bulut','Zeynep Sönmez','Pelin Uçar','Bora Yavuz','Nehir Akın','Gizem Tan','Eylül Önder','Eren Sarı')
AND NOT EXISTS(SELECT 1 FROM doktor_profilleri dp WHERE dp.doktor_id=d.id);

-- Hekim özgeçmişleri: eğitim, uzmanlık, önceki görev ve kliniğe katılım bilgileri.
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kardiyoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Kuzeykent Sağlık Üniversitesi', dp.mezuniyet_yili=2003, dp.uzmanlik_kurumu='Kent Araştırma ve Eğitim Merkezi', dp.uzmanlik_yili=2008, dp.onceki_gorevler='Vita Akademi Eğitim Hastanesi · Uzman hekim · 2012–2018', dp.vita_core_baslangic='2019-01-15', dp.aktif=1 WHERE d.ad_soyad='Aylin Demir';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kardiyoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Marmara Bilim Üniversitesi', dp.mezuniyet_yili=2004, dp.uzmanlik_kurumu='Mavişehir Tıp Eğitim Enstitüsü', dp.uzmanlik_yili=2009, dp.onceki_gorevler='Kent Araştırma ve Eğitim Merkezi · Klinik araştırma görevlisi · 2013–2019', dp.vita_core_baslangic='2020-01-15', dp.aktif=1 WHERE d.ad_soyad='Mert Yalçın';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kardiyoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Yeni Ufuklar Üniversitesi', dp.mezuniyet_yili=2005, dp.uzmanlik_kurumu='Anadolu Klinik Bilimler Merkezi', dp.uzmanlik_yili=2010, dp.onceki_gorevler='Mavişehir Tıp Eğitim Enstitüsü · Poliklinik sorumlusu · 2014–2020', dp.vita_core_baslangic='2021-01-15', dp.aktif=1 WHERE d.ad_soyad='Selin Aras';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Dahiliye alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Anadolu Yaşam Üniversitesi', dp.mezuniyet_yili=2006, dp.uzmanlik_kurumu='Vita Akademi Eğitim Hastanesi', dp.uzmanlik_yili=2011, dp.onceki_gorevler='Anadolu Klinik Bilimler Merkezi · Uzman hekim · 2015–2018', dp.vita_core_baslangic='2022-01-15', dp.aktif=1 WHERE d.ad_soyad='Ece Karaca';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Dahiliye alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='İstanbul Bilim ve Sağlık Üniversitesi', dp.mezuniyet_yili=2007, dp.uzmanlik_kurumu='Kent Araştırma ve Eğitim Merkezi', dp.uzmanlik_yili=2012, dp.onceki_gorevler='Vita Akademi Eğitim Hastanesi · Uzman hekim · 2016–2019', dp.vita_core_baslangic='2023-01-15', dp.aktif=1 WHERE d.ad_soyad='Barış Aydın';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Dahiliye alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Kuzeykent Sağlık Üniversitesi', dp.mezuniyet_yili=2008, dp.uzmanlik_kurumu='Mavişehir Tıp Eğitim Enstitüsü', dp.uzmanlik_yili=2013, dp.onceki_gorevler='Kent Araştırma ve Eğitim Merkezi · Klinik araştırma görevlisi · 2017–2020', dp.vita_core_baslangic='2024-01-15', dp.aktif=1 WHERE d.ad_soyad='Derya Şahin';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Dermatoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Marmara Bilim Üniversitesi', dp.mezuniyet_yili=2009, dp.uzmanlik_kurumu='Anadolu Klinik Bilimler Merkezi', dp.uzmanlik_yili=2014, dp.onceki_gorevler='Mavişehir Tıp Eğitim Enstitüsü · Poliklinik sorumlusu · 2012–2018', dp.vita_core_baslangic='2025-01-15', dp.aktif=1 WHERE d.ad_soyad='Cemre Aksoy';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Dermatoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Yeni Ufuklar Üniversitesi', dp.mezuniyet_yili=2010, dp.uzmanlik_kurumu='Vita Akademi Eğitim Hastanesi', dp.uzmanlik_yili=2015, dp.onceki_gorevler='Anadolu Klinik Bilimler Merkezi · Uzman hekim · 2013–2019', dp.vita_core_baslangic='2019-01-15', dp.aktif=1 WHERE d.ad_soyad='Emre Kılıç';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Dermatoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Anadolu Yaşam Üniversitesi', dp.mezuniyet_yili=2011, dp.uzmanlik_kurumu='Kent Araştırma ve Eğitim Merkezi', dp.uzmanlik_yili=2008, dp.onceki_gorevler='Vita Akademi Eğitim Hastanesi · Uzman hekim · 2014–2020', dp.vita_core_baslangic='2020-01-15', dp.aktif=1 WHERE d.ad_soyad='Aslı Erdem';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Nöroloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='İstanbul Bilim ve Sağlık Üniversitesi', dp.mezuniyet_yili=2003, dp.uzmanlik_kurumu='Mavişehir Tıp Eğitim Enstitüsü', dp.uzmanlik_yili=2009, dp.onceki_gorevler='Kent Araştırma ve Eğitim Merkezi · Klinik araştırma görevlisi · 2015–2018', dp.vita_core_baslangic='2021-01-15', dp.aktif=1 WHERE d.ad_soyad='Deniz Öztürk';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Nöroloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Kuzeykent Sağlık Üniversitesi', dp.mezuniyet_yili=2004, dp.uzmanlik_kurumu='Anadolu Klinik Bilimler Merkezi', dp.uzmanlik_yili=2010, dp.onceki_gorevler='Mavişehir Tıp Eğitim Enstitüsü · Poliklinik sorumlusu · 2016–2019', dp.vita_core_baslangic='2022-01-15', dp.aktif=1 WHERE d.ad_soyad='Kerem Yıldız';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Nöroloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Marmara Bilim Üniversitesi', dp.mezuniyet_yili=2005, dp.uzmanlik_kurumu='Vita Akademi Eğitim Hastanesi', dp.uzmanlik_yili=2011, dp.onceki_gorevler='Anadolu Klinik Bilimler Merkezi · Uzman hekim · 2017–2020', dp.vita_core_baslangic='2023-01-15', dp.aktif=1 WHERE d.ad_soyad='İpek Güneş';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Ortopedi ve Travmatoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Yeni Ufuklar Üniversitesi', dp.mezuniyet_yili=2006, dp.uzmanlik_kurumu='Kent Araştırma ve Eğitim Merkezi', dp.uzmanlik_yili=2012, dp.onceki_gorevler='Vita Akademi Eğitim Hastanesi · Uzman hekim · 2012–2018', dp.vita_core_baslangic='2024-01-15', dp.aktif=1 WHERE d.ad_soyad='Onur Çetin';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Ortopedi ve Travmatoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Anadolu Yaşam Üniversitesi', dp.mezuniyet_yili=2007, dp.uzmanlik_kurumu='Mavişehir Tıp Eğitim Enstitüsü', dp.uzmanlik_yili=2013, dp.onceki_gorevler='Kent Araştırma ve Eğitim Merkezi · Klinik araştırma görevlisi · 2013–2019', dp.vita_core_baslangic='2025-01-15', dp.aktif=1 WHERE d.ad_soyad='Seda Koç';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Ortopedi ve Travmatoloji alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='İstanbul Bilim ve Sağlık Üniversitesi', dp.mezuniyet_yili=2008, dp.uzmanlik_kurumu='Anadolu Klinik Bilimler Merkezi', dp.uzmanlik_yili=2014, dp.onceki_gorevler='Mavişehir Tıp Eğitim Enstitüsü · Poliklinik sorumlusu · 2014–2020', dp.vita_core_baslangic='2019-01-15', dp.aktif=1 WHERE d.ad_soyad='Can Eren';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Göz Hastalıkları alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Kuzeykent Sağlık Üniversitesi', dp.mezuniyet_yili=2009, dp.uzmanlik_kurumu='Vita Akademi Eğitim Hastanesi', dp.uzmanlik_yili=2015, dp.onceki_gorevler='Anadolu Klinik Bilimler Merkezi · Uzman hekim · 2015–2018', dp.vita_core_baslangic='2020-01-15', dp.aktif=1 WHERE d.ad_soyad='Bahar Yılmaz';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Göz Hastalıkları alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Marmara Bilim Üniversitesi', dp.mezuniyet_yili=2010, dp.uzmanlik_kurumu='Kent Araştırma ve Eğitim Merkezi', dp.uzmanlik_yili=2008, dp.onceki_gorevler='Vita Akademi Eğitim Hastanesi · Uzman hekim · 2016–2019', dp.vita_core_baslangic='2021-01-15', dp.aktif=1 WHERE d.ad_soyad='Tolga Şen';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Göz Hastalıkları alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Yeni Ufuklar Üniversitesi', dp.mezuniyet_yili=2011, dp.uzmanlik_kurumu='Mavişehir Tıp Eğitim Enstitüsü', dp.uzmanlik_yili=2009, dp.onceki_gorevler='Kent Araştırma ve Eğitim Merkezi · Klinik araştırma görevlisi · 2017–2020', dp.vita_core_baslangic='2022-01-15', dp.aktif=1 WHERE d.ad_soyad='Elif Kurt';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kulak Burun Boğaz alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Anadolu Yaşam Üniversitesi', dp.mezuniyet_yili=2003, dp.uzmanlik_kurumu='Anadolu Klinik Bilimler Merkezi', dp.uzmanlik_yili=2010, dp.onceki_gorevler='Mavişehir Tıp Eğitim Enstitüsü · Poliklinik sorumlusu · 2012–2018', dp.vita_core_baslangic='2023-01-15', dp.aktif=1 WHERE d.ad_soyad='Ozan Polat';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kulak Burun Boğaz alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='İstanbul Bilim ve Sağlık Üniversitesi', dp.mezuniyet_yili=2004, dp.uzmanlik_kurumu='Vita Akademi Eğitim Hastanesi', dp.uzmanlik_yili=2011, dp.onceki_gorevler='Anadolu Klinik Bilimler Merkezi · Uzman hekim · 2013–2019', dp.vita_core_baslangic='2024-01-15', dp.aktif=1 WHERE d.ad_soyad='Cansu Tekin';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kulak Burun Boğaz alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Kuzeykent Sağlık Üniversitesi', dp.mezuniyet_yili=2005, dp.uzmanlik_kurumu='Kent Araştırma ve Eğitim Merkezi', dp.uzmanlik_yili=2012, dp.onceki_gorevler='Vita Akademi Eğitim Hastanesi · Uzman hekim · 2014–2020', dp.vita_core_baslangic='2025-01-15', dp.aktif=1 WHERE d.ad_soyad='Arda Keskin';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kadın Hastalıkları ve Doğum alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Marmara Bilim Üniversitesi', dp.mezuniyet_yili=2006, dp.uzmanlik_kurumu='Mavişehir Tıp Eğitim Enstitüsü', dp.uzmanlik_yili=2013, dp.onceki_gorevler='Kent Araştırma ve Eğitim Merkezi · Klinik araştırma görevlisi · 2015–2018', dp.vita_core_baslangic='2019-01-15', dp.aktif=1 WHERE d.ad_soyad='Mina Acar';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kadın Hastalıkları ve Doğum alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Yeni Ufuklar Üniversitesi', dp.mezuniyet_yili=2007, dp.uzmanlik_kurumu='Anadolu Klinik Bilimler Merkezi', dp.uzmanlik_yili=2014, dp.onceki_gorevler='Mavişehir Tıp Eğitim Enstitüsü · Poliklinik sorumlusu · 2016–2019', dp.vita_core_baslangic='2020-01-15', dp.aktif=1 WHERE d.ad_soyad='Kaan Bulut';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Kadın Hastalıkları ve Doğum alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Anadolu Yaşam Üniversitesi', dp.mezuniyet_yili=2008, dp.uzmanlik_kurumu='Vita Akademi Eğitim Hastanesi', dp.uzmanlik_yili=2015, dp.onceki_gorevler='Anadolu Klinik Bilimler Merkezi · Uzman hekim · 2017–2020', dp.vita_core_baslangic='2021-01-15', dp.aktif=1 WHERE d.ad_soyad='Zeynep Sönmez';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Çocuk Sağlığı ve Hastalıkları alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='İstanbul Bilim ve Sağlık Üniversitesi', dp.mezuniyet_yili=2009, dp.uzmanlik_kurumu='Kent Araştırma ve Eğitim Merkezi', dp.uzmanlik_yili=2008, dp.onceki_gorevler='Vita Akademi Eğitim Hastanesi · Uzman hekim · 2012–2018', dp.vita_core_baslangic='2022-01-15', dp.aktif=1 WHERE d.ad_soyad='Pelin Uçar';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Çocuk Sağlığı ve Hastalıkları alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Kuzeykent Sağlık Üniversitesi', dp.mezuniyet_yili=2010, dp.uzmanlik_kurumu='Mavişehir Tıp Eğitim Enstitüsü', dp.uzmanlik_yili=2009, dp.onceki_gorevler='Kent Araştırma ve Eğitim Merkezi · Klinik araştırma görevlisi · 2013–2019', dp.vita_core_baslangic='2023-01-15', dp.aktif=1 WHERE d.ad_soyad='Bora Yavuz';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Çocuk Sağlığı ve Hastalıkları alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Marmara Bilim Üniversitesi', dp.mezuniyet_yili=2011, dp.uzmanlik_kurumu='Anadolu Klinik Bilimler Merkezi', dp.uzmanlik_yili=2010, dp.onceki_gorevler='Mavişehir Tıp Eğitim Enstitüsü · Poliklinik sorumlusu · 2014–2020', dp.vita_core_baslangic='2024-01-15', dp.aktif=1 WHERE d.ad_soyad='Nehir Akın';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Beslenme ve Diyetetik alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Yeni Ufuklar Üniversitesi', dp.mezuniyet_yili=2003, dp.uzmanlik_kurumu='Vita Akademi Eğitim Hastanesi', dp.uzmanlik_yili=2011, dp.onceki_gorevler='Anadolu Klinik Bilimler Merkezi · Uzman hekim · 2015–2018', dp.vita_core_baslangic='2025-01-15', dp.aktif=1 WHERE d.ad_soyad='Gizem Tan';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Beslenme ve Diyetetik alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='Anadolu Yaşam Üniversitesi', dp.mezuniyet_yili=2004, dp.uzmanlik_kurumu='Kent Araştırma ve Eğitim Merkezi', dp.uzmanlik_yili=2012, dp.onceki_gorevler='Vita Akademi Eğitim Hastanesi · Uzman hekim · 2016–2019', dp.vita_core_baslangic='2019-01-15', dp.aktif=1 WHERE d.ad_soyad='Eylül Önder';
UPDATE doktor_profilleri dp JOIN doktorlar d ON d.id=dp.doktor_id SET dp.biyografi='Beslenme ve Diyetetik alanında klinik değerlendirme, koruyucu sağlık ve düzenli hasta takibi süreçlerine odaklanır.', dp.universite='İstanbul Bilim ve Sağlık Üniversitesi', dp.mezuniyet_yili=2005, dp.uzmanlik_kurumu='Mavişehir Tıp Eğitim Enstitüsü', dp.uzmanlik_yili=2013, dp.onceki_gorevler='Kent Araştırma ve Eğitim Merkezi · Klinik araştırma görevlisi · 2017–2020', dp.vita_core_baslangic='2020-01-15', dp.aktif=1 WHERE d.ad_soyad='Eren Sarı';

-- Hafta içi varsayılan klinik çalışma saatleri (mevcut çizelgeyi çoğaltmaz).
INSERT INTO doktor_calisma_saatleri(doktor_id,haftanin_gunu,baslangic_saati,bitis_saati,slot_dakika,aktif)
SELECT d.id,g.gun,'09:00:00','17:00:00',30,1 FROM doktorlar d CROSS JOIN (SELECT 1 gun UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5) g
WHERE NOT EXISTS(SELECT 1 FROM doktor_calisma_saatleri s WHERE s.doktor_id=d.id AND s.haftanin_gunu=g.gun AND s.baslangic_saati='09:00:00' AND s.bitis_saati='17:00:00');

-- Güvenli örnek giriş hesapları. Parola: 123456 (PHP password_hash / bcrypt).
INSERT INTO kullanicilar(kullanici_adi,sifre_hash,ad_soyad,rol,aktif)
VALUES
('bashekim','$2y$10$DYSE6RM6HLRpHGBVrVmlxei54M/YZZe7IGolxucb6LrDwIt.5jGYy','Başhekim Yönetici','admin',1),
('danisma1','$2y$10$DYSE6RM6HLRpHGBVrVmlxei54M/YZZe7IGolxucb6LrDwIt.5jGYy','Danışma Personeli','danisma',1),
('dr.elif','$2y$10$DYSE6RM6HLRpHGBVrVmlxei54M/YZZe7IGolxucb6LrDwIt.5jGYy','Uzm. Dr. Elif Kaya','doktor',1),
('hasta1','$2y$10$DYSE6RM6HLRpHGBVrVmlxei54M/YZZe7IGolxucb6LrDwIt.5jGYy','Hasta Kullanıcısı','hasta',1)
ON DUPLICATE KEY UPDATE sifre_hash=VALUES(sifre_hash),ad_soyad=VALUES(ad_soyad),rol=VALUES(rol),aktif=1;

-- Mevcut örnek verileri silmeden ekle.
INSERT INTO hastalar(tc_no,ad,soyad,dogum_tarihi,cinsiyet,telefon,kan_grubu,alerji_durumu,acil_durum,kronik_not)
SELECT '10000000146','Ayşe','Yıldız','1998-04-12','K','05321112233','A Rh+','Yok','Standart','' WHERE NOT EXISTS(SELECT 1 FROM hastalar WHERE tc_no='10000000146');
INSERT INTO hastalar(tc_no,ad,soyad,dogum_tarihi,cinsiyet,telefon,kan_grubu,alerji_durumu,acil_durum,kronik_not)
SELECT '20000000238','Mehmet','Öztürk','1992-09-25','E','05334445566','0 Rh+','Penisilin','Standart','Hipertansiyon' WHERE NOT EXISTS(SELECT 1 FROM hastalar WHERE tc_no='20000000238');
INSERT INTO kullanicilar(kullanici_adi,sifre_hash,ad_soyad,rol,aktif,hasta_id)
SELECT 'hasta1','$2y$10$DYSE6RM6HLRpHGBVrVmlxei54M/YZZe7IGolxucb6LrDwIt.5jGYy','Hasta Kullanıcısı','hasta',1,h.id FROM hastalar h WHERE h.tc_no='10000000146'
ON DUPLICATE KEY UPDATE hasta_id=VALUES(hasta_id);

UPDATE muayeneler m JOIN randevular r ON r.id=m.randevu_id SET m.hasta_id=COALESCE(m.hasta_id,r.hasta_id),m.doktor_id=COALESCE(m.doktor_id,r.doktor_id) WHERE m.hasta_id IS NULL OR m.doktor_id IS NULL;

-- İlk açılışta ekranların boş kalmaması için örnek klinik akışı.
-- Kayıtlar benzersiz not işaretleriyle eklenir; SQL yeniden çalıştırıldığında çoğalmaz.
INSERT INTO randevular(hasta_id,doktor_id,randevu_tarihi,randevu_saati,durum,notlar)
SELECT h.id,d.id,DATE_SUB(CURDATE(),INTERVAL 10 DAY),'10:00:00','tamamlandi','VitaCore başlangıç kaydı · tamamlanan muayene'
FROM hastalar h JOIN doktorlar d ON d.ad_soyad='Elif Kurt'
WHERE h.tc_no='10000000146' AND NOT EXISTS(SELECT 1 FROM randevular r WHERE r.hasta_id=h.id AND r.doktor_id=d.id AND r.notlar='VitaCore başlangıç kaydı · tamamlanan muayene');

INSERT INTO randevular(hasta_id,doktor_id,randevu_tarihi,randevu_saati,durum,notlar)
SELECT h.id,d.id,DATE_ADD(CURDATE(),INTERVAL 1 DAY),'10:30:00','bekliyor','VitaCore başlangıç kaydı · kontrol randevusu'
FROM hastalar h JOIN doktorlar d ON d.ad_soyad='Elif Kurt'
WHERE h.tc_no='10000000146' AND NOT EXISTS(SELECT 1 FROM randevular r WHERE r.hasta_id=h.id AND r.doktor_id=d.id AND r.notlar='VitaCore başlangıç kaydı · kontrol randevusu');

INSERT INTO randevular(hasta_id,doktor_id,randevu_tarihi,randevu_saati,durum,notlar)
SELECT h.id,d.id,DATE_ADD(CURDATE(),INTERVAL 2 DAY),'11:00:00','bekliyor','VitaCore başlangıç kaydı · kardiyoloji kontrolü'
FROM hastalar h JOIN doktorlar d ON d.ad_soyad='Aylin Demir'
WHERE h.tc_no='20000000238' AND NOT EXISTS(SELECT 1 FROM randevular r WHERE r.hasta_id=h.id AND r.doktor_id=d.id AND r.notlar='VitaCore başlangıç kaydı · kardiyoloji kontrolü');

INSERT INTO randevular(hasta_id,doktor_id,randevu_tarihi,randevu_saati,durum,notlar)
SELECT h.id,d.id,DATE_ADD(CURDATE(),INTERVAL 5 DAY),'14:00:00','bekliyor','VitaCore başlangıç kaydı · KBB kontrolü'
FROM hastalar h JOIN doktorlar d ON d.ad_soyad='Cansu Tekin'
WHERE h.tc_no='10000000146' AND NOT EXISTS(SELECT 1 FROM randevular r WHERE r.hasta_id=h.id AND r.doktor_id=d.id AND r.notlar='VitaCore başlangıç kaydı · KBB kontrolü');

INSERT INTO muayeneler(randevu_id,hasta_id,doktor_id,sikayet,tani,recete,degerlendirme,takip_notu)
SELECT r.id,r.hasta_id,r.doktor_id,'Görme kontrolü ve dönemsel baş ağrısı şikâyeti.','Göz muayenesi tamamlandı; bulgular kontrol notuna işlendi.','Gerekli görülürse göz damlası planı hekim değerlendirmesinde.','Görme keskinliği ve göz dibi bulguları değerlendirildi.','Kontrol randevusunda yeniden değerlendirme.'
FROM randevular r WHERE r.notlar='VitaCore başlangıç kaydı · tamamlanan muayene'
AND NOT EXISTS(SELECT 1 FROM muayeneler m WHERE m.randevu_id=r.id);

INSERT INTO tahliller(hasta_id,doktor_id,tahlil_adi,sonuc_degeri,referans_araligi,birim,durum,notlar)
SELECT h.id,d.id,'Tam Kan Sayımı · Hemoglobin','13.6','12.0–16.0','g/dL','Normal','Rutin kontrol paneli.'
FROM hastalar h JOIN doktorlar d ON d.ad_soyad='Elif Kurt'
WHERE h.tc_no='10000000146' AND NOT EXISTS(SELECT 1 FROM tahliller t WHERE t.hasta_id=h.id AND t.tahlil_adi='Tam Kan Sayımı · Hemoglobin');

INSERT INTO tahliller(hasta_id,doktor_id,tahlil_adi,sonuc_degeri,referans_araligi,birim,durum,notlar)
SELECT h.id,d.id,'Vitamin D','24','20–50','ng/mL','Normal','Takip amaçlı ölçüm.'
FROM hastalar h JOIN doktorlar d ON d.ad_soyad='Aylin Demir'
WHERE h.tc_no='20000000238' AND NOT EXISTS(SELECT 1 FROM tahliller t WHERE t.hasta_id=h.id AND t.tahlil_adi='Vitamin D');

INSERT INTO hasta_saglik_kayitlari(hasta_id,tur,ad,aciklama,ilac_dozu,kullanim_sikligi,kullanim_yolu,aktif)
SELECT h.id,'alerji','Penisilin','Penisilin grubu ilaçlara karşı alerji bilgisi.','','','','1'
FROM hastalar h WHERE h.tc_no='20000000238' AND NOT EXISTS(SELECT 1 FROM hasta_saglik_kayitlari s WHERE s.hasta_id=h.id AND s.tur='alerji' AND s.ad='Penisilin');

INSERT INTO hasta_saglik_kayitlari(hasta_id,tur,ad,aciklama,ilac_dozu,kullanim_sikligi,kullanim_yolu,aktif)
SELECT h.id,'kronik_hastalik','Hipertansiyon','Düzenli takip gerektiren kronik durum.','','','','1'
FROM hastalar h WHERE h.tc_no='20000000238' AND NOT EXISTS(SELECT 1 FROM hasta_saglik_kayitlari s WHERE s.hasta_id=h.id AND s.tur='kronik_hastalik' AND s.ad='Hipertansiyon');

INSERT INTO hasta_saglik_kayitlari(hasta_id,tur,ad,aciklama,ilac_dozu,kullanim_sikligi,kullanim_yolu,aktif)
SELECT h.id,'ilac','D vitamini desteği','Hekim önerisiyle takip edilen destek kaydı.','1000 IU','Günde 1 kez','Ağızdan',1
FROM hastalar h WHERE h.tc_no='10000000146' AND NOT EXISTS(SELECT 1 FROM hasta_saglik_kayitlari s WHERE s.hasta_id=h.id AND s.tur='ilac' AND s.ad='D vitamini desteği');


-- Doktor ornek hesabi profil kaydina baglanir.
UPDATE kullanicilar u JOIN doktorlar d ON d.ad_soyad='Elif Kurt' SET u.ad_soyad=CONCAT(d.unvan,' ',d.ad_soyad),u.doktor_id=d.id WHERE u.kullanici_adi='dr.elif';

-- 5.5: Denetim günlüğü. Eski kayıtları silmez; yalnızca yeni tabloyu ekler.
CREATE TABLE IF NOT EXISTS vitacore_audit_log (
 id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
 actor_user_id INT UNSIGNED NULL,
 action_name VARCHAR(80) NOT NULL,
 entity_name VARCHAR(80) NOT NULL,
 entity_id BIGINT NULL,
 detail_text VARCHAR(1000) NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 KEY idx_vc_audit_created (created_at),
 KEY idx_vc_audit_actor (actor_user_id),
 KEY idx_vc_audit_entity (entity_name,entity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- Tahlilin hangi randevu/muayene kapsamında istendiğini tutmak için isteğe bağlı ilişki.
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE tahliller ADD COLUMN randevu_id INT UNSIGNED NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='tahliller' AND COLUMN_NAME='randevu_id'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE tahliller ADD COLUMN istem_tarihi TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='tahliller' AND COLUMN_NAME='istem_tarihi'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
SET @q = (SELECT IF(COUNT(*)=0,'ALTER TABLE tahliller ADD COLUMN sonuc_onaylayan_user_id INT UNSIGNED NULL','SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='tahliller' AND COLUMN_NAME='sonuc_onaylayan_user_id'); PREPARE vc FROM @q; EXECUTE vc; DEALLOCATE PREPARE vc;
