package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;

// ===============================
// SCORE RING - a circle that fills up to the student's percentage,
// with the number counting up in the middle (e.g. 0% ... 67%).
// Drawn in white, because it sits on the gradient results card.
// ===============================
public class ScoreRing extends JComponent {

    private final int percent;     // the real score, e.g. 67
    private float shown = 0f;      // the animated value
    private final Timer anim;

    public ScoreRing(int percent) {
        this.percent = percent;
        setPreferredSize(new Dimension(150, 150));
        setMinimumSize(new Dimension(150, 150));
        setMaximumSize(new Dimension(150, 150));
        anim = new Timer(16, e -> {
            shown += (percent - shown) * 0.08f + 0.2f;
            if (shown >= percent) {
                shown = percent;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        anim.setInitialDelay(250);
        anim.start();
    }

    public int getPercent() { return percent; }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int size = Math.min(getWidth(), getHeight()) - 14;
        float x = (getWidth() - size) / 2f, y = (getHeight() - size) / 2f;
        float stroke = 12f;

        // background ring
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(255, 255, 255, 60));
        g2.draw(new Arc2D.Float(x, y, size, size, 0, 360, Arc2D.OPEN));

        // score arc (starts at the top, goes clockwise)
        if (shown > 0.5f) {
            g2.setColor(Color.WHITE);
            g2.draw(new Arc2D.Float(x, y, size, size, 90, -360f * shown / 100f, Arc2D.OPEN));
        }

        // number in the middle
        String text = Math.round(shown) + "%";
        g2.setFont(Theme.DISPLAY);
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int ty = Math.round(y + size / 2f + (fm.getAscent() - fm.getDescent()) / 2f) - 6;
        g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2f, ty);
        g2.setFont(Theme.CAPTION);
        fm = g2.getFontMetrics();
        g2.setColor(new Color(255, 255, 255, 210));
        String sub = "SCORE";
        g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2f, ty + 20);
        g2.dispose();
    }
}
