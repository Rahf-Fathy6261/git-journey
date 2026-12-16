package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// ===============================
// PROGRESS TRACK - a rounded progress bar with the brand gradient.
// When the value changes, the bar slides smoothly to the new length.
// ===============================
public class ProgressTrack extends JComponent {

    private float shown = 0f;    // what is drawn now (0..1)
    private float value = 0f;    // where it is going (0..1)
    private final Timer anim;

    public ProgressTrack() {
        setPreferredSize(new Dimension(200, 10));
        anim = new Timer(15, e -> {
            shown += (value - shown) * 0.18f;
            if (Math.abs(value - shown) < 0.002f) {
                shown = value;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
    }

    public void setValue(float fraction) {
        value = Math.max(0f, Math.min(1f, fraction));
        anim.start();
    }

    public float getValue() { return value; }

    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        g2.setColor(new Color(0xE3E6F6));
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        int fillW = Math.round(w * shown);
        if (fillW > 0) {
            g2.setPaint(Theme.brand(0, 0, w, 0));
            g2.fill(new RoundRectangle2D.Float(0, 0, Math.max(fillW, h), h, h, h));
        }
        g2.dispose();
    }
}
