package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

// ===============================
// ROUND BUTTON - the app's buttons.
//   PRIMARY   = indigo -> cyan gradient, white text (main action)
//   SECONDARY = white with an indigo outline (other actions)
//   GHOST     = no background until you hover (small actions)
// It fades smoothly when the mouse moves over it, and moves down 1px when pressed.
// ===============================
public class RoundButton extends JButton {

    public static final int PRIMARY = 0, SECONDARY = 1, GHOST = 2;

    private final int kind;
    private Icon leftIcon, rightIcon;
    private float hover = 0f;          // 0 = normal, 1 = mouse is over the button
    private float target = 0f;
    private final Timer anim;

    public RoundButton(String text, int kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.BUTTON);
        setForeground(kind == PRIMARY ? Color.WHITE : Theme.INDIGO);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRolloverEnabled(true);

        // Small animation: move "hover" a bit closer to "target" every 15 ms
        anim = new Timer(15, e -> {
            hover += (target - hover) * 0.25f;
            if (Math.abs(target - hover) < 0.02f) {
                hover = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { target = 1f; anim.start(); }
            public void mouseExited(MouseEvent e)  { target = 0f; anim.start(); }
        });
    }

    public RoundButton icons(Icon left, Icon right) {
        leftIcon = left;
        rightIcon = right;
        revalidate();
        repaint();
        return this;
    }

    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = fm.stringWidth(getText()) + 44;
        if (leftIcon != null)  w += leftIcon.getIconWidth() + 8;
        if (rightIcon != null) w += rightIcon.getIconWidth() + 8;
        return new Dimension(w, 48);
    }

    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        boolean on = isEnabled();
        boolean pressed = getModel().isArmed() && getModel().isPressed();
        int pad = 4;                                  // room for the glow
        int w = getWidth() - pad * 2, h = getHeight() - pad * 2 - 2;
        int x = pad, y = pad + (pressed ? 1 : 0);
        RoundRectangle2D shape = new RoundRectangle2D.Float(x, y, w, h, 14, 14);

        if (kind == PRIMARY) {
            if (on) {
                // glow under the button (stronger on hover)
                for (int i = 4; i >= 1; i--) {
                    g2.setColor(Theme.alpha(Theme.INDIGO, Math.round((10 + 14 * hover) / i)));
                    g2.fill(new RoundRectangle2D.Float(x - i + 1, y - i + 4, w + 2 * i - 2, h + 2 * i - 2, 14 + i * 2, 14 + i * 2));
                }
                Color a = Theme.mix(Theme.INDIGO, Theme.INDIGO_DARK, pressed ? 0.35f : 0f);
                Color b = pressed ? Theme.mix(Theme.CYAN, Theme.INDIGO, 0.2f) : Theme.CYAN;
                a = Theme.mix(a, new Color(0x6366F1), hover * 0.6f);   // a little lighter on hover
                g2.setPaint(new GradientPaint(x, y, a, x + w, y + h, b));
            } else {
                g2.setColor(new Color(0xCBD0E6));
            }
            g2.fill(shape);
        } else if (kind == SECONDARY) {
            g2.setColor(Theme.mix(Color.WHITE, Theme.INDIGO_SOFT, on ? hover : 0f));
            g2.fill(shape);
            g2.setColor(on ? Theme.mix(new Color(0xC7CBF5), Theme.INDIGO, hover) : Theme.LINE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Float(x + 0.75f, y + 0.75f, w - 1.5f, h - 1.5f, 14, 14));
        } else {
            if (hover > 0.01f && on) {
                g2.setColor(Theme.alpha(Theme.INDIGO, Math.round(22 * hover)));
                g2.fill(shape);
            }
        }

        // keyboard focus ring
        if (isFocusOwner() && on) {
            g2.setColor(Theme.alpha(Theme.CYAN, 140));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(x - 2, y - 2, w + 4, h + 4, 18, 18));
        }

        // icon(s) + text, centred
        Color fg = on ? getForeground() : (kind == PRIMARY ? Color.WHITE : Theme.SUBTLE);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(getText());
        int total = textW;
        if (leftIcon != null)  total += leftIcon.getIconWidth() + 8;
        if (rightIcon != null) total += rightIcon.getIconWidth() + 8;
        int cx = x + (w - total) / 2;
        int cy = y + h / 2;
        if (leftIcon != null) {
            leftIcon.paintIcon(this, g2, cx, cy - leftIcon.getIconHeight() / 2);
            cx += leftIcon.getIconWidth() + 8;
        }
        g2.setColor(fg);
        g2.drawString(getText(), cx, cy + (fm.getAscent() - fm.getDescent()) / 2);
        cx += textW + 8;
        if (rightIcon != null) {
            rightIcon.paintIcon(this, g2, cx, cy - rightIcon.getIconHeight() / 2);
        }
        g2.dispose();
    }
}
