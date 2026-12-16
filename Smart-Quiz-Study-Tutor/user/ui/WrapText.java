package user.ui;

import javax.swing.*;
import java.awt.*;

// ===============================
// WRAP TEXT - text that goes onto several lines when it is long,
// and re-wraps when the window gets wider or narrower.
// (A JTextArea that looks like a normal label.)
// ===============================
public class WrapText extends JTextArea {

    public WrapText(String text, Font font, Color color) {
        super();
        // don't let the text scroll the page to itself when it is created
        ((javax.swing.text.DefaultCaret) getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        setText(text);
        setFont(font);
        setForeground(color);
        setLineWrap(true);
        setWrapStyleWord(true);
        setEditable(false);
        setFocusable(false);
        setOpaque(false);
        setBorder(null);
        setHighlighter(null);
        setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // In a vertical list: only as tall as the text, never stretched
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        super.paintComponent(g2);
        g2.dispose();
    }
}
