package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;

// ===============================
// QUESTION DOT - a small round button with a question number.
// Quiz screen:    CURRENT (ring), ANSWERED (filled), EMPTY (grey)
// Results screen: CORRECT (green), WRONG (red), SKIPPED (orange)
// ===============================
public class QuestionDot extends JButton {

    public static final int EMPTY = 0, CURRENT = 1, ANSWERED = 2, CORRECT = 3, WRONG = 4, SKIPPED = 5;

    private final int number;
    private int status = EMPTY;
    private boolean hover = false;

    public QuestionDot(int number) {
        super(String.valueOf(number));
        this.number = number;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(36, 36));
        setMinimumSize(new Dimension(36, 36));
        setMaximumSize(new Dimension(36, 36));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
        });
    }

    public void setStatus(int s) {
        status = s;
        repaint();
    }

    public int getStatus() { return status; }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        float d = 30, x = (getWidth() - d) / 2f, y = (getHeight() - d) / 2f;
        Ellipse2D circle = new Ellipse2D.Float(x, y, d, d);
        Color fg;

        if (status == ANSWERED) {
            g2.setPaint(Theme.brand(x, y, x + d, y + d));
            g2.fill(circle);
            fg = Color.WHITE;
        } else if (status == CURRENT) {
            g2.setColor(Color.WHITE);
            g2.fill(circle);
            g2.setPaint(Theme.brand(x, y, x + d, y + d));
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(new Ellipse2D.Float(x + 1.25f, y + 1.25f, d - 2.5f, d - 2.5f));
            fg = Theme.INDIGO;
        } else if (status == CORRECT || status == WRONG) {
            g2.setColor(status == CORRECT ? Theme.SUCCESS : Theme.DANGER);
            g2.fill(circle);
            fg = Color.WHITE;
        } else if (status == SKIPPED) {
            g2.setColor(Theme.WARNING_SOFT);
            g2.fill(circle);
            g2.setColor(Theme.WARNING);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    1f, new float[] {3f, 3f}, 0f));
            g2.draw(new Ellipse2D.Float(x + 1, y + 1, d - 2, d - 2));
            fg = Theme.WARNING;
        } else {
            g2.setColor(hover ? Theme.INDIGO_SOFT : Color.WHITE);
            g2.fill(circle);
            g2.setColor(hover ? new Color(0xA5ABF2) : new Color(0xD5D9EA));
            g2.setStroke(new BasicStroke(1.3f));
            g2.draw(circle);
            fg = hover ? Theme.INDIGO : Theme.MUTED;
        }

        g2.setFont(Theme.SMALL_MED.deriveFont(Font.BOLD));
        g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        String t = String.valueOf(number);
        g2.drawString(t, x + (d - fm.stringWidth(t)) / 2f, y + (d + fm.getAscent() - fm.getDescent()) / 2f);
        g2.dispose();
    }
}
