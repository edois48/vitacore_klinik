package vitacore.ui.components;
import javax.swing.*; import javax.swing.border.*; import java.awt.*;
/** NTP örneğindeki metin kutusu tasarımını tema paletine taşır. */
public class MetinKutusuTasarimi extends JTextField {
    public MetinKutusuTasarimi(int columns){super(columns);setFont(Tema.normal());setForeground(Tema.metin());setBackground(Tema.yuzey2());setCaretColor(Tema.turkuaz());setBorder(new CompoundBorder(new LineBorder(Tema.kenarlik(),1,true),new EmptyBorder(9,11,9,11)));}
}
