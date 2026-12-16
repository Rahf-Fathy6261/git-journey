package user.ui;

import javax.swing.*;
import java.awt.*;

// ===============================
// GRADIENT BACKGROUND - the page behind every screen:
// a soft lavender -> mint gradient, two blurred colour glows (indigo and cyan)
// and a very light dot pattern, so the page never looks flat or empty.
// ===============================
public class GradientBackground extends JPanel {

    public GradientBackground(LayoutManager layout) {
        super(layout);
        setOpaque(true);
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();

        // 1. base gradient (top-left to bottom-right)
        g2.setPaint(new GradientPaint(0, 0, Theme.BG_TOP, w, h, Theme.BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        // 2. soft glows in two corners
        glow(g2, w * 0.05f, h * 0.0f, Math.max(w, h) * 0.55f, Theme.alpha(Theme.INDIGO, 34));
        glow(g2, w * 0.98f, h * 1.0f, Math.max(w, h) * 0.55f, Theme.alpha(Theme.CYAN, 38));

        // 3. faint dot grid
        g2.setColor(Theme.alpha(Theme.INDIGO, 14));
        for (int y = 14; y < h; y += 26) {
            for (int x = 14; x < w; x += 26) {
                g2.fillOval(x, y, 2, 2);
            }
        }
        g2.dispose();
    }

    private void glow(Graphics2D g2, float cx, float cy, float r, Color c) {
        RadialGradientPaint p = new RadialGradientPaint(cx, cy, r,
                new float[] {0f, 1f}, new Color[] {c, Theme.alpha(c, 0)});
        g2.setPaint(p);
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
