package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// ===============================
// CARD - a white box with rounded corners and a soft shadow.
// Options: a gradient fill, a thin border, or a coloured bar on the left.
// ===============================
public class Card extends JPanel {

    private static final int SHADOW = 10;      // how far the shadow spreads

    private int radius = Theme.RADIUS;
    private Color fill = Theme.CARD;
    private Color gradientStart, gradientEnd;   // optional gradient
    private Color stroke = new Color(0xE6E8F5); // thin border
    private Color accent;                       // optional bar on the left
    private boolean shadow = true;
    private boolean fitHeight = false;          // in a list: only as tall as needed

    public Card(LayoutManager layout, int padding) {
        super(layout);
        setOpaque(false);
        setPadding(padding);
    }

    // A card that stacks its children from top to bottom
    public static Card column(int padding) {
        Card c = new Card(null, padding);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        return c;
    }

    public void setPadding(int padding) {
        int left = padding + (accent != null ? 6 : 0);
        setBorder(BorderFactory.createEmptyBorder(
                SHADOW / 2 + padding, SHADOW / 2 + left, SHADOW + padding, SHADOW / 2 + padding));
    }

    public Card radius(int r)                 { radius = r; repaint(); return this; }
    public Card fill(Color c)                 { fill = c; gradientStart = null; repaint(); return this; }
    public Card gradient(Color a, Color b)    { gradientStart = a; gradientEnd = b; repaint(); return this; }
    public Card stroke(Color c)               { stroke = c; repaint(); return this; }
    public Card shadow(boolean on)            { shadow = on; repaint(); return this; }
    public Card fitHeight()                   { fitHeight = true; return this; }
    public Card accent(Color c, int padding)  { accent = c; setPadding(padding); repaint(); return this; }

    // In a vertical list, a "fitHeight" card is never stretched taller than its content
    public Dimension getMaximumSize() {
        if (fitHeight) {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
        return super.getMaximumSize();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int x = SHADOW / 2, y = SHADOW / 2;
        int w = getWidth() - SHADOW, h = getHeight() - SHADOW - SHADOW / 2;

        // 1. Soft shadow: many see-through rounded boxes, bigger = lighter
        if (shadow) {
            for (int i = SHADOW; i >= 1; i--) {
                float t = i / (float) SHADOW;
                int a = Math.round(10 * (1 - t) * (1 - t)) + 1;
                g2.setColor(new Color(40, 36, 110, a));
                g2.fill(new RoundRectangle2D.Float(x - i / 2f, y - i / 2f + 3,
                        w + i, h + i, radius * 2 + i, radius * 2 + i));
            }
        }

        // 2. The card itself
        RoundRectangle2D shape = new RoundRectangle2D.Float(x, y, w, h, radius * 2, radius * 2);
        if (gradientStart != null) {
            g2.setPaint(new GradientPaint(x, y, gradientStart, x + w, y + h, gradientEnd));
        } else {
            g2.setColor(fill);
        }
        g2.fill(shape);

        // 3. Coloured bar on the left (e.g. red for a wrong answer)
        if (accent != null) {
            Shape old = g2.getClip();
            g2.clip(shape);
            g2.setColor(accent);
            g2.fillRect(x, y, 6, h);
            g2.setClip(old);
        }

        // 4. Thin border
        if (stroke != null) {
            g2.setColor(stroke);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, radius * 2, radius * 2));
        }
        g2.dispose();
    }
}
