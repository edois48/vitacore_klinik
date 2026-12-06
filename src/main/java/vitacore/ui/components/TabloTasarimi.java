package vitacore.ui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.Locale;

/** Tema uyumlu, zebra satirli ve durum rozetli tablo bileseni. */
public class TabloTasarimi extends JTable {
    public TabloTasarimi(DefaultTableModel model) {
        super(model);
        setFont(Tema.normal());
        setForeground(Tema.metin());
        setBackground(Tema.yuzey());
        setSelectionBackground(Tema.turkuazSoluk());
        setSelectionForeground(Tema.metin());
        setRowHeight(42);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setIntercellSpacing(new Dimension(0, 1));
        setGridColor(Tema.kenarlik());
        setFillsViewportHeight(true);
        setAutoCreateRowSorter(true);
        setRowMargin(1);
        JTableHeader header = getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setForeground(Tema.metin());
        header.setBackground(Tema.yuzey2());
        header.setPreferredSize(new Dimension(100, 46));
        header.setOpaque(true);
        header.setReorderingAllowed(false);
        setDefaultRenderer(Object.class, new ThemedCellRenderer());
    }

    private static final class ThemedCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                        boolean focused, int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            cell.setFont(Tema.normal());
            cell.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            cell.setOpaque(true);
            if (selected) {
                cell.setBackground(Tema.turkuazSoluk());
                cell.setForeground(Tema.metin());
            } else {
                cell.setBackground(row % 2 == 0 ? Tema.yuzey() : Tema.yuzey2());
                cell.setForeground(Tema.metin());
            }

            int modelColumn = table.convertColumnIndexToModel(column);
            String columnName = table.getModel().getColumnName(modelColumn).toLowerCase(Locale.ROOT);
            String text = value == null ? "" : String.valueOf(value).trim();
            if (!selected && (columnName.contains("durum") || columnName.contains("öncelik") || columnName.contains("oncelik"))) {
                Color accent = statusColor(text);
                if (accent != null) {
                    cell.setBackground(Tema.accentSurface(accent));
                    cell.setForeground(accent);
                    cell.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    cell.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createEmptyBorder(7, 8, 7, 8),
                            BorderFactory.createLineBorder(Tema.kenarlik(), 1, true)));
                }
            }
            return cell;
        }

        private Color statusColor(String value) {
            String state = value.toLowerCase(Locale.ROOT);
            if (state.contains("bekliyor") || state.contains("öncelikli") || state.contains("oncelikli")) return Tema.amber();
            if (state.contains("muayene") || state.contains("kontrol") || state.contains("takip")) return Tema.mavi();
            if (state.contains("tamam") || state.contains("aktif") || state.contains("normal")) return Tema.yesil();
            if (state.contains("iptal") || state.contains("acil") || state.contains("yüksek") || state.contains("yuksek")) return Tema.danger();
            if (state.contains("düşük") || state.contains("dusuk")) return Tema.mor();
            return null;
        }
    }
}
