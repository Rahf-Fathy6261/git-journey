package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// ===============================
// PILL - a small rounded label, e.g. "WRONG", "3 questions", "student".
// It has a soft background colour, a text colour and an optional icon.
// ===============================
public class Pill extends JLabel {

    private Color bg;

    public Pill(String text, Color bg, Color fg, int iconKind) {
        super(text);
        this.bg = bg;
        setFont(Theme.CAPTION);
        setForeground(fg);
        if (iconKind >= 0) {
            setIcon(Icons.get(iconKind, 14, fg));
            setIconTextGap(6);
        }
        setBorder(BorderFactory.createEmptyBorder(5, 11, 5, 12));
        setOpaque(false);
    }

    public void setColors(Color bg, Color fg) {
        this.bg = bg;
        setForeground(fg);
        repaint();
    }

    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
        g2.dispose();
        Graphics2D t = Theme.smooth(g);
        super.paintComponent(t);
        t.dispose();
    }
}
