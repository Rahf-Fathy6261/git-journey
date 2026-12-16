package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// ===============================
// LOGO MARK - the app logo: a gradient rounded square with a "?"
// and a small spark, next to the name "Smart Quiz".
// ===============================
public class LogoMark extends JComponent {

    private final int size;
    private final boolean onDark;   // white version for the gradient side panel

    public LogoMark(int size, boolean onDark) {
        this.size = size;
        this.onDark = onDark;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        RoundRectangle2D box = new RoundRectangle2D.Float(0, 0, size, size, size * 0.6f, size * 0.6f);
        if (onDark) {
            g2.setColor(new Color(255, 255, 255, 50));
            g2.fill(box);
            g2.setColor(new Color(255, 255, 255, 110));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, size - 1, size - 1, size * 0.6f, size * 0.6f));
        } else {
            g2.setPaint(Theme.brand(0, 0, size, size));
            g2.fill(box);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.H1.deriveFont(size * 0.62f));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("?", (size - fm.stringWidth("?")) / 2f - size * 0.04f,
                (size + fm.getAscent() - fm.getDescent()) / 2f + size * 0.02f);
        Icons.get(Icons.SPARKLE, Math.round(size * 0.34f), Color.WHITE)
                .paintIcon(this, g2, Math.round(size * 0.6f), Math.round(size * 0.1f));
        g2.dispose();
    }

    // Logo + "Smart Quiz" + small subtitle, side by side
    public static JPanel withName(int size, boolean onDark, String subtitle) {
        JPanel row = Theme.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.add(new LogoMark(size, onDark));
        row.add(Box.createHorizontalStrut(12));
        JPanel names = Theme.column();
        names.add(Theme.label("Smart Quiz", Theme.H3.deriveFont(18f), onDark ? Color.WHITE : Theme.INK));
        names.add(Theme.label(subtitle, Theme.SMALL, onDark ? new Color(255, 255, 255, 200) : Theme.MUTED));
        row.add(names);
        return row;
    }
}
