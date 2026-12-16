package user.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.io.File;

// ===============================
// THEME - the design system of the app
// All colours, fonts and small helpers live here, so every screen
// looks the same. Brand colours: INDIGO + CYAN (they blend into one gradient).
// ===============================
public final class Theme {

    // ---------- Brand colours ----------
    public static final Color INDIGO      = new Color(0x4F46E5);
    public static final Color INDIGO_DARK = new Color(0x3730A3);
    public static final Color INDIGO_SOFT = new Color(0xEEF0FF);
    public static final Color CYAN        = new Color(0x06B6D4);
    public static final Color CYAN_DARK   = new Color(0x0E7490);
    public static final Color CYAN_SOFT   = new Color(0xE3F8FC);

    // ---------- Neutral colours ----------
    public static final Color INK      = new Color(0x0F172A); // headings
    public static final Color TEXT     = new Color(0x1E293B); // normal text
    public static final Color MUTED    = new Color(0x64748B); // helper text
    public static final Color SUBTLE   = new Color(0x94A3B8); // placeholders
    public static final Color LINE     = new Color(0xE2E8F0); // thin borders
    public static final Color FIELD    = new Color(0xF8F9FE); // input background
    public static final Color CARD     = Color.WHITE;
    public static final Color BG_TOP   = new Color(0xF3F4FF); // page background (top)
    public static final Color BG_BOTTOM= new Color(0xEDF9FC); // page background (bottom)

    // ---------- Status colours (always used together with a text label) ----------
    public static final Color SUCCESS      = new Color(0x16A34A);
    public static final Color SUCCESS_SOFT = new Color(0xE8F8EE);
    public static final Color DANGER       = new Color(0xE11D48);
    public static final Color DANGER_SOFT  = new Color(0xFFEDF1);
    public static final Color WARNING      = new Color(0xD97706);
    public static final Color WARNING_SOFT = new Color(0xFFF4E3);
    public static final Color GOLD         = new Color(0xF59E0B);

    // ---------- Fonts (Poppins, loaded from the "fonts" folder) ----------
    private static Font regular, medium, semibold, bold;

    static {
        regular  = loadFont("Poppins-Regular.ttf",  Font.PLAIN);
        medium   = loadFont("Poppins-Medium.ttf",   Font.PLAIN);
        semibold = loadFont("Poppins-SemiBold.ttf", Font.BOLD);
        bold     = loadFont("Poppins-Bold.ttf",     Font.BOLD);
    }

    // Loads a font file; if it is missing, falls back to Segoe UI (Windows font)
    private static Font loadFont(String file, int fallbackStyle) {
        try {
            Font f = Font.createFont(Font.TRUETYPE_FONT, new File("fonts", file));
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        } catch (Exception e) {
            return new Font("Segoe UI", fallbackStyle, 12);
        }
    }

    public static final Font DISPLAY  = bold.deriveFont(34f);      // big numbers / hero titles
    public static final Font H1       = bold.deriveFont(28f);
    public static final Font H2       = semibold.deriveFont(21f);
    public static final Font H3       = semibold.deriveFont(16.5f);
    public static final Font QUESTION = semibold.deriveFont(21f);
    public static final Font BODY     = regular.deriveFont(14f);
    public static final Font BODY_MED = medium.deriveFont(14f);
    public static final Font BODY_SEMI= semibold.deriveFont(14f);
    public static final Font SMALL    = regular.deriveFont(12.5f);
    public static final Font SMALL_MED= medium.deriveFont(12.5f);
    public static final Font CAPTION  = semibold.deriveFont(11.5f);
    public static final Font BUTTON   = semibold.deriveFont(14f);

    public static final int RADIUS = 16;   // corner radius of cards
    public static final int GAP = 16;      // standard space between things

    private Theme() { }

    // ---------- Small helpers ----------

    // A label with a font and colour
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // Turns on smooth (anti-aliased) drawing for shapes and text
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    // The brand gradient (indigo on the left -> cyan on the right)
    public static GradientPaint brand(float x1, float y1, float x2, float y2) {
        return new GradientPaint(x1, y1, INDIGO, x2, y2, CYAN);
    }

    // Mixes two colours: t = 0 gives a, t = 1 gives b
    public static Color mix(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed()   + (b.getRed()   - a.getRed())   * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }

    // Same colour with a new transparency (0 = invisible, 255 = solid)
    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    // Adds a component to a vertical (BoxLayout) panel, lined up on the left,
    // and puts some empty space under it.
    public static void stack(JPanel panel, JComponent c, int spaceBelow) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(c);
        if (spaceBelow > 0) {
            Component gap = Box.createVerticalStrut(spaceBelow);
            ((JComponent) gap).setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(gap);
        }
    }

    // A transparent panel (used to group things)
    public static JPanel clear(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    // A transparent vertical panel
    public static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    // Sizes a window so it always fits on the screen (works on small laptops too)
    public static void fitWindow(Window w, int width, int height, int minWidth, int minHeight) {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int wNow = Math.min(width, screen.width - 20);
        int hNow = Math.min(height, screen.height - 20);
        w.setMinimumSize(new Dimension(Math.min(minWidth, wNow), Math.min(minHeight, hNow)));
        w.setSize(wNow, hNow);
        w.setLocationRelativeTo(null);
    }

    // Makes scrollbars thin and rounded instead of the old grey ones
    public static void styleScroll(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new ThinScrollBar());
        sp.getHorizontalScrollBar().setUI(new ThinScrollBar());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getHorizontalScrollBar().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getHorizontalScrollBar().setUnitIncrement(18);
    }

    // A thin rounded scrollbar
    static class ThinScrollBar extends BasicScrollBarUI {
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xC7CBE6);
        }
        protected JButton createDecreaseButton(int o) { return zeroButton(); }
        protected JButton createIncreaseButton(int o) { return zeroButton(); }
        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = smooth(g);
            g2.setColor(isDragging ? INDIGO : thumbColor);
            int pad = 2;
            g2.fillRoundRect(r.x + pad, r.y + pad, r.width - pad * 2, r.height - pad * 2, 8, 8);
            g2.dispose();
        }
    }
}
