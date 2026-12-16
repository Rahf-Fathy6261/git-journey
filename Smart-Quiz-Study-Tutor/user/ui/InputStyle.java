package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

// ===============================
// INPUT STYLE - shared look for InputField and PasswordInput:
// rounded box, an icon or letter on the left, grey placeholder text,
// and an indigo outline with a soft glow while you are typing in it.
// ===============================
final class InputStyle {

    private InputStyle() { }

    static void setup(JTextField f, boolean hasLead) {
        f.setOpaque(false);
        f.setFont(Theme.BODY);
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.INDIGO);
        f.setSelectionColor(new Color(0xD9DCFF));
        f.setSelectedTextColor(Theme.INK);
        f.setBorder(BorderFactory.createEmptyBorder(11, hasLead ? 46 : 16, 11, 16));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { f.repaint(); }
            public void focusLost(FocusEvent e)   { f.repaint(); }
        });
    }

    // Draws the box behind the text
    static void paintBack(JTextField f, Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        boolean focus = f.isFocusOwner();
        int w = f.getWidth(), h = f.getHeight();
        if (focus) {                                   // soft glow around the box
            g2.setColor(Theme.alpha(Theme.INDIGO, 28));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));
        }
        g2.setColor(focus ? Color.WHITE : Theme.FIELD);
        g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 4, 12, 12));
        g2.dispose();
    }

    // Draws the outline, the placeholder and the icon/letter (on top of the text)
    static void paintFront(JTextField f, Graphics g, String placeholder, Icon icon, String letter) {
        Graphics2D g2 = Theme.smooth(g);
        boolean focus = f.isFocusOwner();
        int w = f.getWidth(), h = f.getHeight();

        g2.setColor(focus ? Theme.INDIGO : Theme.LINE);
        g2.setStroke(new BasicStroke(focus ? 1.6f : 1.2f));
        g2.draw(new RoundRectangle2D.Float(2.5f, 2.5f, w - 5, h - 5, 12, 12));

        if (f.getDocument().getLength() == 0 && placeholder != null) {
            g2.setFont(f.getFont());
            g2.setColor(Theme.SUBTLE);
            Insets in = f.getInsets();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, in.left, (h + fm.getAscent() - fm.getDescent()) / 2);
        }

        if (icon != null) {
            icon.paintIcon(f, g2, 16, (h - icon.getIconHeight()) / 2);
        } else if (letter != null) {
            int d = 26, x = 12, y = (h - d) / 2;
            if (focus) {
                g2.setPaint(Theme.brand(x, y, x + d, y + d));
            } else {
                g2.setColor(Theme.INDIGO_SOFT);
            }
            g2.fill(new Ellipse2D.Float(x, y, d, d));
            g2.setFont(Theme.BODY_SEMI);
            g2.setColor(focus ? Color.WHITE : Theme.INDIGO);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(letter, x + (d - fm.stringWidth(letter)) / 2f,
                    y + (d + fm.getAscent() - fm.getDescent()) / 2f);
        }
        g2.dispose();
    }

    static Dimension size(JTextField f, Dimension d) {
        return new Dimension(d.width, Math.max(d.height, 46));
    }
}
