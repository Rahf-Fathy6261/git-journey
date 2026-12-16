package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

// ===============================
// ANSWER OPTION - one big answer card: a round letter badge + the answer text.
//
// On the quiz screen it is clickable and has 3 looks:
//   normal (white), hover (lifted, light indigo border), selected (indigo + check mark)
// On the results screen it only shows a result:
//   CORRECT (green + check + "Correct answer"), WRONG (red + cross + "Your answer"),
//   NEUTRAL (faded, for the other options)
// ===============================
public class AnswerOption extends JToggleButton {

    public static final int INTERACTIVE = 0, CORRECT = 1, WRONG = 2, NEUTRAL = 3;

    private final String letter;
    private final String answer;
    private int mode = INTERACTIVE;
    private float hover = 0f, target = 0f;
    private final Timer anim;
    private boolean compact = false;      // smaller version for the results screen

    public AnswerOption(String letter, String answer) {
        super(letter + ". " + answer);
        this.letter = letter;
        this.answer = answer;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Theme.BODY_MED.deriveFont(15f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        anim = new Timer(15, e -> {
            hover += (target - hover) * 0.25f;
            if (Math.abs(target - hover) < 0.02f) {
                hover = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (mode == INTERACTIVE) { target = 1f; anim.start(); } }
            public void mouseExited(MouseEvent e)  { target = 0f; anim.start(); }
        });
        addItemListener(e -> repaint());
        // when the card gets wider/narrower, the text wraps differently -> re-measure
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent e) { revalidate(); }
        });
    }

    // Results screen: show CORRECT / WRONG / NEUTRAL and stop being clickable
    public AnswerOption showResult(int resultMode) {
        mode = resultMode;
        compact = true;
        setEnabled(false);
        setCursor(Cursor.getDefaultCursor());
        setFont(resultMode == NEUTRAL ? Theme.BODY : Theme.BODY_SEMI);
        return this;
    }

    public int getMode() { return mode; }

    // ---------- size: as tall as the wrapped text needs ----------
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : (compact ? 520 : 340);
        int lines = wrap(getFontMetrics(getFont()), textWidth(w)).length;
        int lineH = getFontMetrics(getFont()).getHeight();
        int h = Math.max(compact ? 46 : 84, lines * lineH + (compact ? 22 : 40));
        return new Dimension(compact ? 300 : 240, h);
    }

    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private int badge()            { return compact ? 26 : 34; }
    private int textLeft()         { return (compact ? 12 : 18) + badge() + 14; }
    private int textWidth(int w)   { return Math.max(60, w - textLeft() - (compact ? 130 : 46)); }

    // Splits the answer into lines that fit the width
    private String[] wrap(FontMetrics fm, int maxW) {
        String[] words = answer.split(" ");
        String[] lines = new String[words.length + 1];
        int count = 0;
        String cur = "";
        for (String word : words) {
            String test = cur.isEmpty() ? word : cur + " " + word;
            if (fm.stringWidth(test) <= maxW || cur.isEmpty()) {
                cur = test;
            } else {
                lines[count++] = cur;
                cur = word;
            }
        }
        lines[count++] = cur;
        String[] out = new String[count];
        for (int i = 0; i < count; i++) out[i] = lines[i];
        return out;
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        boolean sel = isSelected() && mode == INTERACTIVE;
        float lift = (mode == INTERACTIVE && !sel) ? hover : 0f;
        int r = compact ? 12 : 16;

        // colours for each look
        Color bg = Color.WHITE, line = Theme.LINE, badgeBg = Theme.INDIGO_SOFT, badgeFg = Theme.INDIGO, text = Theme.TEXT;
        if (mode == INTERACTIVE) {
            if (sel) {
                bg = new Color(0xF1F2FF); line = Theme.INDIGO; text = Theme.INK;
            } else {
                bg = Theme.mix(Color.WHITE, new Color(0xF7F8FF), lift);
                line = Theme.mix(Theme.LINE, new Color(0xA5ABF2), lift);
            }
        } else if (mode == CORRECT) {
            bg = Theme.SUCCESS_SOFT; line = Theme.alpha(Theme.SUCCESS, 120); badgeBg = Theme.SUCCESS; badgeFg = Color.WHITE; text = new Color(0x14532D);
        } else if (mode == WRONG) {
            bg = Theme.DANGER_SOFT; line = Theme.alpha(Theme.DANGER, 120); badgeBg = Theme.DANGER; badgeFg = Color.WHITE; text = new Color(0x881337);
        } else {
            bg = new Color(0xFAFBFD); line = new Color(0xEDF0F5); badgeBg = new Color(0xF1F3F8); badgeFg = Theme.SUBTLE; text = Theme.MUTED;
        }

        int top = 3 - Math.round(lift * 2);              // lifts up 2px on hover
        RoundRectangle2D shape = new RoundRectangle2D.Float(2, top, w - 4, h - 7, r * 2, r * 2);

        // shadow (only on the quiz screen)
        if (mode == INTERACTIVE) {
            int a = sel ? 40 : Math.round(8 + 16 * lift);
            for (int i = 3; i >= 1; i--) {
                g2.setColor(Theme.alpha(sel ? Theme.INDIGO : new Color(40, 36, 110), a / (i + 1)));
                g2.fill(new RoundRectangle2D.Float(2 - i, top + 2 - i + 2, w - 4 + 2 * i, h - 7 + 2 * i, r * 2 + i, r * 2 + i));
            }
        }
        g2.setColor(bg);
        g2.fill(shape);
        g2.setColor(line);
        g2.setStroke(new BasicStroke(sel ? 2f : 1.2f));
        g2.draw(shape);

        // round letter badge
        int d = badge();
        int bx = compact ? 12 : 18, by = top + (h - 7 - d) / 2;
        if (sel) {
            g2.setPaint(Theme.brand(bx, by, bx + d, by + d));
            badgeFg = Color.WHITE;
        } else {
            g2.setColor(badgeBg);
        }
        g2.fill(new Ellipse2D.Float(bx, by, d, d));
        g2.setFont(compact ? Theme.SMALL_MED.deriveFont(Font.BOLD) : Theme.BODY_SEMI);
        g2.setColor(badgeFg);
        FontMetrics bfm = g2.getFontMetrics();
        g2.drawString(letter, bx + (d - bfm.stringWidth(letter)) / 2f, by + (d + bfm.getAscent() - bfm.getDescent()) / 2f);

        // answer text (wrapped)
        g2.setFont(getFont());
        g2.setColor(text);
        FontMetrics fm = g2.getFontMetrics();
        String[] lines = wrap(fm, textWidth(w));
        int blockH = lines.length * fm.getHeight();
        int ty = top + (h - 7 - blockH) / 2 + fm.getAscent();
        for (String ln : lines) {
            g2.drawString(ln, textLeft(), ty);
            ty += fm.getHeight();
        }

        // right side: check / cross / tag text
        int cy = top + (h - 7) / 2;
        if (sel) {
            int d2 = 24, x2 = w - 18 - d2;
            g2.setPaint(Theme.brand(x2, cy - d2 / 2f, x2 + d2, cy + d2 / 2f));
            g2.fill(new Ellipse2D.Float(x2, cy - d2 / 2f, d2, d2));
            Icons.get(Icons.CHECK, 16, Color.WHITE).paintIcon(this, g2, x2 + 4, cy - 8);
        } else if (mode == CORRECT || mode == WRONG) {
            String tag = mode == CORRECT ? "Correct answer" : "Your answer";
            Color c = mode == CORRECT ? Theme.SUCCESS : Theme.DANGER;
            g2.setFont(Theme.CAPTION);
            FontMetrics tfm = g2.getFontMetrics();
            int tw = tfm.stringWidth(tag);
            int ix = w - 16 - tw - 22;
            Icons.get(mode == CORRECT ? Icons.CHECK : Icons.CROSS, 16, c).paintIcon(this, g2, ix, cy - 8);
            g2.setColor(c);
            g2.drawString(tag, ix + 22, cy + (tfm.getAscent() - tfm.getDescent()) / 2);
        }
        g2.dispose();
    }
}
