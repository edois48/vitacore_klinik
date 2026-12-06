package vitacore.model;

import java.util.*;

/** VitaCore'un 30 hekimlik temel kataloğu; resim dosyaları isim üzerinden sabit eşleşir. */
public final class DoktorKatalogu {
    public record DoktorSeed(String ad, String unvan, String poliklinik, int fotoNo) {}
    private DoktorKatalogu() {}
    private static final List<DoktorSeed> DOKTORLAR = List.of(
      new DoktorSeed("Aylin Demir","Prof. Dr.","Kardiyoloji",1),new DoktorSeed("Mert Yalçın","Doç. Dr.","Kardiyoloji",2),new DoktorSeed("Selin Aras","Uzm. Dr.","Kardiyoloji",3),
      new DoktorSeed("Ece Karaca","Prof. Dr.","Dahiliye",4),new DoktorSeed("Barış Aydın","Doç. Dr.","Dahiliye",5),new DoktorSeed("Derya Şahin","Uzm. Dr.","Dahiliye",6),
      new DoktorSeed("Cemre Aksoy","Prof. Dr.","Dermatoloji",7),new DoktorSeed("Emre Kılıç","Doç. Dr.","Dermatoloji",8),new DoktorSeed("Aslı Erdem","Uzm. Dr.","Dermatoloji",9),
      new DoktorSeed("Deniz Öztürk","Prof. Dr.","Nöroloji",10),new DoktorSeed("Kerem Yıldız","Doç. Dr.","Nöroloji",11),new DoktorSeed("İpek Güneş","Uzm. Dr.","Nöroloji",12),
      new DoktorSeed("Onur Çetin","Prof. Dr.","Ortopedi ve Travmatoloji",13),new DoktorSeed("Seda Koç","Doç. Dr.","Ortopedi ve Travmatoloji",14),new DoktorSeed("Can Eren","Uzm. Dr.","Ortopedi ve Travmatoloji",15),
      new DoktorSeed("Bahar Yılmaz","Prof. Dr.","Göz Hastalıkları",16),new DoktorSeed("Tolga Şen","Doç. Dr.","Göz Hastalıkları",17),new DoktorSeed("Elif Kurt","Uzm. Dr.","Göz Hastalıkları",18),
      new DoktorSeed("Ozan Polat","Prof. Dr.","Kulak Burun Boğaz",19),new DoktorSeed("Cansu Tekin","Doç. Dr.","Kulak Burun Boğaz",20),new DoktorSeed("Arda Keskin","Uzm. Dr.","Kulak Burun Boğaz",21),
      new DoktorSeed("Mina Acar","Prof. Dr.","Kadın Hastalıkları ve Doğum",22),new DoktorSeed("Kaan Bulut","Doç. Dr.","Kadın Hastalıkları ve Doğum",23),new DoktorSeed("Zeynep Sönmez","Uzm. Dr.","Kadın Hastalıkları ve Doğum",24),
      new DoktorSeed("Pelin Uçar","Prof. Dr.","Çocuk Sağlığı ve Hastalıkları",25),new DoktorSeed("Bora Yavuz","Doç. Dr.","Çocuk Sağlığı ve Hastalıkları",26),new DoktorSeed("Nehir Akın","Uzm. Dr.","Çocuk Sağlığı ve Hastalıkları",27),
      new DoktorSeed("Gizem Tan","Uzm. Dyt.","Beslenme ve Diyetetik",28),new DoktorSeed("Eylül Önder","Uzm. Dyt.","Beslenme ve Diyetetik",29),new DoktorSeed("Eren Sarı","Dyt.","Beslenme ve Diyetetik",30)
    );
    public static List<DoktorSeed> all(){return DOKTORLAR;}
    public static Optional<DoktorSeed> byName(String name){return DOKTORLAR.stream().filter(d->d.ad().equalsIgnoreCase(name)).findFirst();}
}
