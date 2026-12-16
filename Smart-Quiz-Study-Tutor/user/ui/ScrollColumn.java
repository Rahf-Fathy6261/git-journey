package user.ui;

import javax.swing.*;
import java.awt.*;

// ===============================
// SCROLL COLUMN - a vertical list that goes inside a JScrollPane.
// It always matches the width of the window (so text wraps instead of
// sliding off to the right) and only scrolls up and down.
// ===============================
public class ScrollColumn extends JPanel implements Scrollable {

    public ScrollColumn() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }

    public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    public int getScrollableUnitIncrement(Rectangle r, int o, int d)  { return 18; }
    public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
    public boolean getScrollableTracksViewportWidth()  { return true; }
    public boolean getScrollableTracksViewportHeight() { return false; }

    // Puts this column in a scroll pane with thin scrollbars
    public JScrollPane inScrollPane() {
        JScrollPane sp = new JScrollPane(this,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.styleScroll(sp);
        return sp;
    }
}
