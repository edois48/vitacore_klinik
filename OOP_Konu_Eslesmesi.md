# NTP PDF ve ntp.zip örneklerinin VitaCore'daki karşılıkları

Bu not, yüklenen **Nesne Tabanlı Programlama Sınav Hazırlık** PDF'si ve `ntp.zip` içindeki örnek tasarım sınıflarının masaüstü projede nerede kullanıldığını gösterir.

| Kaynak örneği / konu | VitaCore karşılığı |
|---|---|
| `Tema.java` | `vitacore.ui.components.Tema` – açık/koyu tema renkleri |
| `ModernButon.java` | `ModernButon` – yuvarlak köşeli, hover efektli Swing butonu |
| `YuvarlakPanel.java` | `YuvarlakPanel` ve `KartPanelTasarimi` – dashboard/panel kartları |
| `ArkaPlanTasarimi.java` | `ArkaPlanTasarimi` – giriş ve dashboard hero arka planı |
| `MetinKutusuTasarimi.java` | `MetinKutusuTasarimi` – giriş/arama/form metin alanları |
| `TabloTasarimi.java` | `TabloTasarimi` – hasta, randevu, laboratuvar tabloları |
| Dizi ve for-each | `HealthCalculations.departmentSuggestion()` içindeki kural dizileri ve döngüler |
| Metot aşırı yükleme | `HealthCalculations.waterLitres(weight)` ve `waterLitres(weight, activityFactor)` |
| `JTextField`, `JComboBox`, `JLabel` | Hasta, randevu, laboratuvar ve klinik formları |
| `JRadioButton` + `ButtonGroup` | Giriş rolü ve sağlıklı yaşam profilindeki tekli seçimler |
| `JCheckBox` | Şifreyi gösterme ve sağlık/tercih seçenekleri |
| `JPasswordField`, `JOptionPane` | Giriş, kayıt, uyarı ve işlem onayları |
| `JList` + `DefaultListModel` | Ana panelde son etkinlik listesi |
| `JSlider` + `JProgressBar` | Klinik yönetimindeki yoğunluk simülatörü |
| `JTable` + `DefaultTableModel` | Hasta, doktor, randevu ve tahlil kayıtları |

## Mimari not

Web sayfası Swing'e gömülmedi. Klinik ekranları yerel `JFrame`, `JPanel`, `JTable`, `JComboBox` ve diğer Swing bileşenleriyle yeniden kuruldu. İş verisi MySQL'e JDBC üzerinden gider; PHP/Apache API çağrısı yapılmaz.


## Gerçek Swing ekranları

Gerçek Java Swing pencerelerinden üretilen önizlemeler `onizlemeler/` klasöründedir. Doktor profilinde fotoğraf, üniversite, mezuniyet yılı, uzmanlık kurumu/yılı, önceki görev, kliniğe katılım tarihi ve çalışma saatleri yer alır.
