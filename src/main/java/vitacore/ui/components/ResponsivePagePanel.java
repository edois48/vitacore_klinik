package vitacore.ui.components;

import javax.swing.*;
import java.awt.*;

/** Scroll alaninin genisligini izleyen, dar ekranlarda yatay tasma olusturmayan sayfa paneli. */
public class ResponsivePagePanel extends JPanel implements Scrollable {
    public ResponsivePagePanel() { super(); }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 18; }
    @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? Math.max(60, visibleRect.height - 24) : Math.max(60, visibleRect.width - 24);
    }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
