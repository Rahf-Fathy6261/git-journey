package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

// ===============================
// CHOICE CHIP - a rounded button that stays selected (like a radio button).
// Used for "Student / Teacher" and for picking the correct answer A, B, C, D.
// Selected = brand gradient with white text. Hover = light indigo.
// ===============================
public class ChoiceChip extends JToggleButton {

    private final int iconKind;      // -1 = no icon
    private boolean hover = false;

    public ChoiceChip(String text, int iconKind) {
        super(text);
        this.iconKind = iconKind;
        setFont(Theme.BODY_SEMI);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
        });
        addItemListener(e -> repaint());
    }

    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + (iconKind >= 0 ? 60 : 40), 48);
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth() - 2, h = getHeight() - 2;
        RoundRectangle2D shape = new RoundRectangle2D.Float(1, 1, w, h, 14, 14);
        boolean sel = isSelected();

        if (sel) {
            g2.setPaint(Theme.brand(0, 0, w, h));
            g2.fill(shape);
        } else {
            g2.setColor(hover ? Theme.INDIGO_SOFT : Color.WHITE);
            g2.fill(shape);
            g2.setColor(hover ? new Color(0xA5ABF2) : Theme.LINE);
            g2.setStroke(new BasicStroke(1.3f));
            g2.draw(shape);
        }

        Color fg = sel ? Color.WHITE : (hover ? Theme.INDIGO : Theme.TEXT);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(getText());
        int total = textW + (iconKind >= 0 ? 26 : 0);
        int x = (getWidth() - total) / 2;
        if (iconKind >= 0) {
            Icons.get(iconKind, 18, fg).paintIcon(this, g2, x, (getHeight() - 18) / 2);
            x += 26;
        }
        g2.setColor(fg);
        g2.drawString(getText(), x, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
