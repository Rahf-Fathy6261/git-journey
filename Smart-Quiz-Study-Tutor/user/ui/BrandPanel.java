package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

// ===============================
// BRAND PANEL - the colourful left side of the login screen:
// logo, a short welcome text, a small drawing of quiz cards,
// and the three main features of the app.
// ===============================
public class BrandPanel extends JPanel {

    public BrandPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(34, 38, 30, 38));

        Theme.stack(this, LogoMark.withName(42, true, "Study Tutor"), 0);
        add(Box.createVerticalGlue());

        WrapText headline = new WrapText("Learn smarter,\none question at a time.", Theme.H1.deriveFont(29f), Color.WHITE);
        Theme.stack(this, headline, 10);
        WrapText sub = new WrapText("Practice quizzes, get your score instantly and let the AI tutor "
                + "explain every mistake.", Theme.BODY, new Color(255, 255, 255, 215));
        Theme.stack(this, sub, 8);

        QuizIllustration art = new QuizIllustration();
        Theme.stack(this, art, 8);
        add(Box.createVerticalGlue());

        Theme.stack(this, feature(Icons.TARGET, "Instant scoring", "See your result the moment you finish"), 12);
        Theme.stack(this, feature(Icons.SPARKLE, "AI explanations", "Understand why an answer is right"), 12);
        Theme.stack(this, feature(Icons.STAR, "Progress saved", "Questions and scores are kept for next time"), 0);
    }

    // One feature row: round icon + title + description
    private JPanel feature(int iconKind, String title, String desc) {
        JPanel row = Theme.clear(new BorderLayout(12, 0));
        JComponent badge = new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(new Color(255, 255, 255, 45));
                g2.fill(new Ellipse2D.Float(0, 0, 38, 38));
                Icons.get(iconKind, 18, Color.WHITE).paintIcon(this, g2, 10, 10);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(38, 38));
        JPanel text = Theme.column();
        text.add(Theme.label(title, Theme.BODY_SEMI, Color.WHITE));
        text.add(Theme.label(desc, Theme.SMALL, new Color(255, 255, 255, 200)));
        row.add(badge, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return row;
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        // brand gradient: indigo (top-left) -> cyan (bottom-right)
        g2.setPaint(new GradientPaint(0, 0, Theme.INDIGO, w, h, Theme.CYAN));
        g2.fillRect(0, 0, w, h);
        // a darker glow at the top and light circles for depth
        g2.setPaint(new RadialGradientPaint(w * 0.1f, 0, w * 0.9f,
                new float[] {0f, 1f}, new Color[] {Theme.alpha(Theme.INDIGO_DARK, 120), Theme.alpha(Theme.INDIGO_DARK, 0)}));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(255, 255, 255, 18));
        g2.fill(new Ellipse2D.Float(w - 170, -90, 300, 300));
        g2.fill(new Ellipse2D.Float(-120, h - 190, 280, 280));
        g2.setColor(new Color(255, 255, 255, 26));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new Ellipse2D.Float(w - 120, h * 0.42f, 190, 190));
        g2.dispose();
    }

    // ---------- the small drawing of quiz cards ----------
    static class QuizIllustration extends JComponent {

        QuizIllustration() {
            setPreferredSize(new Dimension(330, 200));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            int cw = Math.min(260, getWidth() - 70), ch = 150;
            int x = 18, y = 30;

            // back card, tilted
            Graphics2D back = (Graphics2D) g2.create();
            back.rotate(Math.toRadians(-7), x + cw / 2.0, y + ch / 2.0);
            back.setColor(new Color(255, 255, 255, 55));
            back.fill(new RoundRectangle2D.Float(x + 14, y - 6, cw, ch, 26, 26));
            back.dispose();

            // front card
            g2.setColor(new Color(255, 255, 255, 240));
            g2.fill(new RoundRectangle2D.Float(x, y, cw, ch, 26, 26));
            g2.setColor(Theme.INDIGO_SOFT);
            g2.fill(new RoundRectangle2D.Float(x + 16, y + 16, 92, 20, 20, 20));
            g2.setFont(Theme.CAPTION.deriveFont(10f));
            g2.setColor(Theme.INDIGO);
            g2.drawString("QUESTION 3 / 5", x + 25, y + 30);
            g2.setColor(new Color(0xD9DCEC));
            g2.fill(new RoundRectangle2D.Float(x + 16, y + 46, cw - 60, 9, 9, 9));
            g2.fill(new RoundRectangle2D.Float(x + 16, y + 61, cw - 110, 9, 9, 9));

            // four answer pills, one selected
            int pw = (cw - 44) / 2, ph = 24;
            for (int i = 0; i < 4; i++) {
                int px = x + 16 + (i % 2) * (pw + 12), py = y + 82 + (i / 2) * (ph + 10);
                RoundRectangle2D pill = new RoundRectangle2D.Float(px, py, pw, ph, 14, 14);
                if (i == 1) {
                    g2.setPaint(Theme.brand(px, py, px + pw, py + ph));
                    g2.fill(pill);
                    Icons.get(Icons.CHECK, 14, Color.WHITE).paintIcon(this, g2, px + pw - 22, py + 5);
                } else {
                    g2.setColor(Color.WHITE);
                    g2.fill(pill);
                    g2.setColor(new Color(0xDDE1F0));
                    g2.draw(pill);
                }
                g2.setColor(i == 1 ? new Color(255, 255, 255, 230) : new Color(0xC9CEE3));
                g2.fill(new Ellipse2D.Float(px + 7, py + 6, 12, 12));
            }

            // floating score bubble
            int bx = x + cw - 26, by = y - 22, bd = 66;
            g2.setColor(new Color(15, 23, 42, 40));
            g2.fill(new Ellipse2D.Float(bx + 2, by + 4, bd, bd));
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Float(bx, by, bd, bd));
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0xE3E6F6));
            g2.draw(new Arc2D.Float(bx + 8, by + 8, bd - 16, bd - 16, 0, 360, Arc2D.OPEN));
            g2.setPaint(Theme.brand(bx, by, bx + bd, by + bd));
            g2.draw(new Arc2D.Float(bx + 8, by + 8, bd - 16, bd - 16, 90, -300, Arc2D.OPEN));
            g2.setFont(Theme.BODY_SEMI.deriveFont(13f));
            g2.setColor(Theme.INK);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("92%", bx + (bd - fm.stringWidth("92%")) / 2f, by + bd / 2f + 5);

            // star badge
            int sx = x - 8, sy = y + ch - 24, sd = 40;
            g2.setColor(new Color(15, 23, 42, 35));
            g2.fill(new Ellipse2D.Float(sx + 2, sy + 3, sd, sd));
            g2.setColor(Theme.GOLD);
            g2.fill(new Ellipse2D.Float(sx, sy, sd, sd));
            Icons.get(Icons.STAR, 22, Color.WHITE).paintIcon(this, g2, sx + 9, sy + 8);
            g2.dispose();
        }
    }
}
